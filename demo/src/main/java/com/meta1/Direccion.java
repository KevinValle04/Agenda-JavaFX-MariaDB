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

    public int getId() { return id; }
    public String getCalle() { return calle; }
    public String getCiudad() { return ciudad; }
    
    @Override
    public String toString() {
        return calle + ", " + ciudad;
    }
}