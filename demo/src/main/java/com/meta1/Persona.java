package com.meta1;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Persona {
    private int id;
    private String nombre;
    private List<String> telefonos;
    private List<Direccion> direcciones;

    public Persona(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        this.telefonos = new ArrayList<>();
        this.direcciones = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public List<String> getTelefonos() { return telefonos; }
    public void setTelefonos(List<String> telefonos) { this.telefonos = telefonos; }
    public void addTelefono(String telefono) { this.telefonos.add(telefono); }
    
    public List<Direccion> getDirecciones() { return direcciones; }
    public void setDirecciones(List<Direccion> direcciones) { this.direcciones = direcciones; }
    public void addDireccion(Direccion direccion) { this.direcciones.add(direccion); }

    // Helpers para la tabla de JavaFX
    public String getTelefonosString() { return String.join(", ", telefonos); }
    public String getDireccionesString() {
        return direcciones.stream().map(Direccion::toString).collect(Collectors.joining(" | "));
    }
}