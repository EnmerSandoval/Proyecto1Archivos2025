/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.repository;

import com.enmer.fitmanager.config.DBConnection;
import com.enmer.fitmanager.model.Membresia;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Admin
 */
public class MembresiaRepository {
    
    private Membresia mapRow(ResultSet rs) throws SQLException {
        Membresia m = new Membresia();
        m.setIdPlan(rs.getObject("id_plan", Long.class));
        m.setNombre(rs.getString("nombre"));
        m.setPrecio(rs.getBigDecimal("precio"));
        m.setDescuento(rs.getBigDecimal("descuento"));
        return m;
    }

    public Membresia findById(Long idPlan) throws SQLException {
        String sql = """
            SELECT id_plan, nombre, precio, descuento
            FROM plan_membresia
            WHERE id_plan = ?
            """;
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, idPlan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }
    
    public long insertSimple(long idCliente, long idPlan, int meses, Long idAgencia, long idUsuario) throws SQLException {
        String sql = """
            INSERT INTO pago_membresia (id_cliente, id_plan, meses, id_metodo, id_agencia, id_usuario)
            VALUES (?, ?, ?, 1, ?, ?)  -- id_metodo=1 (EFECTIVO) ajústalo si corresponde
            RETURNING id_pago
        """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idCliente);
            ps.setLong(2, idPlan);
            ps.setInt(3, meses <= 0 ? 1 : meses);
            if (idAgencia == null) ps.setNull(4, Types.BIGINT);
            else ps.setLong(4, idAgencia);
            ps.setLong(5, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("No se pudo registrar el pago de membresía");
    }

    
    public boolean existsByNombre(String nombre, Long excludeId) throws SQLException {
        String sql = """
            SELECT 1
            FROM plan_membresia
            WHERE UPPER(TRIM(nombre)) = UPPER(TRIM(?))
              AND (? IS NULL OR id_plan <> ?)
            LIMIT 1
            """;
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre != null ? nombre.trim() : null);
            if (excludeId == null) {
                ps.setNull(2, Types.BIGINT);
                ps.setNull(3, Types.BIGINT);
            } else {
                ps.setLong(2, excludeId);
                ps.setLong(3, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Long insert(Membresia m) throws SQLException {
        String sql = """
            INSERT INTO plan_membresia (nombre, precio, descuento)
            VALUES (?, ?, ?)
            RETURNING id_plan
            """;
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setBigDecimal(2, m.getPrecio() != null ? m.getPrecio() : BigDecimal.ZERO);
            ps.setBigDecimal(3, m.getDescuento() != null ? m.getDescuento() : BigDecimal.ZERO);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
                throw new SQLException("No se obtuvo id_plan al insertar membresía.");
            }
        }
    }

    public boolean update(Membresia m) throws SQLException {
        String sql = """
            UPDATE plan_membresia
               SET nombre = ?, precio = ?, descuento = ?
             WHERE id_plan = ?
            """;
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setBigDecimal(2, m.getPrecio() != null ? m.getPrecio() : BigDecimal.ZERO);
            ps.setBigDecimal(3, m.getDescuento() != null ? m.getDescuento() : BigDecimal.ZERO);
            ps.setLong(4, m.getIdPlan());
            return ps.executeUpdate() == 1;
        }
    }

    public List<Membresia> list(String nombreLike, int limit, int offset) throws SQLException {
        String base = """
            SELECT id_plan, nombre, precio, descuento
            FROM plan_membresia
            %s
            ORDER BY nombre
            LIMIT ? OFFSET ?
            """;
        boolean filtra = nombreLike != null && !nombreLike.isBlank();
        String where = filtra ? "WHERE LOWER(nombre) LIKE LOWER(?) || '%'" : "";
        String sql = String.format(base, where);

        List<Membresia> out = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            int idx = 1;
            if (filtra) ps.setString(idx++, nombreLike.trim());
            ps.setInt(idx++, limit);
            ps.setInt(idx, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapRow(rs));
            }
        }
        return out;
    }

    public List<Membresia> listAll() throws SQLException {
        String sql = "SELECT id_plan, nombre, precio, descuento FROM plan_membresia ORDER BY nombre";
        List<Membresia> out = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(mapRow(rs));
        }
        return out;
    }

    public int count(String nombreLike) throws SQLException {
        String base = "SELECT COUNT(*) FROM plan_membresia %s";
        boolean filtra = nombreLike != null && !nombreLike.isBlank();
        String where = filtra ? "WHERE LOWER(nombre) LIKE LOWER(?) || '%'" : "";
        String sql = String.format(base, where);

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (filtra) ps.setString(1, nombreLike.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
