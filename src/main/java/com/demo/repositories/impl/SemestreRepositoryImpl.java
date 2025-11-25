package com.demo.repositories.impl;

import com.demo.entities.Semestre;
import com.demo.repositories.SemestreRepository;
import java.util.*;
import java.util.stream.Collectors;

public class SemestreRepositoryImpl implements SemestreRepository {
    private Map<Long, Semestre> storage = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public void save(Semestre semestre) {
        if (semestre.getId() == null) {
            semestre.setId(nextId++);
        }
        storage.put(semestre.getId(), semestre);
    }

    @Override
    public void update(Semestre semestre) {
        if (semestre.getId() == null || !storage.containsKey(semestre.getId())) {
            throw new IllegalArgumentException("Semestre non trouvé");
        }
        storage.put(semestre.getId(), semestre);
    }

    @Override
    public void delete(Long id) {
        if (!storage.containsKey(id)) {
            throw new IllegalArgumentException("Semestre non trouvé");
        }
        storage.remove(id);
    }

    @Override
    public Optional<Semestre> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Semestre> findByNom(String nom) {
        return storage.values().stream()
                .filter(s -> s.getNom().equals(nom))
                .findFirst();
    }

    @Override
    public List<Semestre> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Semestre> findByAnneeScolaire(String anneeScolaire) {
        return storage.values().stream()
                .filter(s -> s.getAnneeScolaire().equals(anneeScolaire))
                .collect(Collectors.toList());
    }
}

