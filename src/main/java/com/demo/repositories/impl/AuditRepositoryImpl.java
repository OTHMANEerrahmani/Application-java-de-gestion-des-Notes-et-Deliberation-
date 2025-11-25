package com.demo.repositories.impl;

import com.demo.entities.AuditLog;
import com.demo.entities.Utilisateur;
import com.demo.repositories.AuditRepository;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class AuditRepositoryImpl implements AuditRepository {
    private Map<Long, AuditLog> storage = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public void save(AuditLog auditLog) {
        if (auditLog.getId() == null) {
            auditLog.setId(nextId++);
        }
        storage.put(auditLog.getId(), auditLog);
    }

    @Override
    public Optional<AuditLog> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<AuditLog> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<AuditLog> findByUtilisateur(Utilisateur utilisateur) {
        return storage.values().stream()
                .filter(a -> a.getUtilisateur().getId().equals(utilisateur.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<AuditLog> findByEntite(String entite) {
        return storage.values().stream()
                .filter(a -> a.getEntite().equals(entite))
                .collect(Collectors.toList());
    }

    @Override
    public List<AuditLog> findByEntiteId(Long entiteId) {
        return storage.values().stream()
                .filter(a -> a.getEntiteId().equals(entiteId))
                .collect(Collectors.toList());
    }

    @Override
    public List<AuditLog> findByAction(String action) {
        return storage.values().stream()
                .filter(a -> a.getAction().equals(action))
                .collect(Collectors.toList());
    }

    @Override
    public List<AuditLog> findByDateRange(LocalDate dateDebut, LocalDate dateFin) {
        return storage.values().stream()
                .filter(a -> !a.getDateAction().isBefore(dateDebut) &&
                            !a.getDateAction().isAfter(dateFin))
                .collect(Collectors.toList());
    }
}

