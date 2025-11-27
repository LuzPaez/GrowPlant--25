package com.luzpaez.growplant.modelo.entidades;

public class Planta {
    private String name;
    private String description;
    private String family;
    private String date;
    private int quantity;
    private String image_url;
    private String id;
    private String userId;
    private String infoIA;


    public Planta() {}

    public Planta(String name, String description, String family, String date, int quantity, String image_url) {
        this.name = name;
        this.description = description;
        this.family = family;
        this.date = date;
        this.quantity = quantity;
        this.image_url = image_url;

    }

    // Getters y setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFamily() { return family; }
    public void setFamily(String family) { this.family = family; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImage_url() { return image_url; }
    public void setImage_url(String image_url) { this.image_url = image_url; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getInfoIA() { return infoIA; }
    public void setInfoIA(String infoIA) { this.infoIA = infoIA; }

}
