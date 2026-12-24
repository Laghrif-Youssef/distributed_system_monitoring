package com.serre.server.service;

import com.serre.common.dto.TcpEvent;
import com.serre.common.dto.TcpResponse;
import com.serre.common.model.Mesure;
import com.serre.common.model.Serre;
import com.serre.common.model.SerreStatus;
import com.serre.common.model.ThresholdConfig;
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
    private final ThresholdConfig thresholdConfig;

    public SerreService(SerreRepository serreRepository, ThresholdConfig thresholdConfig) {
        this.serreRepository = serreRepository;
        this.thresholdConfig = thresholdConfig;
    }

    public void handleMesure(Mesure mesure) {
        if (mesure == null || mesure.getSerreId() == null) return;
        Serre serre = serreRepository.findById(mesure.getSerreId())
                .orElseGet(() -> new Serre(mesure.getSerreId(), mesure.getSerreId(), "Inconnu", 0.0));
        serre.setDerniereMesure(mesure);
        serre.setDernierMessage(LocalDateTime.now());
        if (serre.getStatut() == SerreStatus.INACTIVE) {
            serre.setStatut(SerreStatus.NORMALE);
        }
        serreRepository.save(serre);
        log.debug("[UDP] Mesure reçue pour {} : T={}, Air={}, Sol={}",
                mesure.getSerreId(), mesure.getTemperature(), mesure.getHumiditeAir(), mesure.getHumiditeSol());
    }

    public TcpResponse handleTcpEvent(TcpEvent event) {
        if (event == null || event.getSerreId() == null || event.getType() == null) {
            return new TcpResponse("ERROR", "Événement invalide", thresholdConfig);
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
                serre.setStatut(SerreStatus.NORMALE);
                serre.setDernierMessage(now);
                serreRepository.save(serre);
                log.info("[TCP] Agent identifié : {} ({})", serre.getId(), serre.getSite());
            }
            case HEARTBEAT -> serreRepository.findById(event.getSerreId()).ifPresent(s -> {
                s.setDernierMessage(now);
                if (s.getStatut() == SerreStatus.INACTIVE) s.setStatut(SerreStatus.NORMALE);
                serreRepository.save(s);
            });
            case CAPTEUR_DEFAILLANT -> serreRepository.findById(event.getSerreId()).ifPresent(s -> {
                s.setStatut(SerreStatus.PANNE_CAPTEUR);
                s.setDernierMessage(now);
                serreRepository.save(s);
                log.warn("[TCP] Capteur défaillant sur {} : {}", s.getId(), event.getCapteur());
            });
            case DEPASSEMENT_SEUIL -> serreRepository.findById(event.getSerreId()).ifPresent(s -> {
                s.setStatut(SerreStatus.ALERTE);
                s.setDernierMessage(now);
                serreRepository.save(s);
                log.warn("[TCP] Dépassement seuil sur {} : {}", s.getId(), event.getMessage());
            });
            case RETOUR_NORMAL -> serreRepository.findById(event.getSerreId()).ifPresent(s -> {
                s.setStatut(SerreStatus.NORMALE);
                s.setDernierMessage(now);
                serreRepository.save(s);
                log.info("[TCP] Retour normal sur {} : {}", s.getId(), event.getMessage());
            });
            case EVENEMENT_CONFIGURE -> log.info("[TCP] Événement configuré sur {} : {}", event.getSerreId(), event.getMessage());
        }
        return new TcpResponse("OK", "Événement traité", thresholdConfig);
    }

    public List<Serre> getAllSerres() {
        return serreRepository.findAll();
    }

    public Optional<Serre> getSerre(String id) {
        return serreRepository.findById(id);
    }
}
