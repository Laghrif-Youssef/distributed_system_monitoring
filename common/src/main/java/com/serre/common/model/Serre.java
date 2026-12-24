package com.serre.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Serre implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String nom;
    private String site;
    private double surface;
    private SerreStatus statut = SerreStatus.NORMALE;
    private Mesure derniereMesure;
    private LocalDateTime dernierMessage;

    public Serre() {
    }

    public Serre(String id, String nom, String site, double surface) {
        this.id = id;
        this.nom = nom;
        this.site = site;
        this.surface = surface;
        this.statut = SerreStatus.NORMALE;
        this.dernierMessage = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getSite() { return site; }
    public void setSite(String site) { this.site = site; }

    public double getSurface() { return surface; }
    public void setSurface(double surface) { this.surface = surface; }

    public SerreStatus getStatut() { return statut; }
    public void setStatut(SerreStatus statut) { this.statut = statut; }

    public Mesure getDerniereMesure() { return derniereMesure; }
    public void setDerniereMesure(Mesure derniereMesure) { this.derniereMesure = derniereMesure; }

    public LocalDateTime getDernierMessage() { return dernierMessage; }
    public void setDernierMessage(LocalDateTime dernierMessage) { this.dernierMessage = dernierMessage; }
}
