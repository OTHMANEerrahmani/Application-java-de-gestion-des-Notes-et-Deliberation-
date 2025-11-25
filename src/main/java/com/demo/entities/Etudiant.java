package com.demo.entities;

import jakarta.persistence.*;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "etudiants")
public class Etudiant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String matricule;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String filiere;

    @Column(nullable = false)
    private String niveau;

    @Column(nullable = false)
    private String groupe;

    @OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Note> notes;

    // Constructeurs
    public Etudiant() {}

    public Etudiant(String matricule, String nom, String prenom, String filiere, String niveau, String groupe) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.filiere = filiere;
        this.niveau = niveau;
        this.groupe = groupe;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public String getGroupe() {
        return groupe;
    }

    public void setGroupe(String groupe) {
        this.groupe = groupe;
    }

    public List<Note> getNotes() {
        return notes;
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
    }

    // Méthodes métier
    public String consulterFiche() {
        return "Fiche Étudiant: " + prenom + " " + nom + " (" + matricule + ") - " + filiere + " Niveau " + niveau;
    }

    public double calculerMoyenneSemestre(Semestre semestre) {
        if (notes == null || notes.isEmpty()) {
            return 0.0;
        }

        double totalPoints = 0.0;
        double totalCoefficients = 0.0;

        for (Note note : notes) {
            if (note.getMatiere() != null && note.getMatiere().getModule() != null &&
                note.getMatiere().getModule().getSemestre().getId().equals(semestre.getId()) &&
                note.isEstValidee()) {

                double valeur = note.getValeur();
                double coefficient = note.getMatiere().getCoefficient();
                totalPoints += valeur * coefficient;
                totalCoefficients += coefficient;
            }
        }

        return totalCoefficients > 0 ? totalPoints / totalCoefficients : 0.0;
    }

    public double calculerMoyenneAnnuelle(List<Semestre> semestres) {
        if (semestres == null || semestres.isEmpty()) {
            return 0.0;
        }

        double totalMoyennes = 0.0;
        int count = 0;

        for (Semestre semestre : semestres) {
            double moyenneSemestre = calculerMoyenneSemestre(semestre);
            if (moyenneSemestre > 0) {
                totalMoyennes += moyenneSemestre;
                count++;
            }
        }

        return count > 0 ? totalMoyennes / count : 0.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Etudiant etudiant = (Etudiant) o;
        return Objects.equals(id, etudiant.id) && Objects.equals(matricule, etudiant.matricule);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, matricule);
    }

    @Override
    public String toString() {
        return "Etudiant{" +
                "id=" + id +
                ", matricule='" + matricule + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", filiere='" + filiere + '\'' +
                ", niveau='" + niveau + '\'' +
                ", groupe='" + groupe + '\'' +
                '}';
    }
}

