package com.enmer.fitmanager.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:postgresql://localhost:5433/fitmanager";
    private static final String USER = "fit_user";
    private static final String PASS = "fit_pass";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException ex){
            System.out.println("Error al conectar con la base de datos: " + ex.getMessage());
            return null;
        }
    }
}
