package com.demo.entities;

import java.util.ArrayList;
import java.util.List;

public class Decision {
    private boolean isValidated;
    private String message;
    private List<String> modulesNonValides;

    // Constructeurs
    public Decision() {
        this.modulesNonValides = new ArrayList<>();
    }

    public Decision(boolean isValidated, String message) {
        this.isValidated = isValidated;
        this.message = message;
        this.modulesNonValides = new ArrayList<>();
    }

    // Getters et Setters
    public boolean isValidated() {
        return isValidated;
    }

    public void setValidated(boolean validated) {
        isValidated = validated;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<String> getModulesNonValides() {
        return modulesNonValides;
    }

    public void setModulesNonValides(List<String> modulesNonValides) {
        this.modulesNonValides = modulesNonValides;
    }

    @Override
    public String toString() {
        return "Decision{" +
                "isValidated=" + isValidated +
                ", message='" + message + '\'' +
                ", modulesNonValides=" + modulesNonValides +
                '}';
    }
}

