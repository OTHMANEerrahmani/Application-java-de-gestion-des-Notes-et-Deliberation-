package com.demo.services;

import com.demo.entities.*;
import com.demo.repositories.DeliberationRuleRepository;
import com.demo.repositories.AuditRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DeliberationService {
    private DeliberationRuleRepository deliberationRuleRepository;
    private AuditRepository auditRepository;

    public DeliberationService(DeliberationRuleRepository deliberationRuleRepository, AuditRepository auditRepository) {
        this.deliberationRuleRepository = deliberationRuleRepository;
        this.auditRepository = auditRepository;
    }

    public void createDeliberationRule(double seuilPassage, double noteEliminatoire,
                                     boolean compensationActive, double compensationSeuil) {
        if (seuilPassage <= 0 || seuilPassage > 20) {
            throw new IllegalArgumentException("Le seuil de passage doit être entre 0 et 20");
        }
        if (noteEliminatoire <= 0 || noteEliminatoire > 20) {
            throw new IllegalArgumentException("La note éliminatoire doit être entre 0 et 20");
        }
        if (compensationSeuil <= 0 || compensationSeuil > 20) {
            throw new IllegalArgumentException("Le seuil de compensation doit être entre 0 et 20");
        }

        DeliberationRule rule = new DeliberationRule(seuilPassage, noteEliminatoire, compensationActive, compensationSeuil);
        deliberationRuleRepository.save(rule);
    }

    public void updateDeliberationRule(DeliberationRule rule) {
        if (rule == null || rule.getId() == null) {
            throw new IllegalArgumentException("La règle et son ID ne peuvent pas être null");
        }
        deliberationRuleRepository.update(rule);
    }

    public Optional<DeliberationRule> getDeliberationRuleById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID règle invalide");
        }
        return deliberationRuleRepository.findById(id);
    }

    public Optional<DeliberationRule> getDefaultDeliberationRule() {
        return deliberationRuleRepository.findDefaultRule();
    }

    public List<DeliberationRule> getAllDeliberationRules() {
        return deliberationRuleRepository.findAll();
    }

    public Decision deliberateStudent(Etudiant etudiant, Semestre semestre, Utilisateur utilisateur) {
        if (etudiant == null || semestre == null || utilisateur == null) {
            throw new IllegalArgumentException("L'étudiant, le semestre et l'utilisateur ne peuvent pas être null");
        }

        Optional<DeliberationRule> ruleOpt = getDefaultDeliberationRule();
        if (!ruleOpt.isPresent()) {
            throw new IllegalStateException("Aucune règle de délibération par défaut trouvée");
        }

        DeliberationRule rule = ruleOpt.get();
        Decision decision = rule.appliquer(etudiant, semestre);

        // Enregistrement audit
        String details = "Délibération: " + decision.getMessage();
        AuditLog auditLog = new AuditLog("Delibération", etudiant.getId(),
            decision.isValidated() ? "VALIDATION" : "NON_VALIDATION", utilisateur, details);
        auditRepository.save(auditLog);

        return decision;
    }

    public Decision deliberateStudentWithRule(Etudiant etudiant, Semestre semestre,
                                            DeliberationRule rule, Utilisateur utilisateur) {
        if (etudiant == null || semestre == null || rule == null || utilisateur == null) {
            throw new IllegalArgumentException("Tous les paramètres sont obligatoires");
        }

        Decision decision = rule.appliquer(etudiant, semestre);

        // Enregistrement audit
        String details = "Délibération avec règle personnalisée: " + decision.getMessage();
        AuditLog auditLog = new AuditLog("Délibération", etudiant.getId(),
            decision.isValidated() ? "VALIDATION" : "NON_VALIDATION", utilisateur, details);
        auditRepository.save(auditLog);

        return decision;
    }

    public List<Decision> deliberateAllStudents(List<Etudiant> etudiants, Semestre semestre, Utilisateur utilisateur) {
        if (etudiants == null || semestre == null || utilisateur == null) {
            throw new IllegalArgumentException("Les paramètres ne peuvent pas être null");
        }

        List<Decision> decisions = new ArrayList<>();
        for (Etudiant etudiant : etudiants) {
            Decision decision = deliberateStudent(etudiant, semestre, utilisateur);
            decisions.add(decision);
        }
        return decisions;
    }

    public List<Etudiant> getApprovedStudents(List<Etudiant> etudiants, Semestre semestre, Utilisateur utilisateur) {
        List<Etudiant> approvedStudents = new ArrayList<>();

        for (Etudiant etudiant : etudiants) {
            Decision decision = deliberateStudent(etudiant, semestre, utilisateur);
            if (decision.isValidated()) {
                approvedStudents.add(etudiant);
            }
        }

        return approvedStudents;
    }

    public List<Etudiant> getRejectedStudents(List<Etudiant> etudiants, Semestre semestre, Utilisateur utilisateur) {
        List<Etudiant> rejectedStudents = new ArrayList<>();

        for (Etudiant etudiant : etudiants) {
            Decision decision = deliberateStudent(etudiant, semestre, utilisateur);
            if (!decision.isValidated()) {
                rejectedStudents.add(etudiant);
            }
        }

        return rejectedStudents;
    }

    public void updateDeliberationRuleForNextSemester(double newSeuilPassage, double newNoteEliminatoire,
                                                      boolean newCompensationActive, double newCompensationSeuil) {
        if (newSeuilPassage <= 0 || newSeuilPassage > 20) {
            throw new IllegalArgumentException("Le seuil de passage doit être entre 0 et 20");
        }

        Optional<DeliberationRule> ruleOpt = getDefaultDeliberationRule();
        if (ruleOpt.isPresent()) {
            DeliberationRule rule = ruleOpt.get();
            rule.setSeuilPassage(newSeuilPassage);
            rule.setNoteEliminatoire(newNoteEliminatoire);
            rule.setCompensationActive(newCompensationActive);
            rule.setCompensationSeuil(newCompensationSeuil);
            updateDeliberationRule(rule);
        }
    }

    public int getCountApprovedStudents(List<Etudiant> etudiants, Semestre semestre, Utilisateur utilisateur) {
        return getApprovedStudents(etudiants, semestre, utilisateur).size();
    }

    public int getCountRejectedStudents(List<Etudiant> etudiants, Semestre semestre, Utilisateur utilisateur) {
        return getRejectedStudents(etudiants, semestre, utilisateur).size();
    }
}

