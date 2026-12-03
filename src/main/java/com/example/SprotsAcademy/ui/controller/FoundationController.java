package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.service.AthleteService;
import com.example.SprotsAcademy.service.TrainingProgramService;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class FoundationController {

    private final AthleteService athleteService;
    private final TrainingProgramService trainingProgramService;

    @FXML
    private Label statusLabel;

    public FoundationController(
            AthleteService athleteService,
            TrainingProgramService trainingProgramService) {

        this.athleteService = athleteService;
        this.trainingProgramService = trainingProgramService;
    }

    @FXML
    private void initialize() {
        statusLabel.setText(
                "JavaFX foundation ready!\n"
                        + "Athletes: "
                        + athleteService.getAllAthletes().size()
                        + "\nTraining programs: "
                        + trainingProgramService.getAllTrainingPrograms().size()
        );
    }
}