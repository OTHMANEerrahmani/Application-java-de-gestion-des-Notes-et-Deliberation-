package com.demo.utils;

import com.demo.entities.Etudiant;
import com.demo.entities.Note;
import java.time.LocalDate;
import java.util.List;

public class ReportGenerator {

    public static String generateStudentReport(Etudiant etudiant, double semesterAverage) {
        StringBuilder report = new StringBuilder();
        report.append("=== RAPPORT ÉTUDIANT ===\n");
        report.append("Matricule: ").append(etudiant.getMatricule()).append("\n");
        report.append("Nom: ").append(etudiant.getNom()).append(" ").append(etudiant.getPrenom()).append("\n");
        report.append("Filière: ").append(etudiant.getFiliere()).append("\n");
        report.append("Niveau: ").append(etudiant.getNiveau()).append("\n");
        report.append("Groupe: ").append(etudiant.getGroupe()).append("\n");
        report.append("Moyenne Semestre: ").append(String.format("%.2f", semesterAverage)).append("\n");
        report.append("Date: ").append(LocalDate.now()).append("\n");
        report.append("=".repeat(30)).append("\n");
        return report.toString();
    }

    public static String generateGradeDistributionReport(List<Note> notes) {
        StringBuilder report = new StringBuilder();
        report.append("=== RAPPORT DE DISTRIBUTION DES NOTES ===\n");

        double avg = StatisticsCalculator.calculateAverageGrade(notes);
        double median = StatisticsCalculator.calculateMedianGrade(notes);
        double min = StatisticsCalculator.calculateMinGrade(notes);
        double max = StatisticsCalculator.calculateMaxGrade(notes);
        double stdDev = StatisticsCalculator.calculateStandardDeviation(notes);

        report.append("Nombre de notes: ").append(notes.stream().filter(Note::isEstValidee).count()).append("\n");
        report.append("Moyenne: ").append(String.format("%.2f", avg)).append("\n");
        report.append("Médiane: ").append(String.format("%.2f", median)).append("\n");
        report.append("Min: ").append(String.format("%.2f", min)).append("\n");
        report.append("Max: ").append(String.format("%.2f", max)).append("\n");
        report.append("Écart-type: ").append(String.format("%.2f", stdDev)).append("\n");
        report.append("Date: ").append(LocalDate.now()).append("\n");
        report.append("=".repeat(30)).append("\n");
        return report.toString();
    }

    public static String generateSummaryStatistics(List<Note> allNotes) {
        StringBuilder report = new StringBuilder();
        report.append("=== STATISTIQUES GLOBALES ===\n");

        int totalNotes = (int) allNotes.stream().filter(Note::isEstValidee).count();
        int passed = StatisticsCalculator.countGradesAboveThreshold(allNotes, 10.0);
        int failed = StatisticsCalculator.countGradesBelowThreshold(allNotes, 10.0);
        double successRate = StatisticsCalculator.calculatePercentageOfSuccess(allNotes, 10.0);

        report.append("Total notes saisies: ").append(totalNotes).append("\n");
        report.append("Notes réussies (≥10): ").append(passed).append("\n");
        report.append("Notes échouées (<10): ").append(failed).append("\n");
        report.append("Taux de réussite: ").append(String.format("%.2f", successRate)).append("%\n");
        report.append("Date: ").append(LocalDate.now()).append("\n");
        report.append("=".repeat(30)).append("\n");
        return report.toString();
    }
}

