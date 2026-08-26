package com.meta1;

public class Direccion {
    private int id;
    private String calle;
    private String ciudad;

    public Direccion(int id, String calle, String ciudad) {
        this.id = id;
        this.calle = calle;
        this.ciudad = ciudad;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getCalle() { return calle; }
    public void setCalle(String calle) { this.calle = calle; }
    
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    // Este método nos ayudará a imprimir la dirección fácilmente en JavaFX
    @Override
    public String toString() {
        return calle + ", " + ciudad;
    }
}