package com.serre.server.service;

import com.serre.common.dto.StatsDto;
import com.serre.common.model.Intervention;
import com.serre.common.model.InterventionStatus;
import com.serre.common.model.Serre;
import com.serre.common.model.SerreStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatsService {
    private final SerreService serreService;
    private final AlertService alertService;
    private final InterventionService interventionService;

    public StatsService(SerreService serreService,
                        AlertService alertService,
                        InterventionService interventionService) {
        this.serreService = serreService;
        this.alertService = alertService;
        this.interventionService = interventionService;
    }

    public StatsDto getStats() {
        List<Serre> serres = serreService.getAllSerres();
        List<Intervention> interventions = interventionService.getAll();

        StatsDto dto = new StatsDto();
        dto.setTotalSerres(serres.size());
        dto.setSerresNormales(serres.stream().filter(s -> s.getStatut() == SerreStatus.NORMALE).count());
        dto.setSerresEnAlerte(serres.stream().filter(s -> s.getStatut() == SerreStatus.ALERTE).count());
        dto.setSerresInactives(serres.stream().filter(s -> s.getStatut() == SerreStatus.INACTIVE).count());
        dto.setSerresEnPanne(serres.stream().filter(s -> s.getStatut() == SerreStatus.PANNE_CAPTEUR).count());
        dto.setAlertesActives(alertService.getActiveAlerts().size());
        dto.setInterventionsEnAttente(interventions.stream().filter(i -> i.getStatut() == InterventionStatus.EN_ATTENTE).count());
        dto.setInterventionsEnCours(interventions.stream()
                .filter(i -> i.getStatut() == InterventionStatus.AFFECTEE || i.getStatut() == InterventionStatus.EN_COURS).count());
        dto.setInterventionsCloturees(interventions.stream().filter(i -> i.getStatut() == InterventionStatus.CLOTUREE).count());
        dto.setTotalMesuresHistorique(serreService.getMesureHistory(null).size());
        return dto;
    }
}
