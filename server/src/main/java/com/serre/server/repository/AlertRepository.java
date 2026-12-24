package com.serre.server.repository;

import com.serre.common.model.Alert;
import com.serre.common.model.AlertStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Historique des alertes en mémoire, borné en taille.
 */
@Repository
public class AlertRepository {
    private final int maxSize;
    private final Deque<Alert> alerts = new ConcurrentLinkedDeque<>();

    public AlertRepository(@Value("${serre.history.max-size:500}") int maxSize) {
        this.maxSize = maxSize;
    }

    public Alert save(Alert alert) {
        alerts.addFirst(alert);
        while (alerts.size() > maxSize) {
            alerts.pollLast();
        }
        return alert;
    }

    public Optional<Alert> findById(String id) {
        return alerts.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    public List<Alert> findAll() {
        return new ArrayList<>(alerts);
    }

    public List<Alert> findActive() {
        return alerts.stream().filter(a -> a.getStatut() == AlertStatus.ACTIVE).toList();
    }

    public List<Alert> findBySerreId(String serreId) {
        return alerts.stream().filter(a -> a.getSerreId().equals(serreId)).toList();
    }
}
