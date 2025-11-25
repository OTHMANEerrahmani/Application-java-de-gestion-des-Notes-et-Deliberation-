package com.demo.entities;

import jakarta.persistence.*;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "utilisateurs")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String role;

    @OneToMany(mappedBy = "valideeBy", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Note> notesValidees;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<AuditLog> auditLogs;

    // Constructeurs
    public Utilisateur() {}

    public Utilisateur(String nom, String email, String role) {
        this.nom = nom;
        this.email = email;
        this.role = role;
    }

    // Getters et Setters
    public Long getId() {return id;}

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<Note> getNotesValidees() {
        return notesValidees;
    }

    public void setNotesValidees(List<Note> notesValidees) {
        this.notesValidees = notesValidees;
    }

    public List<AuditLog> getAuditLogs() {
        return auditLogs;
    }

    public void setAuditLogs(List<AuditLog> auditLogs) {
        this.auditLogs = auditLogs;
    }

    // Méthodes métier
    public void validerNote(Note note) {
        if (note == null) {
            throw new IllegalArgumentException("La note ne peut pas être null");
        }
        if (!role.equalsIgnoreCase("ENSEIGNANT") && !role.equalsIgnoreCase("ADMIN")) {
            throw new IllegalStateException("Seuls les enseignants et administrateurs peuvent valider les notes");
        }
        note.valider(this);
    }

    public boolean peutImporterFichier() {
        return role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("ENSEIGNANT");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Utilisateur that = (Utilisateur) o;
        return Objects.equals(id, that.id) && Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    @Override
    public String toString() {
        return "Utilisateur{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}

