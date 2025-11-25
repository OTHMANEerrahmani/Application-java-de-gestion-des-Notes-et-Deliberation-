package com.demo.services;

import com.demo.entities.CourseModule;
import com.demo.entities.Matiere;
import com.demo.entities.Semestre;
import com.demo.entities.Etudiant;
import com.demo.repositories.ModuleRepository;
import com.demo.repositories.MatiereRepository;
import java.util.List;
import java.util.Optional;

public class ModuleService {
    private ModuleRepository moduleRepository;
    private MatiereRepository matiereRepository;

    public ModuleService(ModuleRepository moduleRepository, MatiereRepository matiereRepository) {
        this.moduleRepository = moduleRepository;
        this.matiereRepository = matiereRepository;
    }

    public void createModule(String code, String intitule, double coefficient, Semestre semestre) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Le code du module ne peut pas être vide");
        }
        if (coefficient <= 0) {
            throw new IllegalArgumentException("Le coefficient doit être positif");
        }
        if (semestre == null) {
            throw new IllegalArgumentException("Le semestre ne peut pas être null");
        }

        CourseModule module = new CourseModule(code, intitule, coefficient, semestre);
        moduleRepository.save(module);
    }

    public void updateModule(CourseModule module) {
        if (module == null || module.getId() == null) {
            throw new IllegalArgumentException("Le module et son ID ne peuvent pas être null");
        }
        moduleRepository.update(module);
    }

    public void deleteModule(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID module invalide");
        }
        moduleRepository.delete(id);
    }

    public Optional<CourseModule> getModuleById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID module invalide");
        }
        return moduleRepository.findById(id);
    }

    public Optional<CourseModule> getModuleByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Le code du module ne peut pas être vide");
        }
        return moduleRepository.findByCode(code);
    }

    public List<CourseModule> getAllModules() {
        return moduleRepository.findAll();
    }

    public List<CourseModule> getModulesBySemestre(Semestre semestre) {
        if (semestre == null) {
            throw new IllegalArgumentException("Le semestre ne peut pas être null");
        }
        return moduleRepository.findBySemestre(semestre);
    }

    public void addMatiereToModule(CourseModule module, String codeMat, String intituleMat, double coefficientMat) {
        if (module == null) {
            throw new IllegalArgumentException("Le module ne peut pas être null");
        }
        if (codeMat == null || codeMat.trim().isEmpty()) {
            throw new IllegalArgumentException("Le code de la matière ne peut pas être vide");
        }
        if (coefficientMat <= 0) {
            throw new IllegalArgumentException("Le coefficient doit être positif");
        }

        Matiere matiere = new Matiere(codeMat, intituleMat, coefficientMat, module);
        matiereRepository.save(matiere);
    }

    public List<Matiere> getMatieresOfModule(CourseModule module) {
        if (module == null) {
            throw new IllegalArgumentException("Le module ne peut pas être null");
        }
        return matiereRepository.findByModule(module);
    }

    public double calculateModuleAverage(CourseModule module, Etudiant etudiant) {
        if (module == null || etudiant == null) {
            throw new IllegalArgumentException("Le module et l'étudiant ne peuvent pas être null");
        }
        return module.calculerMoyenneModule(etudiant);
    }

    public double getModuleCoefficient(Long moduleId) {
        Optional<CourseModule> module = getModuleById(moduleId);
        if (module.isPresent()) {
            return module.get().getCoefficient();
        }
        return 0.0;
    }

    public int getNumberOfMatieresInModule(Long moduleId) {
        Optional<CourseModule> module = getModuleById(moduleId);
        if (module.isPresent() && module.get().getMatieres() != null) {
            return module.get().getMatieres().size();
        }
        return 0;
    }

    public void removeMatiereFromModule(Long matiereId) {
        Optional<Matiere> matiere = matiereRepository.findById(matiereId);
        if (matiere.isPresent()) {
            matiereRepository.delete(matiereId);
        } else {
            throw new IllegalArgumentException("Matière non trouvée");
        }
    }
}

