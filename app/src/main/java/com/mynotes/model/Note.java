package com.mynotes.model;

import java.io.Serializable;

import java.util.UUID;

public class Note implements Serializable {
    private String id; // Identifiant unique
    private String nom;
    private String description;
    private String date;
    private String priority;
    private String imagePath;
    private boolean isFinished;

    public Note(String nom, String description, String date, String priority, String imagePath) {
        this.id = UUID.randomUUID().toString(); // Génère un ID unique auto
        this.nom = nom;
        this.description = description;
        this.date = date;
        this.priority = priority;
        this.imagePath = imagePath;
        this.isFinished = false;
    }

    // Getters et Setters
    public String getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; } // Nécessaire pour l'édition

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDate() { return date; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public boolean isFinished() { return isFinished; }
    public void setFinished(boolean finished) { isFinished = finished; }
}
