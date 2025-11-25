package com.demo.services;

import com.demo.entities.*;
import com.demo.repositories.StudentRepository;
import com.demo.repositories.NoteRepository;
import com.demo.repositories.MatiereRepository;
import com.demo.repositories.AuditRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class ExcelImportService {
    private StudentRepository studentRepository;
    private NoteRepository noteRepository;
    private MatiereRepository matiereRepository;
    private AuditRepository auditRepository;
    private NoteService noteService;

    public ExcelImportService(StudentRepository studentRepository, NoteRepository noteRepository,
                             MatiereRepository matiereRepository, AuditRepository auditRepository,
                             NoteService noteService) {
        this.studentRepository = studentRepository;
        this.noteRepository = noteRepository;
        this.matiereRepository = matiereRepository;
        this.auditRepository = auditRepository;
        this.noteService = noteService;
    }

    public void importStudentsFromExcel(String filePath, Utilisateur utilisateur) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être vide");
        }
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }

        if (!utilisateur.peutImporterFichier()) {
            throw new IllegalStateException("L'utilisateur n'a pas les permissions pour importer des fichiers");
        }

        int count = 0;
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String matricule = getCellValueAsString(row.getCell(0));
                String nom = getCellValueAsString(row.getCell(1));
                String prenom = getCellValueAsString(row.getCell(2));
                String filiere = getCellValueAsString(row.getCell(3));
                String niveau = getCellValueAsString(row.getCell(4));
                String groupe = getCellValueAsString(row.getCell(5));

                if (matricule != null && !matricule.isEmpty()) {
                    try {
                        Etudiant etudiant = new Etudiant(matricule, nom, prenom, filiere, niveau, groupe);
                        studentRepository.save(etudiant);
                        count++;
                    } catch (Exception e) {
                        logImportError(matricule, "Erreur lors de l'import de l'étudiant: " + e.getMessage(), utilisateur);
                    }
                }
            }

            // Enregistrement audit
            String details = "Import de " + count + " étudiants depuis Excel";
            AuditLog auditLog = new AuditLog("Etudiant", 0L, "IMPORT_EXCEL", utilisateur, details);
            auditRepository.save(auditLog);

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier Excel: " + e.getMessage(), e);
        }
    }

    public void importNotesFromExcel(String filePath, Utilisateur utilisateur) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être vide");
        }
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }

        if (!utilisateur.peutImporterFichier()) {
            throw new IllegalStateException("L'utilisateur n'a pas les permissions pour importer des fichiers");
        }

        int count = 0;
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String matriculeEtudiant = getCellValueAsString(row.getCell(0));
                String codeMatiere = getCellValueAsString(row.getCell(1));
                String typeEvaluation = getCellValueAsString(row.getCell(2));
                double valeur = getCellValueAsDouble(row.getCell(3));

                if (matriculeEtudiant != null && codeMatiere != null) {
                    try {
                        Optional<Etudiant> etudiant = studentRepository.findByMatricule(matriculeEtudiant);
                        Optional<Matiere> matiere = matiereRepository.findByCode(codeMatiere);

                        if (etudiant.isPresent() && matiere.isPresent()) {
                            // Recherche du type d'évaluation - création simple avec le code
                            EvaluationType evaluationType = new EvaluationType(typeEvaluation, "Type d'évaluation importé");

                            noteService.createNote(etudiant.get(), matiere.get(), evaluationType, valeur);
                            count++;
                        }
                    } catch (Exception e) {
                        logImportError(matriculeEtudiant, "Erreur lors de l'import de note: " + e.getMessage(), utilisateur);
                    }
                }
            }

            // Enregistrement audit
            String details = "Import de " + count + " notes depuis Excel";
            AuditLog auditLog = new AuditLog("Note", 0L, "IMPORT_EXCEL", utilisateur, details);
            auditRepository.save(auditLog);

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier Excel: " + e.getMessage(), e);
        }
    }

    public void exportStudentsToExcel(String filePath, List<Etudiant> etudiants, Utilisateur utilisateur) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être vide");
        }
        if (etudiants == null) {
            throw new IllegalArgumentException("La liste des étudiants ne peut pas être null");
        }
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Étudiants");

            // En-têtes
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Matricule");
            headerRow.createCell(1).setCellValue("Nom");
            headerRow.createCell(2).setCellValue("Prénom");
            headerRow.createCell(3).setCellValue("Filière");
            headerRow.createCell(4).setCellValue("Niveau");
            headerRow.createCell(5).setCellValue("Groupe");

            // Données
            int rowNum = 1;
            for (Etudiant etudiant : etudiants) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(etudiant.getMatricule());
                row.createCell(1).setCellValue(etudiant.getNom());
                row.createCell(2).setCellValue(etudiant.getPrenom());
                row.createCell(3).setCellValue(etudiant.getFiliere());
                row.createCell(4).setCellValue(etudiant.getNiveau());
                row.createCell(5).setCellValue(etudiant.getGroupe());
            }

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }

            // Enregistrement audit
            String details = "Export de " + etudiants.size() + " étudiants vers Excel";
            AuditLog auditLog = new AuditLog("Etudiant", 0L, "EXPORT_EXCEL", utilisateur, details);
            auditRepository.save(auditLog);

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la création du fichier Excel: " + e.getMessage(), e);
        }
    }

    public void exportNotesToExcel(String filePath, List<Note> notes, Utilisateur utilisateur) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être vide");
        }
        if (notes == null) {
            throw new IllegalArgumentException("La liste des notes ne peut pas être null");
        }
        if (utilisateur == null) {
            throw new IllegalArgumentException("L'utilisateur ne peut pas être null");
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Notes");

            // En-têtes
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Matricule Étudiant");
            headerRow.createCell(1).setCellValue("Code Matière");
            headerRow.createCell(2).setCellValue("Type Évaluation");
            headerRow.createCell(3).setCellValue("Valeur");
            headerRow.createCell(4).setCellValue("Date Saisie");
            headerRow.createCell(5).setCellValue("Validée");

            // Données
            int rowNum = 1;
            for (Note note : notes) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(note.getEtudiant().getMatricule());
                row.createCell(1).setCellValue(note.getMatiere().getCode());
                row.createCell(2).setCellValue(note.getEvaluationType().getNom());
                row.createCell(3).setCellValue(note.getValeur());
                row.createCell(4).setCellValue(note.getDateSaisie().toString());
                row.createCell(5).setCellValue(note.isEstValidee() ? "OUI" : "NON");
            }

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                workbook.write(fos);
            }

            // Enregistrement audit
            String details = "Export de " + notes.size() + " notes vers Excel";
            AuditLog auditLog = new AuditLog("Note", 0L, "EXPORT_EXCEL", utilisateur, details);
            auditRepository.save(auditLog);

        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la création du fichier Excel: " + e.getMessage(), e);
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return null;
        }
    }

    private double getCellValueAsDouble(Cell cell) {
        if (cell == null) {
            return 0.0;
        }

        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }
        return 0.0;
    }

    private void logImportError(String reference, String message, Utilisateur utilisateur) {
        String details = "Erreur import - Référence: " + reference + " - " + message;
        AuditLog auditLog = new AuditLog("Import", 0L, "ERROR", utilisateur, details);
        auditRepository.save(auditLog);
    }
}

