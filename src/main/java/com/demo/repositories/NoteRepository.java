package com.demo.repositories;

import com.demo.entities.Note;
import com.demo.entities.Etudiant;
import com.demo.entities.Matiere;
import java.util.List;
import java.util.Optional;

public interface NoteRepository {
    void save(Note note);
    void update(Note note);
    void delete(Long id);
    Optional<Note> findById(Long id);
    List<Note> findByEtudiant(Etudiant etudiant);
    List<Note> findByMatiere(Matiere matiere);
    List<Note> findByEtudiantAndMatiere(Etudiant etudiant, Matiere matiere);
    List<Note> findValidatedNotes();
    List<Note> findUnvalidatedNotes();
}

