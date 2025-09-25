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
    
    public AsistenciaRepository(DBConnection db ){
        this.db = db;
    }
    
    public void insert(Asistencia a) throws SQLException{
        String sql = "INSERT INTO asistencia (id_cliente, id_agencia, id_trainer, fecha_hora) VALUES (?,?,?,?)";
            try (Connection cn = db.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)) {
             ps.setLong(1, a.getIdCliente());
             ps.setLong(2, a.getIdAsistencia());
             if (a.getIdTrainer() == null) {
                 ps.setNull(3, Types.BIGINT);
             } else {
                 ps.setLong(3, a.getIdTrainer());
             }
             ps.setObject(4, a.getFechaHora()); 
             ps.executeUpdate();
           }
    }
    
    public List<Asistencia> listByCliente(Long idCliente, OffsetDateTime desde, OffsetDateTime hasta, int limit, int offset) throws SQLException{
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
    
}
