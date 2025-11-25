package com.demo;

import com.demo.entities.*;
import com.demo.services.*;
import com.demo.repositories.*;
import com.demo.repositories.impl.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== SYSTÈME DE GESTION DES NOTES ET DÉLIBÉRATIONS ===\n");

        // Initialisation des repositories
        StudentRepository studentRepository = new StudentRepositoryImpl();
        NoteRepository noteRepository = new NoteRepositoryImpl();
        ModuleRepository moduleRepository = new ModuleRepositoryImpl();
        SemestreRepository semestreRepository = new SemestreRepositoryImpl();
        MatiereRepository matiereRepository = new MatiereRepositoryImpl();
        AuditRepository auditRepository = new AuditRepositoryImpl();
        DeliberationRuleRepository deliberationRuleRepository = new DeliberationRuleRepositoryImpl();
        UtilisateurRepository utilisateurRepository = new UtilisateurRepositoryImpl();

        // Initialisation des services
        StudentService studentService = new StudentService(studentRepository);
        NoteService noteService = new NoteService(noteRepository, auditRepository);
        ModuleService moduleService = new ModuleService(moduleRepository, matiereRepository);
        AuditService auditService = new AuditService(auditRepository);
        DeliberationService deliberationService = new DeliberationService(deliberationRuleRepository, auditRepository);
        ExcelImportService excelImportService = new ExcelImportService(studentRepository, noteRepository,
                                                                        matiereRepository, auditRepository, noteService);

        System.out.println("1. Création des utilisateurs...");
        Utilisateur admin = new Utilisateur("Admin Système", "admin@school.edu", "ADMIN");
        utilisateurRepository.save(admin);
        Utilisateur enseignant = new Utilisateur("Prof Mathématiques", "prof.math@school.edu", "ENSEIGNANT");
        utilisateurRepository.save(enseignant);
        System.out.println("✓ Utilisateurs créés\n");

        System.out.println("2. Création des semestres...");
        Semestre semestre1 = new Semestre("Semestre 1", "2024-2025");
        semestreRepository.save(semestre1);
        System.out.println("✓ Semestre créé: " + semestre1.getNom() + "\n");

        System.out.println("3. Création des modules...");
        CourseModule moduleAlgebra = new CourseModule("MOD-ALG", "Algèbre Linéaire", 3.0, semestre1);
        moduleRepository.save(moduleAlgebra);
        CourseModule moduleAnalyse = new CourseModule("MOD-ANA", "Analyse Mathématique", 3.0, semestre1);
        moduleRepository.save(moduleAnalyse);
        System.out.println("✓ Modules créés\n");

        System.out.println("4. Création des matières...");
        Matiere algebreMat1 = new Matiere("ALG-01", "Algèbre 1", 1.5, moduleAlgebra);
        matiereRepository.save(algebreMat1);
        Matiere algebreMat2 = new Matiere("ALG-02", "Algèbre 2", 1.5, moduleAlgebra);
        matiereRepository.save(algebreMat2);

        Matiere analyseMat1 = new Matiere("ANA-01", "Analyse 1", 1.5, moduleAnalyse);
        matiereRepository.save(analyseMat1);
        Matiere analyseMat2 = new Matiere("ANA-02", "Analyse 2", 1.5, moduleAnalyse);
        matiereRepository.save(analyseMat2);
        System.out.println("✓ Matières créées\n");

        System.out.println("5. Création des étudiants...");
        studentService.createStudent("MAT001", "Dupont", "Jean", "Informatique", "L2", "G1");
        studentService.createStudent("MAT002", "Martin", "Marie", "Informatique", "L2", "G1");
        studentService.createStudent("MAT003", "Bernard", "Pierre", "Informatique", "L2", "G2");
        System.out.println("✓ Étudiants créés\n");

        List<Etudiant> etudiants = studentRepository.findAll();
        System.out.println("6. Consultation des fiches étudiants...");
        for (Etudiant e : etudiants) {
            System.out.println("   " + e.consulterFiche());
        }
        System.out.println();

        System.out.println("7. Création des types d'évaluation...");
        EvaluationType evalCC = new EvaluationType("CC", "Contrôle Continu");
        EvaluationType evalFinal = new EvaluationType("FINAL", "Examen Final");
        EvaluationType evalTP = new EvaluationType("TP", "Travaux Pratiques");
        System.out.println("✓ Types d'évaluation créés\n");

        System.out.println("8. Saisie des notes...");
        noteService.createNote(etudiants.get(0), algebreMat1, evalCC, 15.0);
        noteService.createNote(etudiants.get(0), algebreMat1, evalFinal, 16.5);
        noteService.createNote(etudiants.get(0), algebreMat2, evalCC, 14.0);
        noteService.createNote(etudiants.get(0), algebreMat2, evalFinal, 15.0);
        noteService.createNote(etudiants.get(0), analyseMat1, evalCC, 13.5);
        noteService.createNote(etudiants.get(0), analyseMat1, evalFinal, 14.5);

        noteService.createNote(etudiants.get(1), algebreMat1, evalCC, 12.0);
        noteService.createNote(etudiants.get(1), algebreMat1, evalFinal, 13.0);
        noteService.createNote(etudiants.get(1), algebreMat2, evalCC, 11.5);
        noteService.createNote(etudiants.get(1), algebreMat2, evalFinal, 12.5);
        noteService.createNote(etudiants.get(1), analyseMat1, evalCC, 10.0);
        noteService.createNote(etudiants.get(1), analyseMat1, evalFinal, 11.0);

        noteService.createNote(etudiants.get(2), algebreMat1, evalCC, 18.0);
        noteService.createNote(etudiants.get(2), algebreMat1, evalFinal, 19.0);
        noteService.createNote(etudiants.get(2), algebreMat2, evalCC, 17.5);
        noteService.createNote(etudiants.get(2), algebreMat2, evalFinal, 18.5);
        noteService.createNote(etudiants.get(2), analyseMat1, evalCC, 16.0);
        noteService.createNote(etudiants.get(2), analyseMat1, evalFinal, 17.0);
        System.out.println("✓ Notes saisies\n");

        System.out.println("9. Validation des notes...");
        List<Note> notesNonValidees = noteRepository.findUnvalidatedNotes();
        for (Note note : notesNonValidees) {
            noteService.validerNote(note.getId(), enseignant);
        }
        System.out.println("✓ " + notesNonValidees.size() + " notes validées\n");

        System.out.println("10. Calcul des moyennes...");
        for (Etudiant e : etudiants) {
            double moyModule1 = moduleService.calculateModuleAverage(moduleAlgebra, e);
            double moyModule2 = moduleService.calculateModuleAverage(moduleAnalyse, e);
            double moySemestre = semestre1.calculerMoyenneSemestre(e);
            System.out.println("   " + e.getPrenom() + " " + e.getNom() + ":");
            System.out.println("      - Module Algèbre: " + String.format("%.2f", moyModule1));
            System.out.println("      - Module Analyse: " + String.format("%.2f", moyModule2));
            System.out.println("      - Moyenne Semestre: " + String.format("%.2f", moySemestre));
        }
        System.out.println();

        System.out.println("11. Création de la règle de délibération...");
        deliberationService.createDeliberationRule(10.0, 8.0, true, 11.0);
        System.out.println("✓ Règle de délibération créée (Seuil: 10.0, Note éliminatoire: 8.0)\n");

        System.out.println("12. Délibération des étudiants...");
        for (Etudiant e : etudiants) {
            Decision decision = deliberationService.deliberateStudent(e, semestre1, admin);
            String status = decision.isValidated() ? "✓ VALIDÉ" : "✗ NON VALIDÉ";
            System.out.println("   " + e.getPrenom() + " " + e.getNom() + ": " + status);
            System.out.println("      Message: " + decision.getMessage());
        }
        System.out.println();

        System.out.println("13. Classement des étudiants...");
        List<Etudiant> etudiants_sorted = semestre1.classerEtudiants(new ArrayList<>(etudiants));
        int rang = 1;
        for (Etudiant e : etudiants_sorted) {
            double moyenne = semestre1.calculerMoyenneSemestre(e);
            System.out.println("   " + rang + ". " + e.getPrenom() + " " + e.getNom() +
                             " - Moyenne: " + String.format("%.2f", moyenne));
            rang++;
        }
        System.out.println();

        System.out.println("14. Rapport d'audit...");
        System.out.println("   Total actions enregistrées: " + auditService.getAllAuditLogs().size());
        System.out.println("   Actions par utilisateur (Admin): " +
                         auditService.getCountActionsForUser(admin));
        System.out.println("   Actions sur Notes: " +
                         auditService.getCountActionsForEntity("Note"));
        System.out.println();

        System.out.println("15. Statistiques...");
        int approves = deliberationService.getCountApprovedStudents(etudiants, semestre1, admin);
        int rejected = deliberationService.getCountRejectedStudents(etudiants, semestre1, admin);
        System.out.println("   Étudiants validés: " + approves + "/" + etudiants.size());
        System.out.println("   Étudiants non validés: " + rejected + "/" + etudiants.size());
        System.out.println();

        System.out.println("=== DÉMONSTRATION TERMINÉE AVEC SUCCÈS ===");
    }
}