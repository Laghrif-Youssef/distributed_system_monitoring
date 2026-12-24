package com.serre.server.repository;

import com.serre.common.model.Intervention;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Stockage en mémoire borné des interventions.
 */
@Repository
public class InterventionRepository {
    private final int maxSize;
    private final ConcurrentHashMap<String, Intervention> interventions = new ConcurrentHashMap<>();
    private final Deque<String> insertionOrder = new ConcurrentLinkedDeque<>();

    public InterventionRepository(@Value("${serre.history.max-size:500}") int maxSize) {
        this.maxSize = maxSize;
    }

    public Intervention save(Intervention intervention) {
        boolean isNew = !interventions.containsKey(intervention.getId());
        interventions.put(intervention.getId(), intervention);
        if (isNew) {
            insertionOrder.addFirst(intervention.getId());
            while (insertionOrder.size() > maxSize) {
                String oldestId = insertionOrder.pollLast();
                if (oldestId != null) {
                    interventions.remove(oldestId);
                }
            }
        }
        return intervention;
    }

    public Optional<Intervention> findById(String id) {
        return Optional.ofNullable(interventions.get(id));
    }

    public List<Intervention> findAll() {
        return new ArrayList<>(interventions.values());
    }

    public List<Intervention> findBySerreId(String serreId) {
        return interventions.values().stream()
                .filter(i -> serreId.equals(i.getSerreId()))
                .toList();
    }
}
