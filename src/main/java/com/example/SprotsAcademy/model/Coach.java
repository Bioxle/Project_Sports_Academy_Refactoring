package com.example.SprotsAcademy.model;

import java.time.LocalDate;

public class Coach extends User {
    private Sport sport;
    private String degrees;

    public Coach() {
        super();
    }

    public Coach(String name, String surname, String sheet, LocalDate dateOfBirth, String contact, Sport sport, String degrees) {
        super(name, surname, sheet, dateOfBirth, contact);
        this.sport = sport;
        this.degrees = degrees;
    }

    public Sport getSport() {
        return sport;
    }

    public void setSport(Sport sport) {
        this.sport = sport;
    }

    public String getDegrees() {
        return degrees;
    }

    public void setDegrees(String degrees) {
        this.degrees = degrees;
    }
}
