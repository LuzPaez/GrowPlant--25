package com.luzpaez.growplant.modelo.entidades;

public class Novedad {
    private String id;
    private String tipo;      // "planta", "tarea", "insignia"
    private String mensaje;
    private String fecha;     // formato string, ej. "11/11/2025"
    private boolean visto;

    public Novedad() {}

    public Novedad(String id, String tipo, String mensaje, String fecha, boolean visto) {
        this.id = id;
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.fecha = fecha;
        this.visto = visto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public boolean isVisto() { return visto; }
    public void setVisto(boolean visto) { this.visto = visto; }
}
