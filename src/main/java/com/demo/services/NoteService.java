package com.demo.services;

import com.demo.entities.*;
import com.demo.repositories.NoteRepository;
import com.demo.repositories.AuditRepository;
import java.util.List;
import java.util.Optional;

public class NoteService {
    private NoteRepository noteRepository;
    private AuditRepository auditRepository;

    public NoteService(NoteRepository noteRepository, AuditRepository auditRepository) {
        this.noteRepository = noteRepository;
        this.auditRepository = auditRepository;
    }

    public void createNote(Etudiant etudiant, Matiere matiere, EvaluationType evaluationType, double valeur) {
        if (etudiant == null || matiere == null || evaluationType == null) {
            throw new IllegalArgumentException("L'étudiant, la matière et le type d'évaluation ne peuvent pas être null");
        }
        if (valeur < 0 || valeur > 20) {
            throw new IllegalArgumentException("La note doit être entre 0 et 20");
        }

        Note note = new Note(etudiant, matiere, evaluationType, valeur);
        noteRepository.save(note);
    }

    public void updateNote(Note note) {
        if (note == null || note.getId() == null) {
            throw new IllegalArgumentException("La note et son ID ne peuvent pas être null");
        }
        if (note.isEstValidee()) {
            throw new IllegalStateException("Impossible de modifier une note validée");
        }
        noteRepository.update(note);
    }

    public void deleteNote(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID note invalide");
        }
        noteRepository.delete(id);
    }

    public Optional<Note> getNoteById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID note invalide");
        }
        return noteRepository.findById(id);
    }

    public List<Note> getNotesByStudent(Etudiant etudiant) {
        if (etudiant == null) {
            throw new IllegalArgumentException("L'étudiant ne peut pas être null");
        }
        return noteRepository.findByEtudiant(etudiant);
    }

    public List<Note> getNotesByMatiere(Matiere matiere) {
        if (matiere == null) {
            throw new IllegalArgumentException("La matière ne peut pas être null");
        }
        return noteRepository.findByMatiere(matiere);
    }

    public List<Note> getNotesByStudentAndMatiere(Etudiant etudiant, Matiere matiere) {
        if (etudiant == null || matiere == null) {
            throw new IllegalArgumentException("L'étudiant et la matière ne peuvent pas être null");
        }
        return noteRepository.findByEtudiantAndMatiere(etudiant, matiere);
    }

    public void saisirNote(Long noteId, double valeur) {
        Optional<Note> optNote = getNoteById(noteId);
        if (!optNote.isPresent()) {
            throw new IllegalArgumentException("Note non trouvée");
        }

        Note note = optNote.get();
        note.saisir(valeur);
        updateNote(note);
    }

    public void modifierNote(Long noteId, double nouvelleValeur, Utilisateur utilisateur) {
        Optional<Note> optNote = getNoteById(noteId);
        if (!optNote.isPresent()) {
            throw new IllegalArgumentException("Note non trouvée");
        }

        Note note = optNote.get();
        double ancienneValeur = note.getValeur();
        note.modifier(nouvelleValeur);
        updateNote(note);

        // Enregistrement audit
        String details = "Modification note: " + ancienneValeur + " -> " + nouvelleValeur;
        AuditLog auditLog = new AuditLog("Note", note.getId(), "MODIFICATION", utilisateur, details);
        auditRepository.save(auditLog);
    }

    public void validerNote(Long noteId, Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }

        Optional<Note> optNote = getNoteById(noteId);
        if (!optNote.isPresent()) {
            throw new IllegalArgumentException("Note non trouvée");
        }

        Note note = optNote.get();
        utilisateur.validerNote(note);
        noteRepository.update(note);

        // Enregistrement audit
        AuditLog auditLog = new AuditLog("Note", note.getId(), "VALIDATION", utilisateur,
            "Validation note: " + note.getValeur() + " pour " + note.getEtudiant().getMatricule());
        auditRepository.save(auditLog);
    }

    public List<Note> getValidatedNotes() {
        return noteRepository.findValidatedNotes();
    }

    public List<Note> getUnvalidatedNotes() {
        return noteRepository.findUnvalidatedNotes();
    }

    public double getAverageNoteForStudentInMatiere(Etudiant etudiant, Matiere matiere) {
        if (etudiant == null || matiere == null) {
            throw new IllegalArgumentException("L'étudiant et la matière ne peuvent pas être null");
        }
        return matiere.getMoyenneMatiere(etudiant);
    }

    public int getCountNotesValidatedByUser(Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }

        long count = 0;
        List<Note> notesValidees = getValidatedNotes();
        for (Note note : notesValidees) {
            if (note.getValideeBy() != null && note.getValideeBy().getId().equals(utilisateur.getId())) {
                count++;
            }
        }
        return (int) count;
    }
}

