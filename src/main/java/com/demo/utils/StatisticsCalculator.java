package com.demo.utils;

import com.demo.entities.Note;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsCalculator {

    public static double calculateMedianGrade(List<Note> notes) {
        if (notes == null || notes.isEmpty()) {
            return 0.0;
        }

        List<Double> values = notes.stream()
                .filter(Note::isEstValidee)
                .map(Note::getValeur)
                .sorted()
                .collect(Collectors.toList());

        if (values.isEmpty()) {
            return 0.0;
        }

        int size = values.size();
        if (size % 2 == 0) {
            return (values.get(size / 2 - 1) + values.get(size / 2)) / 2.0;
        } else {
            return values.get(size / 2);
        }
    }

    public static double calculateStandardDeviation(List<Note> notes) {
        if (notes == null || notes.isEmpty()) {
            return 0.0;
        }

        List<Note> validatedNotes = notes.stream()
                .filter(Note::isEstValidee)
                .collect(Collectors.toList());

        if (validatedNotes.isEmpty()) {
            return 0.0;
        }

        double mean = validatedNotes.stream()
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);

        double variance = validatedNotes.stream()
                .mapToDouble(n -> Math.pow(n.getValeur() - mean, 2))
                .average()
                .orElse(0.0);

        return Math.sqrt(variance);
    }

    public static double calculateMinGrade(List<Note> notes) {
        return notes.stream()
                .filter(Note::isEstValidee)
                .mapToDouble(Note::getValeur)
                .min()
                .orElse(0.0);
    }

    public static double calculateMaxGrade(List<Note> notes) {
        return notes.stream()
                .filter(Note::isEstValidee)
                .mapToDouble(Note::getValeur)
                .max()
                .orElse(0.0);
    }

    public static double calculateAverageGrade(List<Note> notes) {
        return notes.stream()
                .filter(Note::isEstValidee)
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);
    }

    public static int countGradesAboveThreshold(List<Note> notes, double threshold) {
        return (int) notes.stream()
                .filter(n -> n.isEstValidee() && n.getValeur() >= threshold)
                .count();
    }

    public static int countGradesBelowThreshold(List<Note> notes, double threshold) {
        return (int) notes.stream()
                .filter(n -> n.isEstValidee() && n.getValeur() < threshold)
                .count();
    }

    public static Map<String, Integer> groupGradesByRange(List<Note> notes) {
        Map<String, Integer> groups = new LinkedHashMap<>();
        groups.put("[0-4]", 0);
        groups.put("[4-8]", 0);
        groups.put("[8-12]", 0);
        groups.put("[12-16]", 0);
        groups.put("[16-20]", 0);

        for (Note note : notes) {
            if (!note.isEstValidee()) continue;

            double value = note.getValeur();
            if (value < 4) {
                groups.put("[0-4]", groups.get("[0-4]") + 1);
            } else if (value < 8) {
                groups.put("[4-8]", groups.get("[4-8]") + 1);
            } else if (value < 12) {
                groups.put("[8-12]", groups.get("[8-12]") + 1);
            } else if (value < 16) {
                groups.put("[12-16]", groups.get("[12-16]") + 1);
            } else {
                groups.put("[16-20]", groups.get("[16-20]") + 1);
            }
        }

        return groups;
    }

    public static double calculatePercentageOfSuccess(List<Note> notes, double passingGrade) {
        long count = notes.stream()
                .filter(n -> n.isEstValidee() && n.getValeur() >= passingGrade)
                .count();

        long total = notes.stream()
                .filter(Note::isEstValidee)
                .count();

        return total > 0 ? (double) count / total * 100 : 0.0;
    }
}

