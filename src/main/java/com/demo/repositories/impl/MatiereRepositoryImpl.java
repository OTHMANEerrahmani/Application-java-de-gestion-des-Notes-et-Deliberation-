package com.demo.repositories.impl;

import com.demo.entities.Matiere;
import com.demo.entities.CourseModule;
import com.demo.repositories.MatiereRepository;
import java.util.*;
import java.util.stream.Collectors;

public class MatiereRepositoryImpl implements MatiereRepository {
    private Map<Long, Matiere> storage = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public void save(Matiere matiere) {
        if (matiere.getId() == null) {
            matiere.setId(nextId++);
        }
        storage.put(matiere.getId(), matiere);
    }

    @Override
    public void update(Matiere matiere) {
        if (matiere.getId() == null || !storage.containsKey(matiere.getId())) {
            throw new IllegalArgumentException("Matière non trouvée");
        }
        storage.put(matiere.getId(), matiere);
    }

    @Override
    public void delete(Long id) {
        if (!storage.containsKey(id)) {
            throw new IllegalArgumentException("Matière non trouvée");
        }
        storage.remove(id);
    }

    @Override
    public Optional<Matiere> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Matiere> findByCode(String code) {
        return storage.values().stream()
                .filter(m -> m.getCode().equals(code))
                .findFirst();
    }

    @Override
    public List<Matiere> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Matiere> findByModule(CourseModule module) {
        return storage.values().stream()
                .filter(m -> m.getModule().getId().equals(module.getId()))
                .collect(Collectors.toList());
    }
}

