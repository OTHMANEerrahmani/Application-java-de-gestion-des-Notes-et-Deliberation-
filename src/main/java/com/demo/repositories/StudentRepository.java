package com.demo.repositories;

import com.demo.entities.Etudiant;
import java.util.List;
import java.util.Optional;

public interface StudentRepository {
    void save(Etudiant etudiant);
    void update(Etudiant etudiant);
    void delete(Long id);
    Optional<Etudiant> findById(Long id);
    Optional<Etudiant> findByMatricule(String matricule);
    List<Etudiant> findAll();
    List<Etudiant> findByGroupe(String groupe);
    List<Etudiant> findByFiliere(String filiere);
}

