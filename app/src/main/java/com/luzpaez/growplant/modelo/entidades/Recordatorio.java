package com.luzpaez.growplant.modelo.entidades;

public class Recordatorio {
    private String id;
    private String descripcion;
    private String fecha;
    private Planta planta;

    public Recordatorio() {}

    public Recordatorio(String id, String descripcion, String fecha, Planta planta) {
        this.id = id;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.planta = planta;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public Planta getPlanta() { return planta; }
    public void setPlanta(Planta planta) { this.planta = planta; }
}
