package com.serre.rmiclient;

import com.serre.common.dto.StatsDto;
import com.serre.common.model.Alert;
import com.serre.common.model.Equipe;
import com.serre.common.model.Intervention;
import com.serre.common.model.Ressource;
import com.serre.common.model.Serre;
import com.serre.common.model.ThresholdConfig;
import com.serre.common.rmi.AlertRmiService;
import com.serre.common.rmi.InterventionRmiService;
import com.serre.common.rmi.SerreRmiService;
import com.serre.common.rmi.ThresholdRmiService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

/**
 * Client Java de démonstration des services RMI (serres, alertes, seuils, interventions).
 */
public class RmiClientTestApp {
    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("RMI_HOST", "localhost");
        int port = Integer.parseInt(System.getenv().getOrDefault("RMI_REGISTRY_PORT", "1099"));

        System.out.println("=== Connexion au Registry RMI (" + host + ":" + port + ") ===");
        Registry registry = LocateRegistry.getRegistry(host, port);

        SerreRmiService serreService = (SerreRmiService) registry.lookup("SerreRmiService");
        AlertRmiService alertService = (AlertRmiService) registry.lookup("AlertRmiService");
        ThresholdRmiService thresholdService = (ThresholdRmiService) registry.lookup("ThresholdRmiService");
        InterventionRmiService interventionService = (InterventionRmiService) registry.lookup("InterventionRmiService");

        List<Serre> serres = serreService.getAllSerres();
        System.out.println("\n[1] Serres connues (" + serres.size() + ") :");
        serres.forEach(s -> System.out.println("  - " + s.getId() + " | " + s.getNom() + " | " + s.getStatut()));

        StatsDto stats = serreService.getStats();
        System.out.println("\n[2] Statistiques : totalSerres=" + stats.getTotalSerres()
                + ", alertesActives=" + stats.getAlertesActives()
                + ", mesuresHistorique=" + stats.getTotalMesuresHistorique());

        ThresholdConfig thresholds = thresholdService.getThresholds();
        System.out.println("\n[3] Seuils actuels : tempMax=" + thresholds.getTempMax()
                + ", humAirMin=" + thresholds.getHumiditeAirMin());

        List<Alert> alerts = alertService.getActiveAlerts();
        System.out.println("\n[4] Alertes actives (" + alerts.size() + ")");

        List<Equipe> equipes = interventionService.getEquipes();
        List<Ressource> ressources = interventionService.getRessources();
        System.out.println("\n[5] Démonstration cycle complet d'intervention :");
        Intervention created = interventionService.createIntervention(
                serres.isEmpty() ? "SERRE_01" : serres.get(0).getId(),
                "Contrôle RMI", "Intervention créée via client RMI");
        System.out.println("  Créée : " + created.getId() + " (" + created.getStatut() + ")");

        String eqId = equipes.get(0).getId();
        String resId = ressources.get(0).getId();
        Intervention assigned = interventionService.assignIntervention(created.getId(), eqId, resId);
        System.out.println("  Affectée : " + assigned.getStatut() + " à " + eqId + " / " + resId);

        // Test d'affectation concurrente/incompatible sur la même équipe
        Intervention second = interventionService.createIntervention("SERRE_01", "Test conflit", "Doit échouer");
        try {
            interventionService.assignIntervention(second.getId(), eqId, null);
        } catch (Exception e) {
            System.out.println("  Conflit détecté comme attendu : " + e.getMessage());
        }

        Intervention started = interventionService.startIntervention(assigned.getId(), "tech-rmi");
        System.out.println("  Prise en charge : " + started.getStatut());

        Intervention closed = interventionService.closeIntervention(started.getId(), "Vérification OK");
        System.out.println("  Clôturée : " + closed.getStatut());
    }
}
