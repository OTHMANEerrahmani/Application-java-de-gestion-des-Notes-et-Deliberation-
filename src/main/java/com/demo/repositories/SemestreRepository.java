package com.demo.repositories;

import com.demo.entities.Semestre;
import java.util.List;
import java.util.Optional;

public interface SemestreRepository {
    void save(Semestre semestre);
    void update(Semestre semestre);
    void delete(Long id);
    Optional<Semestre> findById(Long id);
    Optional<Semestre> findByNom(String nom);
    List<Semestre> findAll();
    List<Semestre> findByAnneeScolaire(String anneeScolaire);
}

