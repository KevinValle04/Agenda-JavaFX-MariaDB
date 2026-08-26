package com.meta1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class AgendaDB {
    // Cambiamos mariadb por mysql y apuntamos a la nueva base de datos agendadb
    private static final String URL = "jdbc:mysql://localhost:3306/agendadb";
    
    // El usuario por defecto en una instalación nueva de MySQL suele ser root
    private static final String USER = "root"; 
    
    // ¡OJO! Sustituye esto por tu contraseña real de MySQL Workbench
    private static final String PASSWORD = "kevinvalle11"; 

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        System.out.println("Intentando conectar a la base de datos...");
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("¡Éxito! Conexión establecida correctamente.");
            }
        } catch (SQLException e) {
            System.err.println("Error de conexión.");
            e.printStackTrace();
        }
    }
}