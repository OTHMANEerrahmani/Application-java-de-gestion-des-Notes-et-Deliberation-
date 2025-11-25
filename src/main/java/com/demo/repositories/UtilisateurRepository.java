package com.demo.repositories;

import com.demo.entities.Utilisateur;
import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository {
    void save(Utilisateur utilisateur);
    void update(Utilisateur utilisateur);
    void delete(Long id);
    Optional<Utilisateur> findById(Long id);
    Optional<Utilisateur> findByEmail(String email);
    List<Utilisateur> findAll();
    List<Utilisateur> findByRole(String role);
}

