package com.meta1;

import java.util.ArrayList;
import java.util.List;

public class Persona {
    private int id;
    private String nombre;
    // La dirección ahora es una lista de objetos Direccion
    private List<Direccion> direcciones; 
    private List<String> telefonos;

    // Actualizamos el constructor para no pedir la dirección como String
    public Persona(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
        this.direcciones = new ArrayList<>();
        this.telefonos = new ArrayList<>();
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public List<Direccion> getDirecciones() { return direcciones; }
    public void setDirecciones(List<Direccion> direcciones) { this.direcciones = direcciones; }
    
    public List<String> getTelefonos() { return telefonos; }
    public void setTelefonos(List<String> telefonos) { this.telefonos = telefonos; }
    
    // Métodos para agregar elementos individuales a las listas
    public void addTelefono(String telefono) { this.telefonos.add(telefono); }
    public void addDireccion(Direccion direccion) { this.direcciones.add(direccion); }
    
    // Métodos clave para que la tabla de JavaFX pueda mostrar los datos concatenados
    public String getTelefonosString() {
        return String.join(", ", telefonos);
    }
    
    public String getDireccionesString() {
        List<String> direccionesTexto = new ArrayList<>();
        for (Direccion dir : direcciones) {
            direccionesTexto.add(dir.toString());
        }
        return String.join(" | ", direccionesTexto);
    }
}