package com.serre.server.repository;

import com.serre.common.model.Equipe;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class EquipeRepository {
    private final ConcurrentHashMap<String, Equipe> equipes = new ConcurrentHashMap<>();

    public EquipeRepository() {
        save(new Equipe("EQ_01", "Équipe Thermique", "Climatisation & Ventilation"));
        save(new Equipe("EQ_02", "Équipe Irrigation", "Hydraulique & Sol"));
        save(new Equipe("EQ_03", "Équipe Capteurs", "Maintenance Électronique"));
    }

    public Equipe save(Equipe equipe) {
        equipes.put(equipe.getId(), equipe);
        return equipe;
    }

    public Optional<Equipe> findById(String id) {
        return Optional.ofNullable(equipes.get(id));
    }

    public List<Equipe> findAll() {
        return new ArrayList<>(equipes.values());
    }
}
