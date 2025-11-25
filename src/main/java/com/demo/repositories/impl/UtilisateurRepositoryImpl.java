package com.demo.repositories.impl;

import com.demo.entities.Utilisateur;
import com.demo.repositories.UtilisateurRepository;
import java.util.*;
import java.util.stream.Collectors;

public class UtilisateurRepositoryImpl implements UtilisateurRepository {
    private Map<Long, Utilisateur> storage = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public void save(Utilisateur utilisateur) {
        if (utilisateur.getId() == null) {
            utilisateur.setId(nextId++);
        }
        storage.put(utilisateur.getId(), utilisateur);
    }

    @Override
    public void update(Utilisateur utilisateur) {
        if (utilisateur.getId() == null || !storage.containsKey(utilisateur.getId())) {
            throw new IllegalArgumentException("Utilisateur non trouvé");
        }
        storage.put(utilisateur.getId(), utilisateur);
    }

    @Override
    public void delete(Long id) {
        if (!storage.containsKey(id)) {
            throw new IllegalArgumentException("Utilisateur non trouvé");
        }
        storage.remove(id);
    }

    @Override
    public Optional<Utilisateur> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Utilisateur> findByEmail(String email) {
        return storage.values().stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst();
    }

    @Override
    public List<Utilisateur> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Utilisateur> findByRole(String role) {
        return storage.values().stream()
                .filter(u -> u.getRole().equalsIgnoreCase(role))
                .collect(Collectors.toList());
    }
}

