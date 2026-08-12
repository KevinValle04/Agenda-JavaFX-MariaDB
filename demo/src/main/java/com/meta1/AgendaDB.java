package com.meta1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class AgendaDB {
    private static final String URL = "jdbc:mariadb://localhost:3306/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";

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