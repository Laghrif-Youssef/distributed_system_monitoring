package com.serre.server.service;

import com.serre.common.model.AlertType;
import com.serre.common.model.Serre;
import com.serre.common.model.SerreStatus;
import com.serre.server.repository.SerreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Détecte périodiquement les agents qui n'ont plus envoyé de données depuis le délai configuré.
 */
@Service
public class InactivityMonitorService {
    private static final Logger log = LoggerFactory.getLogger(InactivityMonitorService.class);

    private final SerreRepository serreRepository;
    private final AlertService alertService;
    private final long inactivityTimeoutMs;

    public InactivityMonitorService(SerreRepository serreRepository,
                                    AlertService alertService,
                                    @Value("${serre.inactivity.timeout-ms:15000}") long inactivityTimeoutMs) {
        this.serreRepository = serreRepository;
        this.alertService = alertService;
        this.inactivityTimeoutMs = inactivityTimeoutMs;
    }

    @Scheduled(fixedDelayString = "${serre.inactivity.check-interval-ms:5000}")
    public void checkInactivity() {
        LocalDateTime now = LocalDateTime.now();
        for (Serre serre : serreRepository.findAll()) {
            if (serre.getDernierMessage() == null) continue;
            long elapsedMs = Duration.between(serre.getDernierMessage(), now).toMillis();
            if (elapsedMs > inactivityTimeoutMs && serre.getStatut() != SerreStatus.INACTIVE) {
                serre.setStatut(SerreStatus.INACTIVE);
                serreRepository.save(serre);
                log.warn("[INACTIVITE] Agent {} inactif depuis {} ms", serre.getId(), elapsedMs);
                alertService.triggerAlert(
                        serre.getId(), null, AlertType.AGENT_INACTIF,
                        null, null, "Agent inactif depuis " + (elapsedMs / 1000) + "s");
            }
        }
    }
}
