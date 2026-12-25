package com.serre.server.service;

import com.serre.common.model.Alert;
import com.serre.common.model.AlertStatus;
import com.serre.common.model.AlertType;
import com.serre.common.model.SensorType;
import com.serre.server.repository.AlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestion des alertes sans doublons : une seule alerte ACTIVE par (serreId, capteur, type).
 */
@Service
public class AlertService {
    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private record AlertKey(String serreId, SensorType capteur, AlertType type) {}

    private final AlertRepository alertRepository;
    private final NotificationService notificationService;
    private final ConcurrentHashMap<AlertKey, Alert> activeAlertsByKey = new ConcurrentHashMap<>();

    public AlertService(AlertRepository alertRepository, NotificationService notificationService) {
        this.alertRepository = alertRepository;
        this.notificationService = notificationService;
    }

    public Alert triggerAlert(String serreId, SensorType capteur, AlertType type,
                              Double valeur, Double seuil, String message) {
        AlertKey key = new AlertKey(serreId, capteur, type);
        Alert existing = activeAlertsByKey.get(key);
        if (existing != null && existing.getStatut() == AlertStatus.ACTIVE) {
            existing.setValeur(valeur);
            existing.setMessage(message);
            return existing;
        }

        Alert created = alertRepository.save(new Alert(
                UUID.randomUUID().toString(), serreId, capteur, type, valeur, seuil, message));
        activeAlertsByKey.put(key, created);
        log.warn("[ALERTE] {} | {} | {} : {}", serreId, type, capteur, message);
        notificationService.notify("ALERTE_" + type, serreId, message);
        return created;
    }

    public Optional<Alert> resolveAlert(String serreId, SensorType capteur, AlertType type) {
        AlertKey key = new AlertKey(serreId, capteur, type);
        Alert alert = activeAlertsByKey.remove(key);
        if (alert != null && alert.getStatut() == AlertStatus.ACTIVE) {
            alert.setStatut(AlertStatus.RESOLUE);
            alert.setDateResolution(LocalDateTime.now());
            log.info("[ALERTE RESOLUE] {} | {} | {}", serreId, type, capteur);
            notificationService.notify("ALERTE_RESOLUE", serreId, alert.getMessage());
            return Optional.of(alert);
        }
        return Optional.empty();
    }

    public Optional<Alert> resolveById(String alertId) {
        Optional<Alert> found = alertRepository.findById(alertId);
        found.ifPresent(alert -> {
            if (alert.getStatut() == AlertStatus.ACTIVE) {
                alert.setStatut(AlertStatus.RESOLUE);
                alert.setDateResolution(LocalDateTime.now());
                activeAlertsByKey.remove(new AlertKey(alert.getSerreId(), alert.getCapteur(), alert.getType()));
            }
        });
        return found;
    }

    public boolean hasActiveAlert(String serreId, AlertType type) {
        return activeAlertsByKey.values().stream()
                .anyMatch(a -> a.getSerreId().equals(serreId)
                        && a.getType() == type
                        && a.getStatut() == AlertStatus.ACTIVE);
    }

    public boolean hasAnyActiveAlert(String serreId) {
        return activeAlertsByKey.values().stream()
                .anyMatch(a -> a.getSerreId().equals(serreId) && a.getStatut() == AlertStatus.ACTIVE);
    }

    public List<Alert> getActiveAlerts() {
        return alertRepository.findActive();
    }

    public List<Alert> getAllAlerts() {
        return alertRepository.findAll();
    }

    public List<Alert> getAlertsBySerre(String serreId) {
        return alertRepository.findBySerreId(serreId);
    }
}
