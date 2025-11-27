package com.luzpaez.growplant.modelo.entidades;

public class Insignia {
    private String id;
    private String nombre;
    private String descripcion;
    private String fechaDesbloqueada;
    private String imagenRes;

    public Insignia() {} // Constructor vacío necesario para Firebase

    public Insignia(String id, String nombre, String descripcion, String fechaDesbloqueada, String imagenRes) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaDesbloqueada = fechaDesbloqueada;
        this.imagenRes = imagenRes;
    }

    // Getters y setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getFechaDesbloqueada() { return fechaDesbloqueada; }
    public void setFechaDesbloqueada(String fechaDesbloqueada) { this.fechaDesbloqueada = fechaDesbloqueada; }

    public String getImagenRes() { return imagenRes; }
    public void setImagenRes(String imagenRes) { this.imagenRes = imagenRes; }
}
