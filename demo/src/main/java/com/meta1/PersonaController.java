package com.meta1;

import java.util.List;

public class PersonaController {
    private final IPersonaDAO dao;

    public PersonaController(IPersonaDAO dao) {
        this.dao = dao;
    }
    

    public boolean registrarPersona(Persona persona) {
        if (persona.getNombre().isEmpty() || persona.getTelefonos().isEmpty() || persona.getDirecciones().isEmpty()) {
            return false;
        }
        return dao.insertarPersona(persona);
    }

    public List<Persona> listarPersonas() {
        return dao.obtenerTodasLasPersonas();
    }

    public boolean modificarPersona(Persona persona) {
        return dao.actualizarPersona(persona);
    }

    public boolean darDeBaja(int id) {
        return dao.eliminarPersona(id);
    }
}