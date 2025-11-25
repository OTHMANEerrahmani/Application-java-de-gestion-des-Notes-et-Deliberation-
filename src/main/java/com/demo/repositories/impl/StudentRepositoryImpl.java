package com.demo.repositories.impl;

import com.demo.entities.Etudiant;
import com.demo.repositories.StudentRepository;
import java.util.*;
import java.util.stream.Collectors;

public class StudentRepositoryImpl implements StudentRepository {
    private Map<Long, Etudiant> storage = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public void save(Etudiant etudiant) {
        if (etudiant.getId() == null) {
            etudiant.setId(nextId++);
        }
        storage.put(etudiant.getId(), etudiant);
    }

    @Override
    public void update(Etudiant etudiant) {
        if (etudiant.getId() == null || !storage.containsKey(etudiant.getId())) {
            throw new IllegalArgumentException("Étudiant non trouvé");
        }
        storage.put(etudiant.getId(), etudiant);
    }

    @Override
    public void delete(Long id) {
        if (!storage.containsKey(id)) {
            throw new IllegalArgumentException("Étudiant non trouvé");
        }
        storage.remove(id);
    }

    @Override
    public Optional<Etudiant> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Etudiant> findByMatricule(String matricule) {
        return storage.values().stream()
                .filter(e -> e.getMatricule().equals(matricule))
                .findFirst();
    }

    @Override
    public List<Etudiant> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Etudiant> findByGroupe(String groupe) {
        return storage.values().stream()
                .filter(e -> e.getGroupe().equals(groupe))
                .collect(Collectors.toList());
    }

    @Override
    public List<Etudiant> findByFiliere(String filiere) {
        return storage.values().stream()
                .filter(e -> e.getFiliere().equals(filiere))
                .collect(Collectors.toList());
    }
}

