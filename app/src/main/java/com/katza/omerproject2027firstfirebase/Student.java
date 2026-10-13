package com.katza.omerproject2027firstfirebase;

public class Student {
    private String id;
    private String fullName;
    private int grade;

    public Student() {
    }

    public Student(String id, String fullName, int grade) {
        this.id = id;
        this.fullName = fullName;
        this.grade = grade;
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

    public int getGrade() {
        return grade;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }

    @Override
    public String toString() {
        return "\n\n************************************\nשם מלא: " + this.getFullName()
                + "\nמספר ת.ז.: " + this.getId()
                + "\nציון סופי: " + this.getGrade()
                + "\n************************************\n\n";
    }
}