package com.luzpaez.growplant.modelo.entidades;

import java.io.Serializable;

public class PlantaGeneral implements Serializable {

    private int id;
    private String nombreCientifico;
    private String nombreComun;
    private String familia;
    private String urlImagen;
    private String resumenGeneral;
    private String descripcionBotanica;
    private PropiedadesYUsos propiedadesYUsos;
    private String cultivoYRiego;
    private String cosechaYManejo;

    public static class PropiedadesYUsos implements Serializable {
        private boolean alimenticio;
        private boolean medicinal;
        private boolean ornamental;

        // Getters y setters
        public boolean isAlimenticio() { return alimenticio; }
        public void setAlimenticio(boolean alimenticio) { this.alimenticio = alimenticio; }
        public boolean isMedicinal() { return medicinal; }
        public void setMedicinal(boolean medicinal) { this.medicinal = medicinal; }
        public boolean isOrnamental() { return ornamental; }
        public void setOrnamental(boolean ornamental) { this.ornamental = ornamental; }
    }

    // Getters y setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombreCientifico() { return nombreCientifico; }
    public void setNombreCientifico(String nombreCientifico) { this.nombreCientifico = nombreCientifico; }

    public String getNombreComun() { return nombreComun; }
    public void setNombreComun(String nombreComun) { this.nombreComun = nombreComun; }

    public String getFamilia() { return familia; }
    public void setFamilia(String familia) { this.familia = familia; }

    public String getUrlImagen() { return urlImagen; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }

    public String getResumenGeneral() { return resumenGeneral; }
    public void setResumenGeneral(String resumenGeneral) { this.resumenGeneral = resumenGeneral; }

    public String getDescripcionBotanica() { return descripcionBotanica; }
    public void setDescripcionBotanica(String descripcionBotanica) { this.descripcionBotanica = descripcionBotanica; }

    public PropiedadesYUsos getPropiedadesYUsos() { return propiedadesYUsos; }
    public void setPropiedadesYUsos(PropiedadesYUsos propiedadesYUsos) { this.propiedadesYUsos = propiedadesYUsos; }

    public String getCultivoYRiego() { return cultivoYRiego; }
    public void setCultivoYRiego(String cultivoYRiego) { this.cultivoYRiego = cultivoYRiego; }

    public String getCosechaYManejo() { return cosechaYManejo; }
    public void setCosechaYManejo(String cosechaYManejo) { this.cosechaYManejo = cosechaYManejo; }
}
