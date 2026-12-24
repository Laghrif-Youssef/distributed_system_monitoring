package com.serre.common.model;

import java.io.Serializable;

public class Ressource implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String nom;
    private String type;

    public Ressource() {
    }

    public Ressource(String id, String nom, String type) {
        this.id = id;
        this.nom = nom;
        this.type = type;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
