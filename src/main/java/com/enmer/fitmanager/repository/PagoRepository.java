/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.enmer.fitmanager.repository;

import com.enmer.fitmanager.config.DBConnection;
import com.enmer.fitmanager.model.MetodoPago;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Admin
 */
public class PagoRepository {
    
    public void registrarPago(
            long idCliente,
            long idPlan,
            int meses,
            Date periodoInicio,
            Date periodoFin,
            BigDecimal monto,
            int idMetodo,
            long idAgencia,
            long idUsuario,
            String referencia) throws SQLException {

        String sql = """
            INSERT INTO pago_membresia
            (id_cliente, id_plan, meses, periodo_inicio, periodo_fin, monto, id_metodo, id_agencia, id_usuario, referencia)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idCliente);
            ps.setLong(2, idPlan);
            ps.setInt(3, meses);
            ps.setDate(4, periodoInicio);
            ps.setDate(5, periodoFin);
            ps.setBigDecimal(6, monto);
            ps.setInt(7, idMetodo);
            ps.setLong(8, idAgencia);
            ps.setLong(9, idUsuario);
            ps.setString(10, referencia);
            ps.executeUpdate();
        }
    }

    public List<MetodoPago> listarMetodosPago() throws SQLException {
        String sql = "SELECT id_metodo, nombre FROM cat_metodo_pago WHERE activo = true ORDER BY nombre";
        List<MetodoPago> metodos = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MetodoPago mp = new MetodoPago();
                mp.setIdMetodo(rs.getInt("id_metodo"));
                mp.setNombre(rs.getString("nombre"));
                metodos.add(mp);
            }
        }
        return metodos;
    }
    
   
    public void registrarPagoSimple(
            long idCliente,
            long idPlan,
            int meses,
            int idMetodo,
            long idAgencia,
            long idUsuario,
            String referencia
    ) throws SQLException {

        String sql = """
            INSERT INTO pago_membresia
              (id_cliente, id_plan, meses, periodo_inicio, periodo_fin, monto,
               id_metodo, id_agencia, id_usuario, referencia)
            VALUES (?, ?, ?, NULL, NULL, NULL, ?, ?, ?, ?)
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idCliente);
            ps.setLong(2, idPlan);
            ps.setInt(3, meses);
            ps.setInt(4, idMetodo);
            ps.setLong(5, idAgencia);
            ps.setLong(6, idUsuario);
            ps.setString(7, referencia);
            ps.executeUpdate();
        }
    }

    
}
