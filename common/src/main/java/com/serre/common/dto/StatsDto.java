package com.serre.common.dto;

import java.io.Serializable;

public class StatsDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private long totalSerres;
    private long serresNormales;
    private long serresEnAlerte;
    private long serresInactives;
    private long serresEnPanne;
    private long alertesActives;
    private long interventionsEnAttente;
    private long interventionsEnCours;
    private long interventionsCloturees;
    private long totalMesuresHistorique;

    public StatsDto() {
    }

    public long getTotalSerres() { return totalSerres; }
    public void setTotalSerres(long totalSerres) { this.totalSerres = totalSerres; }

    public long getSerresNormales() { return serresNormales; }
    public void setSerresNormales(long serresNormales) { this.serresNormales = serresNormales; }

    public long getSerresEnAlerte() { return serreSafe(serresEnAlerte); }
    public void setSerresEnAlerte(long serresEnAlerte) { this.serresEnAlerte = serresEnAlerte; }

    public long getSerresInactives() { return serresInactives; }
    public void setSerresInactives(long serresInactives) { this.serresInactives = serresInactives; }

    public long getSerresEnPanne() { return serresEnPanne; }
    public void setSerresEnPanne(long serresEnPanne) { this.serresEnPanne = serresEnPanne; }

    public long getAlertesActives() { return alertesActives; }
    public void setAlertesActives(long alertesActives) { this.alertesActives = alertesActives; }

    public long getInterventionsEnAttente() { return interventionsEnAttente; }
    public void setInterventionsEnAttente(long interventionsEnAttente) { this.interventionsEnAttente = interventionsEnAttente; }

    public long getInterventionsEnCours() { return interventionsEnCours; }
    public void setInterventionsEnCours(long interventionsEnCours) { this.interventionsEnCours = interventionsEnCours; }

    public long getInterventionsCloturees() { return interventionsCloturees; }
    public void setInterventionsCloturees(long interventionsCloturees) { this.interventionsCloturees = interventionsCloturees; }

    public long getTotalMesuresHistorique() { return totalMesuresHistorique; }
    public void setTotalMesuresHistorique(long totalMesuresHistorique) { this.totalMesuresHistorique = totalMesuresHistorique; }

    private long serreSafe(long v) { return v; }
}
