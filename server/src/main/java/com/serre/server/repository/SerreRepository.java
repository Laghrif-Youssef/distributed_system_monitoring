package com.serre.server.repository;

import com.serre.common.model.Serre;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class SerreRepository {
    private final ConcurrentHashMap<String, Serre> serres = new ConcurrentHashMap<>();

    public Serre save(Serre serre) {
        serres.put(serre.getId(), serre);
        return serre;
    }

    public Optional<Serre> findById(String id) {
        return Optional.ofNullable(serres.get(id));
    }

    public List<Serre> findAll() {
        return new ArrayList<>(serres.values());
    }
}
