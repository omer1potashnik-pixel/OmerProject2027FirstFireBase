package com.katza.omerproject2027firstfirebase;

public class Trainee {
    private String id;
    private String fullName;
    private int fitnessScore;
    private String imageBase64;

    public Trainee() {
    }

    public Trainee(String id, String fullName, int fitnessScore, String imageBase64) {
        this.id = id;
        this.fullName = fullName;
        this.fitnessScore = fitnessScore;
        this.imageBase64 = imageBase64;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getFitnessScore() {
        return fitnessScore;
    }

    public void setFitnessScore(int fitnessScore) {
        this.fitnessScore = fitnessScore;
    }

    public String getImageBase64() {
        return imageBase64;
    }

    public void setImageBase64(String imageBase64) {
        this.imageBase64 = imageBase64;
    }

    @Override
    public String toString() {
        return "\n\n************************************\nשם לוחם: " + this.getFullName()
                + "\nמספר אישי: " + this.getId()
                + "\nציון כושר: " + this.getFitnessScore()
                + "\n(תמונה נשמרה במערכת)"
                + "\n************************************\n\n";
    }
}