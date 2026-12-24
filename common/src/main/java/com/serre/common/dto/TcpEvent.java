package com.serre.common.dto;

import com.serre.common.model.SensorType;
import com.serre.common.model.TcpEventType;

import java.io.Serializable;
import java.time.LocalDateTime;

public class TcpEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    private TcpEventType type;
    private String serreId;
    private String nom;
    private String site;
    private Double surface;
    private SensorType capteur;
    private Double valeur;
    private Double seuil;
    private String message;
    private LocalDateTime timestamp;

    public TcpEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public static TcpEvent identification(String serreId, String nom, String site, double surface) {
        TcpEvent event = new TcpEvent();
        event.setType(TcpEventType.IDENTIFICATION);
        event.setSerreId(serreId);
        event.setNom(nom);
        event.setSite(site);
        event.setSurface(surface);
        return event;
    }

    public static TcpEvent heartbeat(String serreId) {
        TcpEvent event = new TcpEvent();
        event.setType(TcpEventType.HEARTBEAT);
        event.setSerreId(serreId);
        return event;
    }

    public TcpEventType getType() { return type; }
    public void setType(TcpEventType type) { this.type = type; }

    public String getSerreId() { return serreId; }
    public void setSerreId(String serreId) { this.serreId = serreId; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getSite() { return site; }
    public void setSite(String site) { this.site = site; }

    public Double getSurface() { return surface; }
    public void setSurface(Double surface) { this.surface = surface; }

    public SensorType getCapteur() { return capteur; }
    public void setCapteur(SensorType capteur) { this.capteur = capteur; }

    public Double getValeur() { return valeur; }
    public void setValeur(Double valeur) { this.valeur = valeur; }

    public Double getSeuil() { return seuil; }
    public void setSeuil(Double seuil) { this.seuil = seuil; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
