package com.demo.entities;

import jakarta.persistence.*;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "semestres")
public class Semestre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String anneeScolaire;

    @OneToMany(mappedBy = "semestre", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CourseModule> modules;

    // Constructeurs
    public Semestre() {}

    public Semestre(String nom, String anneeScolaire) {
        this.nom = nom;
        this.anneeScolaire = anneeScolaire;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAnneeScolaire() {
        return anneeScolaire;
    }

    public void setAnneeScolaire(String anneeScolaire) {
        this.anneeScolaire = anneeScolaire;
    }

    public List<CourseModule> getModules() {
        return modules;
    }

    public void setModules(List<CourseModule> modules) {
        this.modules = modules;
    }

    // Méthodes métier
    public double calculerMoyenneSemestre(Etudiant etudiant) {
        if (modules == null || modules.isEmpty()) {
            return 0.0;
        }

        double totalPoints = 0.0;
        double totalCoefficients = 0.0;

        for (CourseModule module : modules) {
            double moyenneModule = module.calculerMoyenneModule(etudiant);
            if (moyenneModule > 0) {
                double coeff = module.getCoefficient();
                totalPoints += moyenneModule * coeff;
                totalCoefficients += coeff;
            }
        }

        return totalCoefficients > 0 ? totalPoints / totalCoefficients : 0.0;
    }

    public List<Etudiant> classerEtudiants(List<Etudiant> etudiants) {
        if (etudiants == null || etudiants.isEmpty()) {
            return etudiants;
        }

        etudiants.sort((e1, e2) -> {
            double moy1 = calculerMoyenneSemestre(e1);
            double moy2 = calculerMoyenneSemestre(e2);
            return Double.compare(moy2, moy1);
        });

        return etudiants;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Semestre semestre = (Semestre) o;
        return Objects.equals(id, semestre.id) && Objects.equals(nom, semestre.nom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nom);
    }

    @Override
    public String toString() {
        return "Semestre{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", anneeScolaire='" + anneeScolaire + '\'' +
                '}';
    }
}

