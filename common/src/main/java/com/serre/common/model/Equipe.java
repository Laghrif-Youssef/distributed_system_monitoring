package com.serre.common.model;

import java.io.Serializable;

public class Equipe implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String nom;
    private String specialite;

    public Equipe() {
    }

    public Equipe(String id, String nom, String specialite) {
        this.id = id;
        this.nom = nom;
        this.specialite = specialite;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
}
