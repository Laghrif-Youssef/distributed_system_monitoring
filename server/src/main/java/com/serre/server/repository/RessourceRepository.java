package com.serre.server.repository;

import com.serre.common.model.Ressource;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class RessourceRepository {
    private final ConcurrentHashMap<String, Ressource> ressources = new ConcurrentHashMap<>();

    public RessourceRepository() {
        save(new Ressource("RES_01", "Kit Capteurs Remplacement", "Matériel"));
        save(new Ressource("RES_02", "Pompe Irrigation Mobile", "Hydraulique"));
        save(new Ressource("RES_03", "Valise Diagnostic", "Diagnostic"));
    }

    public Ressource save(Ressource ressource) {
        ressources.put(ressource.getId(), ressource);
        return ressource;
    }

    public Optional<Ressource> findById(String id) {
        return Optional.ofNullable(ressources.get(id));
    }

    public List<Ressource> findAll() {
        return new ArrayList<>(ressources.values());
    }
}
