package com.meta1;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {

    // ALTA
    public boolean insertarPersona(Persona persona) {
        String sqlPersona = "INSERT INTO Personas (nombre, direccion) VALUES (?, ?)";
        String sqlTelefono = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
        
        try (Connection conn = AgendaDB.getConnection()) {
            conn.setAutoCommit(false); // Iniciar transacción
            
            try (PreparedStatement pstmt = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, persona.getNombre());
                pstmt.setString(2, persona.getDireccion());
                pstmt.executeUpdate();
                
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    persona.setId(idGenerado);
                    
                    try (PreparedStatement tstmt = conn.prepareStatement(sqlTelefono)) {
                        for (String tel : persona.getTelefonos()) {
                            tstmt.setInt(1, idGenerado);
                            tstmt.setString(2, tel.trim());
                            tstmt.executeUpdate();
                        }
                    }
                }
                conn.commit(); // Confirmar cambios
                return true;
            } catch (SQLException e) {
                conn.rollback(); // Deshacer si hay error
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }

    // CONSULTA (Listar todos)
    public List<Persona> obtenerTodasLasPersonas() {
        List<Persona> lista = new ArrayList<>();
        String sql = "SELECT * FROM Personas";
        
        try (Connection conn = AgendaDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                Persona p = new Persona(rs.getInt("id"), rs.getString("nombre"), rs.getString("direccion"));
                p.setTelefonos(obtenerTelefonosPorPersona(p.getId(), conn));
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Método de apoyo para las consultas
    private List<String> obtenerTelefonosPorPersona(int personaId, Connection conn) throws SQLException {
        List<String> telefonos = new ArrayList<>();
        String sql = "SELECT telefono FROM Telefonos WHERE personaId = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    telefonos.add(rs.getString("telefono"));
                }
            }
        }
        return telefonos;
    }

    // MODIFICACIÓN
    public boolean actualizarPersona(Persona persona) {
        String sqlUpdatePersona = "UPDATE Personas SET nombre = ?, direccion = ? WHERE id = ?";
        String sqlDeleteTelefonos = "DELETE FROM Telefonos WHERE personaId = ?";
        String sqlInsertTelefono = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
        
        try (Connection conn = AgendaDB.getConnection()) {
            conn.setAutoCommit(false); 
            try (PreparedStatement pstmtP = conn.prepareStatement(sqlUpdatePersona);
                 PreparedStatement pstmtDelT = conn.prepareStatement(sqlDeleteTelefonos);
                 PreparedStatement pstmtInsT = conn.prepareStatement(sqlInsertTelefono)) {
                 
                pstmtP.setString(1, persona.getNombre());
                pstmtP.setString(2, persona.getDireccion());
                pstmtP.setInt(3, persona.getId());
                pstmtP.executeUpdate();
                
                pstmtDelT.setInt(1, persona.getId());
                pstmtDelT.executeUpdate();
                
                for (String tel : persona.getTelefonos()) {
                    pstmtInsT.setInt(1, persona.getId());
                    pstmtInsT.setString(2, tel.trim());
                    pstmtInsT.executeUpdate();
                }
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // BAJA
    public boolean eliminarPersona(int id) {
        String sql = "DELETE FROM Personas WHERE id = ?";
        try (Connection conn = AgendaDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}