package com.demo.entities;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "matieres")
public class Matiere {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String intitule;

    @Column(nullable = false)
    private double coefficient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private CourseModule module;

    // Constructeurs
    public Matiere() {}

    public Matiere(String code, String intitule, double coefficient, CourseModule module) {
        this.code = code;
        this.intitule = intitule;
        this.coefficient = coefficient;
        this.module = module;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public double getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(double coefficient) {
        this.coefficient = coefficient;
    }

    public CourseModule getModule() {
        return module;
    }

    public void setModule(CourseModule module) {
        this.module = module;
    }

    // Méthodes métier
    public double getMoyenneMatiere(Etudiant etudiant) {
        if (etudiant == null || etudiant.getNotes() == null) {
            return 0.0;
        }

        double totalValeur = 0.0;
        int count = 0;

        for (Note note : etudiant.getNotes()) {
            if (note.getMatiere() != null && note.getMatiere().getId().equals(this.id) &&
                note.isEstValidee()) {
                totalValeur += note.getValeur();
                count++;
            }
        }

        return count > 0 ? totalValeur / count : 0.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Matiere matiere = (Matiere) o;
        return Objects.equals(id, matiere.id) && Objects.equals(code, matiere.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, code);
    }

    @Override
    public String toString() {
        return "Matiere{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", intitule='" + intitule + '\'' +
                ", coefficient=" + coefficient +
                '}';
    }
}

