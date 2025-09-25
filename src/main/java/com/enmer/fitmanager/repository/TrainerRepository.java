    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.repository;

import com.enmer.fitmanager.config.DBConnection;
import com.enmer.fitmanager.model.Trainer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Admin
 */
public class TrainerRepository {
    
    public List<Trainer> listAllActive() throws SQLException {
        String sql = """
            SELECT u.id_usuario,
                   (u.nombre || ' ' || u.apellidos) AS nombre_completo
            FROM usuario u
            JOIN tipo_rol r   ON r.id_rol = u.id_rol
            JOIN cat_estado e ON e.id_estado = u.id_estado
            WHERE r.nombre = 'ENTRENADOR'
              AND e.nombre = 'ACTIVO'
            ORDER BY u.nombre, u.apellidos
            """;
        List<Trainer> out = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new Trainer(
                    rs.getObject("id_usuario", Long.class),
                    rs.getString("nombre_completo")
                ));
            }
        }
        return out;
    }

    public List<Trainer> listActiveByAgency(Long idAgencia) throws SQLException {
        String sql = """
            SELECT u.id_usuario,
                   (u.nombre || ' ' || u.apellidos) AS nombre_completo
            FROM usuario u
            JOIN tipo_rol r   ON r.id_rol = u.id_rol
            JOIN cat_estado e ON e.id_estado = u.id_estado
            WHERE r.nombre = 'ENTRENADOR'
              AND e.nombre = 'ACTIVO'
              AND u.id_agencia = ?
            ORDER BY u.nombre, u.apellidos
            """;
        List<Trainer> out = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, idAgencia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Trainer(
                        rs.getObject("id_usuario", Long.class),
                        rs.getString("nombre_completo")
                    ));
                }
            }
        }
        return out;
    }
}
