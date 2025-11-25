package com.demo.repositories;

import com.demo.entities.Matiere;
import com.demo.entities.CourseModule;
import java.util.List;
import java.util.Optional;

public interface MatiereRepository {
    void save(Matiere matiere);
    void update(Matiere matiere);
    void delete(Long id);
    Optional<Matiere> findById(Long id);
    Optional<Matiere> findByCode(String code);
    List<Matiere> findAll();
    List<Matiere> findByModule(CourseModule module);
}

