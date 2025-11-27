package com.luzpaez.growplant.modelo.entidades;

public class Usuario {
    private String userId;
    private String nombreUsuario; // cambiar nombre por nombreUsuario para que coincida con Firebase
    private String email; // si todavía no lo tienes en Firebase, agrégalo cuando registres usuarios
    private String fotoPerfilUrl;
    private String objetivoCultivo;
    private int puntajeAcumulado;
    private int tareasTotalesCompletadas;
    private boolean aceptoTerminos;
    private int tareasPendientes;


    // Constructor vacío obligatorio para Firebase
    public Usuario() {}

    public Usuario(String userId, String nombreUsuario, String email, String fotoPerfilUrl, String objetivoCultivo, boolean aceptoTerminos) {
        this.userId = userId;
        this.nombreUsuario = nombreUsuario;
        this.email = email;
        this.fotoPerfilUrl = fotoPerfilUrl;
        this.objetivoCultivo = objetivoCultivo;
        this.aceptoTerminos = aceptoTerminos;
    }

    // Constructor completo con objetivoCultivo
    public Usuario(String userId, String nombreUsuario, String email, String fotoPerfilUrl, String objetivoCultivo) {
        this.userId = userId;
        this.nombreUsuario = nombreUsuario;
        this.email = email;
        this.fotoPerfilUrl = fotoPerfilUrl;
        this.objetivoCultivo = objetivoCultivo;
    }

    // Getters y setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFotoPerfilUrl() {
        return fotoPerfilUrl;
    }

    public void setFotoPerfilUrl(String fotoPerfilUrl) {
        this.fotoPerfilUrl = fotoPerfilUrl;
    }

    public String getObjetivoCultivo() {
        return objetivoCultivo;
    }

    public void setObjetivoCultivo(String objetivoCultivo) {
        this.objetivoCultivo = objetivoCultivo;
    }

    public int getPuntajeAcumulado() {
        return puntajeAcumulado;
    }

    public void setPuntajeAcumulado(int puntajeAcumulado) {
        this.puntajeAcumulado = puntajeAcumulado;
    }
    public int getTareasTotalesCompletadas() {
        return tareasTotalesCompletadas;
    }

    public void setTareasTotalesCompletadas(int tareasTotalesCompletadas) {
        this.tareasTotalesCompletadas = tareasTotalesCompletadas;
    }

    public boolean isAceptoTerminos() {
        return aceptoTerminos;
    }

    public void setAceptoTerminos(boolean aceptoTerminos) {
        this.aceptoTerminos = aceptoTerminos;
    }

    public int getTareasPendientes() {
        return tareasPendientes;
    }

    public void setTareasPendientes(int tareasPendientes) {
        this.tareasPendientes = tareasPendientes;
    }




}
