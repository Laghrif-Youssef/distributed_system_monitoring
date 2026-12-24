package com.serre.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Alert implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String serreId;
    private SensorType capteur;
    private AlertType type;
    private AlertStatus statut;
    private Double valeur;
    private Double seuil;
    private String message;
    private LocalDateTime dateCreation;
    private LocalDateTime dateResolution;

    public Alert() {
    }

    public Alert(String id, String serreId, SensorType capteur, AlertType type,
                 Double valeur, Double seuil, String message) {
        this.id = id;
        this.serreId = serreId;
        this.capteur = capteur;
        this.type = type;
        this.statut = AlertStatus.ACTIVE;
        this.valeur = valeur;
        this.seuil = seuil;
        this.message = message;
        this.dateCreation = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSerreId() { return serreId; }
    public void setSerreId(String serreId) { this.serreId = serreId; }

    public SensorType getCapteur() { return capteur; }
    public void setCapteur(SensorType capteur) { this.capteur = capteur; }

    public AlertType getType() { return type; }
    public void setType(AlertType type) { this.type = type; }

    public AlertStatus getStatut() { return statut; }
    public void setStatut(AlertStatus statut) { this.statut = statut; }

    public Double getValeur() { return valeur; }
    public void setValeur(Double valeur) { this.valeur = valeur; }

    public Double getSeuil() { return seuil; }
    public void setSeuil(Double seuil) { this.seuil = seuil; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateResolution() { return dateResolution; }
    public void setDateResolution(LocalDateTime dateResolution) { this.dateResolution = dateResolution; }
}
