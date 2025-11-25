package com.demo.services;

import com.demo.entities.AuditLog;
import com.demo.entities.Utilisateur;
import com.demo.repositories.AuditRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AuditService {
    private AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public void logAction(String entite, Long entiteId, String action, Utilisateur utilisateur, String details) {
        if (entite == null || entite.trim().isEmpty()) {
            throw new IllegalArgumentException("L'entité ne peut pas être vide");
        }
        if (entiteId == null || entiteId <= 0) {
            throw new IllegalArgumentException("L'ID entité doit être positif");
        }
        if (action == null || action.trim().isEmpty()) {
            throw new IllegalArgumentException("L'action ne peut pas être vide");
        }
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }

        AuditLog auditLog = new AuditLog(entite, entiteId, action, utilisateur, details);
        auditRepository.save(auditLog);
    }

    public Optional<AuditLog> getAuditLogById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID audit invalide");
        }
        return auditRepository.findById(id);
    }

    public List<AuditLog> getAllAuditLogs() {
        return auditRepository.findAll();
    }

    public List<AuditLog> getAuditLogsByUtilisateur(Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }
        return auditRepository.findByUtilisateur(utilisateur);
    }

    public List<AuditLog> getAuditLogsByEntite(String entite) {
        if (entite == null || entite.trim().isEmpty()) {
            throw new IllegalArgumentException("L'entité ne peut pas être vide");
        }
        return auditRepository.findByEntite(entite);
    }

    public List<AuditLog> getAuditLogsByEntiteId(Long entiteId) {
        if (entiteId == null || entiteId <= 0) {
            throw new IllegalArgumentException("L'ID entité doit être positif");
        }
        return auditRepository.findByEntiteId(entiteId);
    }

    public List<AuditLog> getAuditLogsByAction(String action) {
        if (action == null || action.trim().isEmpty()) {
            throw new IllegalArgumentException("L'action ne peut pas être vide");
        }
        return auditRepository.findByAction(action);
    }

    public List<AuditLog> getAuditLogsByDateRange(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates ne peuvent pas être null");
        }
        if (dateDebut.isAfter(dateFin)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }
        return auditRepository.findByDateRange(dateDebut, dateFin);
    }

    public int getCountActionsForUser(Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }
        return getAuditLogsByUtilisateur(utilisateur).size();
    }

    public int getCountActionsForEntity(String entite) {
        if (entite == null || entite.trim().isEmpty()) {
            throw new IllegalArgumentException("L'entité ne peut pas être vide");
        }
        return getAuditLogsByEntite(entite).size();
    }

    public List<AuditLog> getRecentAuditLogs(int numberOfDays) {
        if (numberOfDays <= 0) {
            throw new IllegalArgumentException("Le nombre de jours doit être positif");
        }

        LocalDate dateDebut = LocalDate.now().minusDays(numberOfDays);
        LocalDate dateFin = LocalDate.now();

        return getAuditLogsByDateRange(dateDebut, dateFin);
    }

    public String generateAuditReport(LocalDate dateDebut, LocalDate dateFin) {
        List<AuditLog> logs = getAuditLogsByDateRange(dateDebut, dateFin);

        StringBuilder report = new StringBuilder();
        report.append("=== RAPPORT D'AUDIT ===\n");
        report.append("Période: ").append(dateDebut).append(" à ").append(dateFin).append("\n");
        report.append("Total d'actions: ").append(logs.size()).append("\n\n");

        for (AuditLog log : logs) {
            report.append("Date: ").append(log.getDateAction()).append("\n");
            report.append("Utilisateur: ").append(log.getUtilisateur().getNom()).append("\n");
            report.append("Entité: ").append(log.getEntite()).append(" (ID: ").append(log.getEntiteId()).append(")\n");
            report.append("Action: ").append(log.getAction()).append("\n");
            report.append("Détails: ").append(log.getDetails()).append("\n");
            report.append("---\n");
        }

        return report.toString();
    }
}

