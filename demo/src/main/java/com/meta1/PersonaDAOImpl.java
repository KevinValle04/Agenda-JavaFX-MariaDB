package com.meta1;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAOImpl implements IPersonaDAO  {

    // ALTA
    public boolean insertarPersona(Persona persona) {
        // Ya no insertamos la dirección directamente en Personas
        String sqlPersona = "INSERT INTO Personas (nombre) VALUES (?)";
        String sqlTelefono = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
        String sqlRelacionDir = "INSERT INTO Persona_Direccion (persona_id, direccion_id) VALUES (?, ?)";
        
        try (Connection conn = AgendaDB.getConnection()) {
            conn.setAutoCommit(false); // Iniciar transacción
            
            try (PreparedStatement pstmt = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, persona.getNombre());
                pstmt.executeUpdate();
                
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    persona.setId(idGenerado);
                    
                    // Insertar teléfonos
                    try (PreparedStatement tstmt = conn.prepareStatement(sqlTelefono)) {
                        for (String tel : persona.getTelefonos()) {
                            tstmt.setInt(1, idGenerado);
                            tstmt.setString(2, tel.trim());
                            tstmt.executeUpdate();
                        }
                    }
                    
                    // Vincular direcciones
                    try (PreparedStatement dstmt = conn.prepareStatement(sqlRelacionDir)) {
                        for (Direccion dir : persona.getDirecciones()) {
                            // Primero nos aseguramos de que la dirección exista en la BD y obtenemos su ID
                            int idDireccion = obtenerOInsertarDireccion(dir, conn);
                            
                            dstmt.setInt(1, idGenerado);
                            dstmt.setInt(2, idDireccion);
                            dstmt.executeUpdate();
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

    // MÉTODO DE APOYO: Maneja la lógica de compartir direcciones
    private int obtenerOInsertarDireccion(Direccion dir, Connection conn) throws SQLException {
        // Verificamos si la dirección ya existe para que varias personas puedan compartirla
        String sqlCheck = "SELECT id FROM Direcciones WHERE calle = ? AND ciudad = ?";
        try (PreparedStatement pstmtCheck = conn.prepareStatement(sqlCheck)) {
            pstmtCheck.setString(1, dir.getCalle());
            pstmtCheck.setString(2, dir.getCiudad());
            ResultSet rs = pstmtCheck.executeQuery();
            if (rs.next()) {
                return rs.getInt("id"); // Si ya existe, devolvemos su ID
            }
        }
        
        // Si no existe, la insertamos
        String sqlInsert = "INSERT INTO Direcciones (calle, ciudad) VALUES (?, ?)";
        try (PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            pstmtInsert.setString(1, dir.getCalle());
            pstmtInsert.setString(2, dir.getCiudad());
            pstmtInsert.executeUpdate();
            ResultSet rs = pstmtInsert.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        throw new SQLException("No se pudo obtener ni insertar la dirección.");
    }

    // CONSULTA (Listar todos)
    public List<Persona> obtenerTodasLasPersonas() {
        List<Persona> lista = new ArrayList<>();
        String sql = "SELECT * FROM Personas";
        
        try (Connection conn = AgendaDB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                Persona p = new Persona(rs.getInt("id"), rs.getString("nombre"));
                p.setTelefonos(obtenerTelefonosPorPersona(p.getId(), conn));
                p.setDirecciones(obtenerDireccionesPorPersona(p.getId(), conn));
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Método de apoyo para las consultas de teléfono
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
    
    // Método de apoyo para las consultas de direcciones (INNER JOIN)
    private List<Direccion> obtenerDireccionesPorPersona(int personaId, Connection conn) throws SQLException {
        List<Direccion> direcciones = new ArrayList<>();
        String sql = "SELECT d.id, d.calle, d.ciudad FROM Direcciones d " +
                     "INNER JOIN Persona_Direccion pd ON d.id = pd.direccion_id " +
                     "WHERE pd.persona_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, personaId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    direcciones.add(new Direccion(rs.getInt("id"), rs.getString("calle"), rs.getString("ciudad")));
                }
            }
        }
        return direcciones;
    }

    // MODIFICACIÓN
    public boolean actualizarPersona(Persona persona) {
        String sqlUpdatePersona = "UPDATE Personas SET nombre = ? WHERE id = ?";
        String sqlDeleteTelefonos = "DELETE FROM Telefonos WHERE personaId = ?";
        String sqlInsertTelefono = "INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)";
        String sqlDeleteDirecciones = "DELETE FROM Persona_Direccion WHERE persona_id = ?";
        String sqlInsertDireccion = "INSERT INTO Persona_Direccion (persona_id, direccion_id) VALUES (?, ?)";
        
        try (Connection conn = AgendaDB.getConnection()) {
            conn.setAutoCommit(false); 
            try (PreparedStatement pstmtP = conn.prepareStatement(sqlUpdatePersona);
                 PreparedStatement pstmtDelT = conn.prepareStatement(sqlDeleteTelefonos);
                 PreparedStatement pstmtInsT = conn.prepareStatement(sqlInsertTelefono);
                 PreparedStatement pstmtDelD = conn.prepareStatement(sqlDeleteDirecciones);
                 PreparedStatement pstmtInsD = conn.prepareStatement(sqlInsertDireccion)) {
                 
                // Actualizar Persona
                pstmtP.setString(1, persona.getNombre());
                pstmtP.setInt(2, persona.getId());
                pstmtP.executeUpdate();
                
                // Actualizar Teléfonos (Borrar y reinsertar)
                pstmtDelT.setInt(1, persona.getId());
                pstmtDelT.executeUpdate();
                for (String tel : persona.getTelefonos()) {
                    pstmtInsT.setInt(1, persona.getId());
                    pstmtInsT.setString(2, tel.trim());
                    pstmtInsT.executeUpdate();
                }
                
                // Actualizar Direcciones (Borrar relaciones viejas y reinsertar)
                pstmtDelD.setInt(1, persona.getId());
                pstmtDelD.executeUpdate();
                for (Direccion dir : persona.getDirecciones()) {
                    int idDireccion = obtenerOInsertarDireccion(dir, conn);
                    pstmtInsD.setInt(1, persona.getId());
                    pstmtInsD.setInt(2, idDireccion);
                    pstmtInsD.executeUpdate();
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