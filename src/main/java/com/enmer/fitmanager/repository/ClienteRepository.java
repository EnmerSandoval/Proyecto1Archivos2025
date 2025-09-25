/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.repository;

import com.enmer.fitmanager.config.DBConnection;
import com.enmer.fitmanager.model.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Admin
 */
public class ClienteRepository {
    private Cliente mapCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getLong("id_cliente"));
        c.setCui(rs.getString("cui"));
        c.setNombre(rs.getString("nombre"));
        c.setTelefono(rs.getString("telefono"));
        c.setEmail(rs.getString("email"));
        Timestamp fr = rs.getTimestamp("fecha_registro");
        if (fr != null) c.setFechaRegistro(fr.toInstant().atOffset(OffsetDateTime.now().getOffset()));
        c.setEstado(rs.getInt("id_estado"));
        c.setIdPlan(rs.getInt("id_plan"));
        Timestamp ff = rs.getTimestamp("fecha_fin");
        if (ff != null) c.setFechaFin(ff.toInstant().atOffset(OffsetDateTime.now().getOffset()));
        c.setIdEntrenador(rs.getInt("id_entrenador"));
        c.setEntrenador(rs.getString("entrenador"));
        c.setEstadoString(rs.getString("estado"));
        return c;
    }

    public List<Cliente> listAll() throws SQLException {
        String sql = """
            SELECT c.id_cliente, c.cui, c.nombre, c.telefono, c.email,
                   c.fecha_registro, c.id_estado, c.id_plan, c.fecha_fin_plan AS fecha_fin,
                   COALESCE(u.id_usuario, 0) AS id_entrenador,
                   (u.nombre || ' ' || u.apellidos) AS entrenador,
                   e.nombre AS estado
            FROM cliente c
            JOIN cat_estado e ON e.id_estado = c.id_estado
            LEFT JOIN LATERAL (
                SELECT ec.id_trainer
                FROM entrenador_cliente ec
                WHERE ec.id_cliente = c.id_cliente
                ORDER BY ec.fecha_asignacion DESC, ec.id_asignacion DESC
                LIMIT 1
            ) ult ON true
            LEFT JOIN usuario u ON u.id_usuario = ult.id_trainer
            ORDER BY c.id_cliente
            """;
        List<Cliente> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapCliente(rs));
        }
        return list;
    }
    
    public List<Cliente> listAllByEntrenador(long idTrainer) throws SQLException {
        String sql = """
            SELECT c.id_cliente, c.cui, c.nombre, c.telefono, c.email,
                   c.fecha_registro, c.id_estado, c.id_plan, c.fecha_fin_plan AS fecha_fin,
                   COALESCE(u.id_usuario, 0) AS id_entrenador,
                   (u.nombre || ' ' || u.apellidos) AS entrenador,
                   e.nombre AS estado
            FROM cliente c
            JOIN cat_estado e ON e.id_estado = c.id_estado
            LEFT JOIN LATERAL (
                SELECT ec.id_trainer
                FROM entrenador_cliente ec
                WHERE ec.id_cliente = c.id_cliente
                ORDER BY ec.fecha_asignacion DESC, ec.id_asignacion DESC
                LIMIT 1
            ) ult ON true
            LEFT JOIN usuario u ON u.id_usuario = ult.id_trainer
            WHERE ult.id_trainer = ?
            ORDER BY c.id_cliente
            """;
        List<Cliente> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idTrainer);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapCliente(rs));
            }
        }
        return list;
    }

    
    
    public long insert(Cliente c) throws SQLException {
        String sql = """
            INSERT INTO cliente(cui, nombre, telefono, email, fecha_registro, id_estado, id_plan, fecha_fin_plan)
            VALUES (?, ?, ?, ?, now(), ?, ?, ?)
            RETURNING id_cliente
            """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCui());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getEmail());
            ps.setInt(5, c.getEstado());
            ps.setInt(6, c.getIdPlan());
            if (c.getFechaFin() != null)
                ps.setTimestamp(7, Timestamp.from(c.getFechaFin().toInstant()));
            else
                ps.setNull(7, Types.TIMESTAMP);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("No se pudo insertar el cliente");
    }

    public void asignarEntrenador(long idCliente, long idTrainer) throws SQLException {
        String sql = """
            INSERT INTO entrenador_cliente (id_cliente, id_trainer, fecha_asignacion)
            VALUES (?, ?, now())
            """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idCliente);
            ps.setLong(2, idTrainer);
            ps.executeUpdate();
        }
    }

   
    public boolean existeCui(String cui) throws SQLException {
        String sql = "SELECT 1 FROM cliente WHERE cui = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cui);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeNombreTelefono(String nombre, String telefono) throws SQLException {
        String sql = "SELECT 1 FROM cliente WHERE nombre = ? AND telefono = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, telefono);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeEmail(String email) throws SQLException {
        String sql = "SELECT 1 FROM cliente WHERE email = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    
    public boolean extenderVigenciaPlan(long idCliente, long idPlan, int meses) throws SQLException {
        String sql = """
            WITH base AS (
              SELECT
                CASE
                  WHEN fecha_fin_plan IS NOT NULL AND fecha_fin_plan >= CURRENT_DATE
                    THEN fecha_fin_plan + 1
                  ELSE CURRENT_DATE
                END AS ini
              FROM cliente
              WHERE id_cliente = ?
              FOR UPDATE
            )
            UPDATE cliente c
               SET id_plan = ?,
                   fecha_fin_plan = (
                     SELECT (ini + ( ? || ' month')::interval - interval '1 day')::date
                     FROM base
                   )
             WHERE c.id_cliente = ?
        """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idCliente);      
            ps.setLong(2, idPlan);         
            ps.setInt(3, meses);           
            ps.setLong(4, idCliente);      
            return ps.executeUpdate() == 1;
        }
    }

}
