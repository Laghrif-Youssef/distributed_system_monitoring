package com.serre.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Intervention implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String serreId;
    private String titre;
    private String description;
    private InterventionStatus statut = InterventionStatus.EN_ATTENTE;
    private String equipeId;
    private String ressourceId;
    private String technicien;
    private LocalDateTime dateCreation;
    private LocalDateTime dateAffectation;
    private LocalDateTime datePriseEnCharge;
    private LocalDateTime dateCloture;
    private String commentaireCloture;

    public Intervention() {
    }

    public Intervention(String id, String serreId, String titre, String description) {
        this.id = id;
        this.serreId = serreId;
        this.titre = titre;
        this.description = description;
        this.statut = InterventionStatus.EN_ATTENTE;
        this.dateCreation = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSerreId() { return serreId; }
    public void setSerreId(String serreId) { this.serreId = serreId; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public InterventionStatus getStatut() { return statut; }
    public void setStatut(InterventionStatus statut) { this.statut = statut; }

    public String getEquipeId() { return equipeId; }
    public void setEquipeId(String equipeId) { this.equipeId = equipeId; }

    public String getRessourceId() { return ressourceId; }
    public void setRessourceId(String ressourceId) { this.ressourceId = ressourceId; }

    public String getTechnicien() { return technicien; }
    public void setTechnicien(String technicien) { this.technicien = technicien; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public LocalDateTime getDateAffectation() { return dateAffectation; }
    public void setDateAffectation(LocalDateTime dateAffectation) { this.dateAffectation = dateAffectation; }

    public LocalDateTime getDatePriseEnCharge() { return datePriseEnCharge; }
    public void setDatePriseEnCharge(LocalDateTime datePriseEnCharge) { this.datePriseEnCharge = datePriseEnCharge; }

    public LocalDateTime getDateCloture() { return dateCloture; }
    public void setDateCloture(LocalDateTime dateCloture) { this.dateCloture = dateCloture; }

    public String getCommentaireCloture() { return commentaireCloture; }
    public void setCommentaireCloture(String commentaireCloture) { this.commentaireCloture = commentaireCloture; }
}
