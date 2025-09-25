/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.repository;

import com.enmer.fitmanager.config.DBConnection;
import com.enmer.fitmanager.model.Asistencia;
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
public class AsistenciaRepository {
    private final DBConnection db;

    public AsistenciaRepository(DBConnection db){
        this.db = db;
    }

    public long insertRetId(long idCliente, long idAgencia, Long idTrainer) throws SQLException {
        final String sql = """
            INSERT INTO asistencia (id_cliente, id_agencia, id_trainer)
            VALUES (?, ?, ?)
            RETURNING id_asistencia
        """;
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, idCliente);
            ps.setLong(2, idAgencia);
            if (idTrainer == null) ps.setNull(3, Types.BIGINT);
            else ps.setLong(3, idTrainer);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("No se pudo insertar la asistencia");
    }

    public void insert(Asistencia a) throws SQLException {
        String sql = "INSERT INTO asistencia (id_cliente, id_agencia, id_trainer, fecha_hora) VALUES (?,?,?,?)";
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, a.getIdCliente());
            ps.setLong(2, a.getIdAgencia()); 
            if (a.getIdTrainer() == null) ps.setNull(3, Types.BIGINT);
            else ps.setLong(3, a.getIdTrainer());
            ps.setObject(4, a.getFechaHora()); 
            ps.executeUpdate();
        }
    }

    public boolean yaVinoHoy(Long idCliente) throws SQLException {
        final String sql = """
            SELECT 1 FROM asistencia
            WHERE id_cliente = ? AND fecha_hora::date = CURRENT_DATE
            LIMIT 1
        """;
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static class AsistenciaView {
        public long idAsistencia;
        public Timestamp fechaHora;
        public long idCliente;
        public String cliente;
        public Long idTrainer;
        public String trainer;
    }

    public List<AsistenciaView> listarHoyPorAgencia(long idAgencia) throws SQLException {
        final String sql = """
            SELECT a.id_asistencia, a.fecha_hora,
                   c.id_cliente, c.nombre AS cliente,
                   u.id_usuario AS id_trainer, (u.nombre || ' ' || u.apellidos) AS trainer
            FROM asistencia a
            JOIN cliente c ON c.id_cliente = a.id_cliente
            LEFT JOIN usuario u ON u.id_usuario = a.id_trainer
            WHERE a.id_agencia = ?
              AND a.fecha_hora::date = CURRENT_DATE
            ORDER BY a.fecha_hora DESC
        """;
        List<AsistenciaView> out = new ArrayList<>();
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, idAgencia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AsistenciaView v = new AsistenciaView();
                    v.idAsistencia = rs.getLong("id_asistencia");
                    v.fechaHora = rs.getTimestamp("fecha_hora");
                    v.idCliente = rs.getLong("id_cliente");
                    v.cliente = rs.getString("cliente");
                    long t = rs.getLong("id_trainer");
                    v.idTrainer = rs.wasNull() ? null : t;
                    v.trainer = rs.getString("trainer");
                    out.add(v);
                }
            }
        }
        return out;
    }

    public List<Asistencia> listByCliente(Long idCliente, OffsetDateTime desde, OffsetDateTime hasta, int limit, int offset) throws SQLException {
        String sql = """
          SELECT id_asistencia, id_cliente, id_agencia, id_trainer, fecha_hora
          FROM asistencia
          WHERE id_cliente = ?
            AND fecha_hora BETWEEN ? AND ?
          ORDER BY fecha_hora DESC
          LIMIT ? OFFSET ?
        """;
        try (Connection cn = db.getConnection(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, idCliente);
            ps.setObject(2, desde);
            ps.setObject(3, hasta);
            ps.setInt(4, limit);
            ps.setInt(5, offset);
            List<Asistencia> out = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Asistencia a = new Asistencia();
                    a.setIdAsistencia(rs.getLong("id_asistencia"));
                    a.setIdCliente(rs.getLong("id_cliente"));
                    a.setIdAgencia(rs.getLong("id_agencia"));
                    long t = rs.getLong("id_trainer"); a.setIdTrainer(rs.wasNull()? null : t);
                    a.setFechaHora(rs.getObject("fecha_hora", OffsetDateTime.class));
                    out.add(a);
                }
            }
            return out;
        }
    }
    
    public List<Asistencia> listarPorEntrenador(long idTrainer) throws SQLException {
        final String sql = """
            SELECT id_asistencia, id_cliente, id_agencia, id_trainer, fecha_hora
            FROM asistencia
            WHERE id_trainer = ?
            ORDER BY fecha_hora DESC
        """;

        List<Asistencia> out = new ArrayList<>();
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, idTrainer);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Asistencia a = new Asistencia();
                    a.setIdAsistencia(rs.getLong("id_asistencia"));
                    a.setIdCliente(rs.getLong("id_cliente"));
                    a.setIdAgencia(rs.getLong("id_agencia"));
                    long t = rs.getLong("id_trainer");
                    a.setIdTrainer(rs.wasNull() ? null : t);
                    a.setFechaHora(rs.getObject("fecha_hora", java.time.OffsetDateTime.class));
                    out.add(a);
                }
            }
        }
        return out;
    }

}
