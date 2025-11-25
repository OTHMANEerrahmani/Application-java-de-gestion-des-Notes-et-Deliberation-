package com.demo.repositories.impl;

import com.demo.entities.CourseModule;
import com.demo.entities.Semestre;
import com.demo.repositories.ModuleRepository;
import java.util.*;
import java.util.stream.Collectors;

public class ModuleRepositoryImpl implements ModuleRepository {
    private Map<Long, CourseModule> storage = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public void save(CourseModule module) {
        if (module.getId() == null) {
            module.setId(nextId++);
        }
        storage.put(module.getId(), module);
    }

    @Override
    public void update(CourseModule module) {
        if (module.getId() == null || !storage.containsKey(module.getId())) {
            throw new IllegalArgumentException("Module non trouvé");
        }
        storage.put(module.getId(), module);
    }

    @Override
    public void delete(Long id) {
        if (!storage.containsKey(id)) {
            throw new IllegalArgumentException("Module non trouvé");
        }
        storage.remove(id);
    }

    @Override
    public Optional<CourseModule> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<CourseModule> findByCode(String code) {
        return storage.values().stream()
                .filter(m -> m.getCode().equals(code))
                .findFirst();
    }

    @Override
    public List<CourseModule> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<CourseModule> findBySemestre(Semestre semestre) {
        return storage.values().stream()
                .filter(m -> m.getSemestre().getId().equals(semestre.getId()))
                .collect(Collectors.toList());
    }
}

