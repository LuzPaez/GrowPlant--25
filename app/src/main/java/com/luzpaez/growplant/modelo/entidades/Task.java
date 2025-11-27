package com.luzpaez.growplant.modelo.entidades;

public class Task {
    private String id;
    private String plantName;
    private String taskDescription;
    private String dueDate;
    private String imageUrl;
    private boolean isCompleted;
    private boolean puntajeOtorgado;

    public Task() {}

    public Task(String id, String plantName, String taskDescription, String dueDate, String imageUrl, boolean isCompleted) {
        this.id = id;
        this.plantName = plantName;
        this.taskDescription = taskDescription;
        this.dueDate = dueDate;
        this.imageUrl = imageUrl;
        this.isCompleted = isCompleted;
    }

    // Getters y Setters
    public String getId() { return id; }
    public String getPlantName() { return plantName; }
    public String getTaskDescription() { return taskDescription; }
    public String getDueDate() { return dueDate; }
    public String getImageUrl() { return imageUrl; }
    public boolean isCompleted() { return isCompleted; }

    public void setId(String id) { this.id = id; }
    public void setPlantName(String plantName) { this.plantName = plantName; }
    public void setTaskDescription(String taskDescription) { this.taskDescription = taskDescription; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setCompleted(boolean completed) { isCompleted = completed; }


    public boolean isPuntajeOtorgado() {
        return puntajeOtorgado;
    }
    public void setPuntajeOtorgado(boolean puntajeOtorgado) {
        this.puntajeOtorgado = puntajeOtorgado;
    }
}
