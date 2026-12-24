package com.serre.server.service;

import com.serre.common.dto.TcpEvent;
import com.serre.common.dto.TcpResponse;
import com.serre.common.model.AlertType;
import com.serre.common.model.Mesure;
import com.serre.common.model.SensorType;
import com.serre.common.model.Serre;
import com.serre.common.model.SerreStatus;
import com.serre.common.model.ThresholdConfig;
import com.serre.server.repository.MesureRepository;
import com.serre.server.repository.SerreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SerreService {
    private static final Logger log = LoggerFactory.getLogger(SerreService.class);

    private final SerreRepository serreRepository;
    private final MesureRepository mesureRepository;
    private final AlertService alertService;
    private final ThresholdService thresholdService;

    public SerreService(SerreRepository serreRepository,
                        MesureRepository mesureRepository,
                        AlertService alertService,
                        ThresholdService thresholdService) {
        this.serreRepository = serreRepository;
        this.mesureRepository = mesureRepository;
        this.alertService = alertService;
        this.thresholdService = thresholdService;
    }

    public void handleMesure(Mesure mesure) {
        if (mesure == null || mesure.getSerreId() == null) return;
        Serre serre = serreRepository.findById(mesure.getSerreId())
                .orElseGet(() -> new Serre(mesure.getSerreId(), mesure.getSerreId(), "Inconnu", 0.0));
        serre.setDerniereMesure(mesure);
        serre.setDernierMessage(LocalDateTime.now());
        mesureRepository.save(mesure);

        alertService.resolveAlert(serre.getId(), null, AlertType.AGENT_INACTIF);

        ThresholdConfig t = thresholdService.getThresholds();
        evaluateSensor(serre.getId(), SensorType.TEMPERATURE, mesure.getTemperature(), t.getTempMin(), t.getTempMax());
        evaluateSensor(serre.getId(), SensorType.HUMIDITE_AIR, mesure.getHumiditeAir(), t.getHumiditeAirMin(), t.getHumiditeAirMax());
        evaluateSensor(serre.getId(), SensorType.HUMIDITE_SOL, mesure.getHumiditeSol(), t.getHumiditeSolMin(), t.getHumiditeSolMax());

        refreshSerreStatus(serre);
        serreRepository.save(serre);
        log.info("[UDP] Mesure reçue pour {} : T={}°C, Air={}%, Sol={}%",
                mesure.getSerreId(), mesure.getTemperature(), mesure.getHumiditeAir(), mesure.getHumiditeSol());
    }

    public TcpResponse handleTcpEvent(TcpEvent event) {
        if (event == null || event.getSerreId() == null || event.getType() == null) {
            return new TcpResponse("ERROR", "Événement invalide", thresholdService.getThresholds());
        }
        LocalDateTime now = LocalDateTime.now();
        switch (event.getType()) {
            case IDENTIFICATION -> {
                Serre serre = serreRepository.findById(event.getSerreId())
                        .orElseGet(() -> new Serre(
                                event.getSerreId(),
                                event.getNom() != null ? event.getNom() : event.getSerreId(),
                                event.getSite() != null ? event.getSite() : "Inconnu",
                                event.getSurface() != null ? event.getSurface() : 0.0));
                if (event.getNom() != null) serre.setNom(event.getNom());
                if (event.getSite() != null) serre.setSite(event.getSite());
                if (event.getSurface() != null) serre.setSurface(event.getSurface());
                serre.setDernierMessage(now);
                alertService.resolveAlert(serre.getId(), null, AlertType.AGENT_INACTIF);
                refreshSerreStatus(serre);
                serreRepository.save(serre);
                log.info("[TCP] Agent identifié : {} ({})", serre.getId(), serre.getSite());
            }
            case HEARTBEAT -> serreRepository.findById(event.getSerreId()).ifPresent(s -> {
                s.setDernierMessage(now);
                alertService.resolveAlert(s.getId(), null, AlertType.AGENT_INACTIF);
                refreshSerreStatus(s);
                serreRepository.save(s);
            });
            case CAPTEUR_DEFAILLANT -> serreRepository.findById(event.getSerreId()).ifPresent(s -> {
                s.setDernierMessage(now);
                alertService.triggerAlert(s.getId(), event.getCapteur(), AlertType.CAPTEUR_DEFAILLANT,
                        null, null, event.getMessage());
                refreshSerreStatus(s);
                serreRepository.save(s);
            });
            case DEPASSEMENT_SEUIL -> serreRepository.findById(event.getSerreId()).ifPresent(s -> {
                s.setDernierMessage(now);
                alertService.triggerAlert(s.getId(), event.getCapteur(), AlertType.SEUIL_DEPASSE,
                        event.getValeur(), event.getSeuil(), event.getMessage());
                refreshSerreStatus(s);
                serreRepository.save(s);
            });
            case RETOUR_NORMAL -> serreRepository.findById(event.getSerreId()).ifPresent(s -> {
                s.setDernierMessage(now);
                alertService.resolveAlert(s.getId(), event.getCapteur(), AlertType.SEUIL_DEPASSE);
                alertService.resolveAlert(s.getId(), event.getCapteur(), AlertType.CAPTEUR_DEFAILLANT);
                refreshSerreStatus(s);
                serreRepository.save(s);
            });
            case EVENEMENT_CONFIGURE -> serreRepository.findById(event.getSerreId()).ifPresent(s -> {
                s.setDernierMessage(now);
                alertService.triggerAlert(s.getId(), event.getCapteur(), AlertType.EVENEMENT_CONFIGURE,
                        event.getValeur(), event.getSeuil(), event.getMessage());
                serreRepository.save(s);
            });
        }
        return new TcpResponse("OK", "Événement traité", thresholdService.getThresholds());
    }

    private void evaluateSensor(String serreId, SensorType sensor, double value, double min, double max) {
        if (Double.isNaN(value)) return;
        if (value < min || value > max) {
            double seuil = value > max ? max : min;
            alertService.triggerAlert(serreId, sensor, AlertType.SEUIL_DEPASSE,
                    value, seuil, sensor + " hors plage (" + value + ")");
        } else {
            alertService.resolveAlert(serreId, sensor, AlertType.SEUIL_DEPASSE);
        }
    }

    private void refreshSerreStatus(Serre serre) {
        if (alertService.hasActiveAlert(serre.getId(), AlertType.CAPTEUR_DEFAILLANT)) {
            serre.setStatut(SerreStatus.PANNE_CAPTEUR);
        } else if (alertService.hasActiveAlert(serre.getId(), AlertType.SEUIL_DEPASSE)) {
            serre.setStatut(SerreStatus.ALERTE);
        } else {
            serre.setStatut(SerreStatus.NORMALE);
        }
    }

    public List<Serre> getAllSerres() {
        return serreRepository.findAll();
    }

    public Optional<Serre> getSerre(String id) {
        return serreRepository.findById(id);
    }

    public List<Mesure> getMesureHistory(String serreId) {
        return serreId == null ? mesureRepository.findAll() : mesureRepository.findBySerreId(serreId);
    }
}
