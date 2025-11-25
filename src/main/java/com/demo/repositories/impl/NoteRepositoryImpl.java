package com.demo.repositories.impl;

import com.demo.entities.Note;
import com.demo.entities.Etudiant;
import com.demo.entities.Matiere;
import com.demo.repositories.NoteRepository;
import java.util.*;
import java.util.stream.Collectors;

public class NoteRepositoryImpl implements NoteRepository {
    private Map<Long, Note> storage = new HashMap<>();
    private Long nextId = 1L;

    @Override
    public void save(Note note) {
        if (note.getId() == null) {
            note.setId(nextId++);
        }
        storage.put(note.getId(), note);
    }

    @Override
    public void update(Note note) {
        if (note.getId() == null || !storage.containsKey(note.getId())) {
            throw new IllegalArgumentException("Note non trouvée");
        }
        storage.put(note.getId(), note);
    }

    @Override
    public void delete(Long id) {
        if (!storage.containsKey(id)) {
            throw new IllegalArgumentException("Note non trouvée");
        }
        storage.remove(id);
    }

    @Override
    public Optional<Note> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Note> findByEtudiant(Etudiant etudiant) {
        return storage.values().stream()
                .filter(n -> n.getEtudiant().getId().equals(etudiant.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Note> findByMatiere(Matiere matiere) {
        return storage.values().stream()
                .filter(n -> n.getMatiere().getId().equals(matiere.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Note> findByEtudiantAndMatiere(Etudiant etudiant, Matiere matiere) {
        return storage.values().stream()
                .filter(n -> n.getEtudiant().getId().equals(etudiant.getId()) &&
                             n.getMatiere().getId().equals(matiere.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Note> findValidatedNotes() {
        return storage.values().stream()
                .filter(Note::isEstValidee)
                .collect(Collectors.toList());
    }

    @Override
    public List<Note> findUnvalidatedNotes() {
        return storage.values().stream()
                .filter(n -> !n.isEstValidee())
                .collect(Collectors.toList());
    }
}

