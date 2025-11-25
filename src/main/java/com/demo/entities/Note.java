package com.demo.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "notes")
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matiere_id", nullable = false)
    private Matiere matiere;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluation_type_id", nullable = false)
    private EvaluationType evaluationType;

    @Column(nullable = false)
    private double valeur;

    @Column(nullable = false)
    private LocalDate dateSaisie;

    @Column(nullable = false)
    private boolean estValidee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_valideur_id")
    private Utilisateur valideeBy;

    @Column(columnDefinition = "TEXT")
    private String commentaire;

    // Constructeurs
    public Note() {}

    public Note(Etudiant etudiant, Matiere matiere, EvaluationType evaluationType, double valeur) {
        this.etudiant = etudiant;
        this.matiere = matiere;
        this.evaluationType = evaluationType;
        this.valeur = valeur;
        this.dateSaisie = LocalDate.now();
        this.estValidee = false;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Matiere getMatiere() {
        return matiere;
    }

    public void setMatiere(Matiere matiere) {
        this.matiere = matiere;
    }

    public EvaluationType getEvaluationType() {
        return evaluationType;
    }

    public void setEvaluationType(EvaluationType evaluationType) {
        this.evaluationType = evaluationType;
    }

    public double getValeur() {
        return valeur;
    }

    public void setValeur(double valeur) {
        this.valeur = valeur;
    }

    public LocalDate getDateSaisie() {
        return dateSaisie;
    }

    public void setDateSaisie(LocalDate dateSaisie) {
        this.dateSaisie = dateSaisie;
    }

    public boolean isEstValidee() {
        return estValidee;
    }

    public void setEstValidee(boolean estValidee) {
        this.estValidee = estValidee;
    }

    public Utilisateur getValideeBy() {
        return valideeBy;
    }

    public void setValideeBy(Utilisateur valideeBy) {
        this.valideeBy = valideeBy;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    // Méthodes métier
    public void saisir(double valeur) {
        if (valeur < 0 || valeur > 20) {
            throw new IllegalArgumentException("La note doit être entre 0 et 20");
        }
        this.valeur = valeur;
        this.dateSaisie = LocalDate.now();
        this.estValidee = false;
    }

    public void modifier(double nouvelleValeur) {
        if (estValidee) {
            throw new IllegalStateException("Impossible de modifier une note validée");
        }
        if (nouvelleValeur < 0 || nouvelleValeur > 20) {
            throw new IllegalArgumentException("La note doit être entre 0 et 20");
        }
        this.valeur = nouvelleValeur;
        this.dateSaisie = LocalDate.now();
    }

    public void valider(Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }
        this.estValidee = true;
        this.valideeBy = utilisateur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Note note = (Note) o;
        return Objects.equals(id, note.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", etudiant=" + (etudiant != null ? etudiant.getMatricule() : "null") +
                ", matiere=" + (matiere != null ? matiere.getCode() : "null") +
                ", evaluationType=" + (evaluationType != null ? evaluationType.getNom() : "null") +
                ", valeur=" + valeur +
                ", dateSaisie=" + dateSaisie +
                ", estValidee=" + estValidee +
                '}';
    }
}

