package com.demo.entities;

import jakarta.persistence.*;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "modules")
public class CourseModule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String intitule;

    @Column(nullable = false)
    private double coefficient;

    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Matiere> matieres;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semestre_id", nullable = false)
    private Semestre semestre;

    // Constructeurs
    public CourseModule() {}

    public CourseModule(String code, String intitule, double coefficient, Semestre semestre) {
        this.code = code;
        this.intitule = intitule;
        this.coefficient = coefficient;
        this.semestre = semestre;
    }

    // ...existing code...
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

    public List<Matiere> getMatieres() {
        return matieres;
    }

    public void setMatieres(List<Matiere> matieres) {
        this.matieres = matieres;
    }

    public Semestre getSemestre() {
        return semestre;
    }

    public void setSemestre(Semestre semestre) {
        this.semestre = semestre;
    }

    // Méthodes métier
    public double calculerMoyenneModule(Etudiant etudiant) {
        if (matieres == null || matieres.isEmpty()) {
            return 0.0;
        }

        double totalPoints = 0.0;
        double totalCoefficients = 0.0;

        for (Matiere matiere : matieres) {
            double moyenneMatiere = matiere.getMoyenneMatiere(etudiant);
            if (moyenneMatiere > 0) {
                double coeff = matiere.getCoefficient();
                totalPoints += moyenneMatiere * coeff;
                totalCoefficients += coeff;
            }
        }

        return totalCoefficients > 0 ? totalPoints / totalCoefficients : 0.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CourseModule module = (CourseModule) o;
        return Objects.equals(id, module.id) && Objects.equals(code, module.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, code);
    }

    @Override
    public String toString() {
        return "CourseModule{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", intitule='" + intitule + '\'' +
                ", coefficient=" + coefficient +
                '}';
    }
}

