package com.demo.entities;

import jakarta.persistence.*;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "deliberation_rules")
public class DeliberationRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private double seuilPassage;

    @Column(nullable = false)
    private double noteEliminatoire;

    @Column(nullable = false)
    private boolean compensationActive;

    @Column(nullable = false)
    private double compensationSeuil;

    // Constructeurs
    public DeliberationRule() {}

    public DeliberationRule(double seuilPassage, double noteEliminatoire, boolean compensationActive, double compensationSeuil) {
        this.seuilPassage = seuilPassage;
        this.noteEliminatoire = noteEliminatoire;
        this.compensationActive = compensationActive;
        this.compensationSeuil = compensationSeuil;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getSeuilPassage() {
        return seuilPassage;
    }

    public void setSeuilPassage(double seuilPassage) {
        this.seuilPassage = seuilPassage;
    }

    public double getNoteEliminatoire() {
        return noteEliminatoire;
    }

    public void setNoteEliminatoire(double noteEliminatoire) {
        this.noteEliminatoire = noteEliminatoire;
    }

    public boolean isCompensationActive() {
        return compensationActive;
    }

    public void setCompensationActive(boolean compensationActive) {
        this.compensationActive = compensationActive;
    }

    public double getCompensationSeuil() {
        return compensationSeuil;
    }

    public void setCompensationSeuil(double compensationSeuil) {
        this.compensationSeuil = compensationSeuil;
    }

    // Méthodes métier
    public Decision appliquer(Etudiant etudiant, Semestre semestre) {
        List<CourseModule> modules = semestre.getModules();
        Decision decision = new Decision();

        if (modules == null || modules.isEmpty()) {
            decision.setValidated(true);
            decision.setMessage("Aucun module à évaluer");
            return decision;
        }

        double moyenneSemestre = semestre.calculerMoyenneSemestre(etudiant);

        if (moyenneSemestre < seuilPassage) {
            decision.setValidated(false);
            decision.setMessage("Moyenne générale insuffisante: " + String.format("%.2f", moyenneSemestre) + " < " + seuilPassage);
            return decision;
        }

        for (CourseModule module : modules) {
            double moyenneModule = module.calculerMoyenneModule(etudiant);

            if (moyenneModule < noteEliminatoire) {
                decision.getModulesNonValides().add(module.getCode());

                if (!compensationActive) {
                    decision.setValidated(false);
                    decision.setMessage("Module " + module.getCode() + " n'a pas atteint la note éliminatoire");
                    return decision;
                }
            }
        }

        if (!decision.getModulesNonValides().isEmpty() && compensationActive) {
            if (moyenneSemestre >= compensationSeuil) {
                decision.setValidated(true);
                decision.setMessage("Validation par compensation avec moyenne générale: " + String.format("%.2f", moyenneSemestre));
            } else {
                decision.setValidated(false);
                decision.setMessage("Compensation impossible. Moyenne insuffisante pour compenser");
            }
        } else if (decision.getModulesNonValides().isEmpty()) {
            decision.setValidated(true);
            decision.setMessage("Validation complète - Moyenne: " + String.format("%.2f", moyenneSemestre));
        }

        return decision;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeliberationRule that = (DeliberationRule) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "DeliberationRule{" +
                "id=" + id +
                ", seuilPassage=" + seuilPassage +
                ", noteEliminatoire=" + noteEliminatoire +
                ", compensationActive=" + compensationActive +
                ", compensationSeuil=" + compensationSeuil +
                '}';
    }
}

