package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.service.AthleteService;
import com.example.SprotsAcademy.ui.ViewManager;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class AthleteRegistrationController {

    private final AthleteService athleteService;
    private final ViewManager viewManager;

    @FXML private TextField nameInput;
    @FXML private TextField surnameInput;
    @FXML private TextField contactInput;
    @FXML private TextField sheetInput;
    @FXML private TextField expLevelField;

    @FXML private DatePicker dobInput;

    @FXML private RadioButton yes;
    @FXML private ToggleGroup professionalGroup;

    @FXML private Label messageLabel;

    public AthleteRegistrationController(
            AthleteService athleteService,
            ViewManager viewManager) {

        this.athleteService = athleteService;
        this.viewManager = viewManager;
    }

    @FXML
    private void onRegister() {
        try {
            int experienceLevel = Integer.parseInt(
                    expLevelField.getText().trim()
            );

            Athlete athlete = athleteService.registerAthlete(
                    nameInput.getText().trim(),
                    surnameInput.getText().trim(),
                    sheetInput.getText().trim(),
                    dobInput.getValue(),
                    contactInput.getText().trim(),
                    yes.isSelected(),
                    experienceLevel
            );

            clearFields();

            showMessage(
                    "Athlete registered successfully! Serial number: "
                            + athlete.getSerialNumber(),
                    true
            );

        } catch (NumberFormatException e) {
            showMessage(
                    "Experience level must be an integer between 1 and 5.",
                    false
            );

        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), false);

        } catch (RuntimeException e) {
            showMessage(
                    "Registration failed: " + e.getMessage(),
                    false
            );
        }
    }

    @FXML
    private void onBack() {
        viewManager.navigateTo("athlete_management.fxml");
    }

    private void clearFields() {
        nameInput.clear();
        surnameInput.clear();
        contactInput.clear();
        sheetInput.clear();
        expLevelField.clear();

        dobInput.setValue(null);
        dobInput.getEditor().clear();

        professionalGroup.selectToggle(null);
    }

    private void showMessage(String message, boolean success) {
        messageLabel.setText(message);

        messageLabel.getStyleClass().removeAll(
                "success-message", "error-message"
        );

        messageLabel.getStyleClass().add(
                success ? "success-message" : "error-message"
        );
    }
}