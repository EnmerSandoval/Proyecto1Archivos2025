/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.repository;

import com.enmer.fitmanager.config.DBConnection;
import com.enmer.fitmanager.model.Agencia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Admin
 */
public class AgenciaRepository {
    
    private Agencia map(ResultSet rs) throws SQLException {
        Agencia a = new Agencia();
        a.setIdAgencia(rs.getLong("id_agencia"));
        a.setNombre(rs.getString("nombre"));
        a.setDireccion(rs.getString("direccion"));
        a.setTipo(rs.getString("tipo"));
        return a;
    }

    public Optional<Agencia> findById(Long idAgencia) throws SQLException {
        String sql = """
            SELECT id_agencia, nombre, direccion, tipo
            FROM agencia
            WHERE id_agencia = ?
            """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idAgencia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public List<Agencia> listAll(int limit, int offset) throws SQLException {
        String sql = """
            SELECT id_agencia, nombre, direccion, tipo
            FROM agencia
            ORDER BY nombre
            LIMIT ? OFFSET ?
            """;
        List<Agencia> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Math.max(limit, 1));
            ps.setInt(2, Math.max(offset, 0));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Agencia> listForCombo() throws SQLException {
        String sql = "SELECT id_agencia, nombre, tipo FROM agencia ORDER BY nombre";
        List<Agencia> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Agencia a = new Agencia();
                a.setIdAgencia(rs.getLong("id_agencia"));
                a.setNombre(rs.getString("nombre"));
                a.setTipo(rs.getString("tipo"));
                list.add(a);
            }
        }
        return list;
    }
}
