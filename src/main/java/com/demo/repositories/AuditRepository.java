package com.demo.repositories;

import com.demo.entities.AuditLog;
import com.demo.entities.Utilisateur;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AuditRepository {
    void save(AuditLog auditLog);
    Optional<AuditLog> findById(Long id);
    List<AuditLog> findAll();
    List<AuditLog> findByUtilisateur(Utilisateur utilisateur);
    List<AuditLog> findByEntite(String entite);
    List<AuditLog> findByEntiteId(Long entiteId);
    List<AuditLog> findByAction(String action);
    List<AuditLog> findByDateRange(LocalDate dateDebut, LocalDate dateFin);
}

