package com.demo.repositories;

import com.demo.entities.CourseModule;
import com.demo.entities.Semestre;
import java.util.List;
import java.util.Optional;

public interface ModuleRepository {
    void save(CourseModule module);
    void update(CourseModule module);
    void delete(Long id);
    Optional<CourseModule> findById(Long id);
    Optional<CourseModule> findByCode(String code);
    List<CourseModule> findAll();
    List<CourseModule> findBySemestre(Semestre semestre);
}

