package com.enmer.fitmanager.repository;

import com.enmer.fitmanager.config.DBConnection;
import com.enmer.fitmanager.model.User;
import com.enmer.fitmanager.security.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    private Short getEstadoId(Connection con, String nombreEstado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT id_estado FROM cat_estado WHERE nombre = ? LIMIT 1")){
            ps.setString(1, nombreEstado);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return rs.getShort(1);
                }
            }
        }
        throw new SQLException("Estado de validacion no encontrado");
    }

    private User getUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id_usuario"));
        user.setCui(rs.getString("cui"));
        user.setName(rs.getString("nombre"));
        user.setApellido(rs.getString("apellidos"));
        user.setTelefono(rs.getString("telefono"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setSalt(rs.getString("salt"));
        long ag = rs.getLong("id_agencia");
        user.setIdAgencia(rs.wasNull() ? null : ag);
        user.setRol(rs.getShort("id_rol"));
        user.setRolName(rs.getString("rol_nombre"));
        user.setEstado(rs.getShort("id_estado"));
        return user;
    }

    public long createUser(User user, String password, PasswordUtil pd) throws Exception {
        String salt = pd.genereteSalt(16);
        String hash = pd.hash(password, salt);

        try (Connection con = DBConnection.getConnection()){
            short estadoId = getEstadoId(con, "ACTIVO");

            String sql = """
                INSERT INTO usuario (cui, nombre, apellidos, telefono, username,
                                     password_hash, salt, id_agencia, id_rol, id_estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id_usuario
                """;

            assert con != null;
            try(PreparedStatement ps = con.prepareStatement(sql)){
                ps.setString(1, user.getCui());
                ps.setString(2, user.getName());
                ps.setString(3, user.getApellido());
                ps.setString(4, user.getTelefono());
                ps.setString(5, user.getUsername());
                ps.setString(6, hash);
                ps.setString(7, salt);
                if(user.getIdAgencia() == null){
                    ps.setNull(8, Types.BIGINT);
                } else {
                    ps.setLong(8, user.getIdAgencia());
                }
                ps.setShort(9, user.getRol());
                ps.setShort(10, estadoId);
                try(ResultSet rs = ps.executeQuery()){
                    if(rs.next()){
                        return rs.getLong(1);
                    }
                }
            }

        }
        throw new SQLException("Usuario no registrado");
    }

    public User findUserByCui(String cui) throws SQLException {
        String sql = """
                SELECT u.*, r.nombre AS rol_nombre, e.nombre AS estado_nombre FROM usuario u
                JOIN tipo_rol r ON r.id_rol = u.id_rol
                JOIN cat_estado e ON e.id_estado = u.id_estado
                WHERE u.cui = ?
                """;

        try(Connection conn = DBConnection.getConnection()) {
            assert conn != null;
            try(PreparedStatement ps = conn.prepareStatement(sql)){
                    ps.setString(1, cui);
                    try(ResultSet rs = ps.executeQuery()){
                        if(rs.next()){
                            return getUser(rs);
                        }
                    }
                }
        }

        return null;
    }

    public List<User> listAllUsers() throws SQLException{
        String sql = """
            SELECT u.*, r.nombre AS rol_nombre, e.nombre AS estado_nombre
            FROM usuario u
            JOIN tipo_rol r ON r.id_rol = u.id_rol
            JOIN cat_estado e ON e.id_estado = u.id_estado
            ORDER BY u.id_usuario
            """;
        List<User> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            assert con != null;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(getUser(rs));
            }
        }
        return out;
    }

    public boolean update(User user) throws SQLException {
        String sql = """
            UPDATE usuario
               SET cui = ?, nombre = ?, apellidos = ?, telefono = ?,
                   username = ?, id_agencia = ?, id_rol = ?
             WHERE id_usuario = ?
            """;
        try (Connection con = DBConnection.getConnection()) {
            assert con != null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, user.getCui());
                ps.setString(2, user.getName());
                ps.setString(3, user.getApellido());
                ps.setString(4, user.getTelefono());
                ps.setString(5, user.getUsername());
                if (user.getIdAgencia() == null) ps.setNull(6, Types.BIGINT);
                else ps.setLong(6, user.getIdAgencia());
                ps.setShort(7, user.getRol());
                ps.setLong(8, user.getId());
                return ps.executeUpdate() == 1;
            }
        }
    }

    public boolean updatePassword(long userId, String newRawPassword, PasswordUtil pw) throws SQLException {
        String salt = pw.genereteSalt(16);
        String hash = pw.hash(newRawPassword, salt);

        String sql = "UPDATE usuario SET password_hash = ?, salt = ? WHERE id_usuario = ?";
        try (Connection con = DBConnection.getConnection()) {
            assert con != null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, hash);
                ps.setString(2, salt);
                ps.setLong(3, userId);
                return ps.executeUpdate() == 1;
            }
        }
    }

    public boolean deactivate(long userId) throws SQLException {
        String sql = """
            UPDATE usuario
               SET id_estado = (SELECT id_estado FROM cat_estado WHERE nombre='INACTIVO' LIMIT 1)
             WHERE id_usuario = ?
            """;
        try (Connection con = DBConnection.getConnection()) {
            assert con != null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, userId);
                return ps.executeUpdate() == 1;
            }
        }
    }

    public User findByUsername(String username) throws SQLException {
        String sql = """
            SELECT u.*, r.nombre AS rol_nombre, e.nombre AS estado_nombre
            FROM usuario u
            JOIN tipo_rol r ON r.id_rol = u.id_rol
            JOIN cat_estado e ON e.id_estado = u.id_estado
            WHERE u.username = ?
            """;

        try(Connection con = DBConnection.getConnection()) {
            assert con != null;
            try(PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, username);
                try(ResultSet rs = ps.executeQuery()){
                    if(rs.next()) return getUser(rs);
                }
            }
        }
        return null;
    }


    public boolean activate(long userId) throws SQLException {
        String sql = """
            UPDATE usuario
               SET id_estado = (SELECT id_estado FROM cat_estado WHERE nombre='ACTIVO' LIMIT 1)
             WHERE id_usuario = ?
            """;
        try (Connection con = DBConnection.getConnection()) {
            assert con != null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setLong(1, userId);
                return ps.executeUpdate() == 1;
            }
        }
    }

    public User validateLogin(String username, String rawPassword, PasswordUtil pw) throws Exception {
        User u = findByUsername(username);
        if (u == null) return null;
        boolean ok = pw.checkPassword(rawPassword, u.getSalt(), u.getPasswordHash());
        return ok ? u : null;
    }

    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE LOWER(username) = LOWER(?) LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsByCui(String cui) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE cui = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cui);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

}