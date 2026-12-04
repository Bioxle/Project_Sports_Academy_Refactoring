package com.example.SprotsAcademy.model;

import java.time.LocalDate;

public class Athlete extends User {
    private Boolean professional;
    private int experienceLevel;

    public Athlete() {
        super();
    }

    public Athlete(String name, String surname, String sheet, LocalDate dateOfBirth, String contact, Boolean professional, int experienceLevel) {
        super(name, surname, sheet, dateOfBirth, contact);
        this.professional = professional;
        this.experienceLevel = experienceLevel;
    }

    public Athlete(int serialNumber, String name, String surname, String sheet, LocalDate dateOfBirth, String contact, Boolean professional, int experienceLevel) {
        super(serialNumber, name, surname, sheet, dateOfBirth, contact);
        this.professional = professional;
        this.experienceLevel = experienceLevel;
    }

    public Boolean getProfessional() {
        return professional;
    }

    public void setProfessional(Boolean professional) {
        this.professional = professional;
    }

    public int getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(int experienceLevel) {
        this.experienceLevel = experienceLevel;
    }
}
