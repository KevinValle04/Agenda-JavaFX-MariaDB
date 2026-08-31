package com.meta1;

import java.util.List;

public interface IPersonaDAO {
    boolean insertarPersona(Persona persona);
    List<Persona> obtenerTodasLasPersonas();
    boolean actualizarPersona(Persona persona);
    boolean eliminarPersona(int id);
}