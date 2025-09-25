/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.repository;

import com.enmer.fitmanager.config.DBConnection;
import com.enmer.fitmanager.model.Rol;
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
public class RolRepository {
   private Rol map(ResultSet rs) throws SQLException {
        Rol r = new Rol();
        r.setId(rs.getShort("id_rol"));
        r.setNombre(rs.getString("nombre"));
        return r;
    }

    public Optional<Rol> findById(Long idRol) throws SQLException {
        String sql = """
            SELECT id_rol, nombre
            FROM tipo_rol
            WHERE id_rol = ?
            """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idRol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public List<Rol> listAll() throws SQLException {
        String sql = """
            SELECT id_rol, nombre
            FROM tipo_rol
            ORDER BY nombre;
            """;
        List<Rol> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Rol> listForCombo() throws SQLException {
        String sql = "SELECT id_rol, nombre FROM tipo_rol ORDER BY nombre";
        List<Rol> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Rol r = new Rol();
                r.setId(rs.getShort("id_rol"));
                r.setNombre(rs.getString("nombre"));
                list.add(r);
            }
        }
        return list;
    } 
}
