package com.serre.server.repository;

import com.serre.common.model.Mesure;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Historique des mesures en mémoire, borné en taille par serre et globalement.
 */
@Repository
public class MesureRepository {
    private final int maxSize;
    private final ConcurrentHashMap<String, Deque<Mesure>> parSerre = new ConcurrentHashMap<>();
    private final Deque<Mesure> global = new ConcurrentLinkedDeque<>();

    public MesureRepository(@Value("${serre.history.max-size:500}") int maxSize) {
        this.maxSize = maxSize;
    }

    public void save(Mesure mesure) {
        Deque<Mesure> serreDeque = parSerre.computeIfAbsent(mesure.getSerreId(), k -> new ConcurrentLinkedDeque<>());
        appendBounded(serreDeque, mesure);
        appendBounded(global, mesure);
    }

    public List<Mesure> findBySerreId(String serreId) {
        Deque<Mesure> deque = parSerre.get(serreId);
        return deque == null ? List.of() : new ArrayList<>(deque);
    }

    public List<Mesure> findAll() {
        return new ArrayList<>(global);
    }

    private void appendBounded(Deque<Mesure> deque, Mesure mesure) {
        deque.addLast(mesure);
        while (deque.size() > maxSize) {
            deque.pollFirst();
        }
    }
}
