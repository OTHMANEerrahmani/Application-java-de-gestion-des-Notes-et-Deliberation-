package com.demo.services;

import com.demo.entities.Etudiant;
import com.demo.entities.Semestre;
import com.demo.repositories.StudentRepository;
import java.util.List;
import java.util.Optional;

public class StudentService {
    private StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public void createStudent(String matricule, String nom, String prenom, String filiere, String niveau, String groupe) {
        if (matricule == null || matricule.trim().isEmpty()) {
            throw new IllegalArgumentException("Le matricule ne peut pas être vide");
        }
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide");
        }

        Etudiant etudiant = new Etudiant(matricule, nom, prenom, filiere, niveau, groupe);
        studentRepository.save(etudiant);
    }

    public void updateStudent(Etudiant etudiant) {
        if (etudiant == null || etudiant.getId() == null) {
            throw new IllegalArgumentException("L'étudiant et son ID ne peuvent pas être null");
        }
        studentRepository.update(etudiant);
    }

    public void deleteStudent(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID étudiant invalide");
        }
        studentRepository.delete(id);
    }

    public Optional<Etudiant> getStudentById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID étudiant invalide");
        }
        return studentRepository.findById(id);
    }

    public Optional<Etudiant> getStudentByMatricule(String matricule) {
        if (matricule == null || matricule.trim().isEmpty()) {
            throw new IllegalArgumentException("Le matricule ne peut pas être vide");
        }
        return studentRepository.findByMatricule(matricule);
    }

    public List<Etudiant> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Etudiant> getStudentsByGroupe(String groupe) {
        if (groupe == null || groupe.trim().isEmpty()) {
            throw new IllegalArgumentException("Le groupe ne peut pas être vide");
        }
        return studentRepository.findByGroupe(groupe);
    }

    public List<Etudiant> getStudentsByFiliere(String filiere) {
        if (filiere == null || filiere.trim().isEmpty()) {
            throw new IllegalArgumentException("La filière ne peut pas être vide");
        }
        return studentRepository.findByFiliere(filiere);
    }

    public String getStudentInfo(Long id) {
        Optional<Etudiant> etudiant = getStudentById(id);
        if (etudiant.isPresent()) {
            return etudiant.get().consulterFiche();
        }
        return "Étudiant non trouvé";
    }

    public double getSemesterAverage(Long studentId, Semestre semestre) {
        if (studentId == null || semestre == null) {
            throw new IllegalArgumentException("L'ID étudiant et le semestre ne peuvent pas être null");
        }

        Optional<Etudiant> etudiant = getStudentById(studentId);
        if (etudiant.isPresent()) {
            return etudiant.get().calculerMoyenneSemestre(semestre);
        }
        return 0.0;
    }

    public double getAnnualAverage(Long studentId, List<Semestre> semestres) {
        if (studentId == null || semestres == null) {
            throw new IllegalArgumentException("L'ID étudiant et la liste des semestres ne peuvent pas être null");
        }

        Optional<Etudiant> etudiant = getStudentById(studentId);
        if (etudiant.isPresent()) {
            return etudiant.get().calculerMoyenneAnnuelle(semestres);
        }
        return 0.0;
    }

    public List<Etudiant> rankStudentsBySemester(Semestre semestre, List<Etudiant> etudiants) {
        if (semestre == null || etudiants == null) {
            throw new IllegalArgumentException("Le semestre et la liste des étudiants ne peuvent pas être null");
        }
        return semestre.classerEtudiants(etudiants);
    }
}

