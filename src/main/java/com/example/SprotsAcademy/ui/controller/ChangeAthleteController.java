package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.service.AthleteService;
import com.example.SprotsAcademy.ui.ViewManager;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class ChangeAthleteController {

    private final AthleteService athleteService;
    private final ViewManager viewManager;

    @FXML private TableView<Athlete> athleteTable;

    @FXML private TableColumn<Athlete, String> nameColumn;
    @FXML private TableColumn<Athlete, String> surnameColumn;
    @FXML private TableColumn<Athlete, LocalDate> dobColumn;
    @FXML private TableColumn<Athlete, String> contactColumn;
    @FXML private TableColumn<Athlete, Boolean> professionalColumn;
    @FXML private TableColumn<Athlete, Integer> experienceColumn;

    @FXML private TextField nameInput;
    @FXML private TextField surnameInput;
    @FXML private TextField contactInput;
    @FXML private TextField sheetInput;
    @FXML private TextField expLevelField;

    @FXML private DatePicker dobInput;

    @FXML private RadioButton yes;
    @FXML private RadioButton no;
    @FXML private ToggleGroup professionalGroup;

    @FXML private Label messageLabel;

    public ChangeAthleteController(
            AthleteService athleteService,
            ViewManager viewManager) {

        this.athleteService = athleteService;
        this.viewManager = viewManager;
    }

    @FXML
    private void initialize() {
        setupTable();
        refreshTable();

        athleteTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldSelection, newSelection) -> {

                    if (newSelection != null) {
                        populateForm(newSelection);
                    } else {
                        clearFields();
                    }

                    messageLabel.setText("");
                });
    }

    private void setupTable() {

        nameColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getName()));

        surnameColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getSurname()));

        dobColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getDateOfBirth()));

        contactColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getContact()));

        professionalColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getProfessional()));

        experienceColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getExperienceLevel()));
    }

    private void refreshTable() {
        athleteTable.setItems(
                FXCollections.observableArrayList(
                        athleteService.getAllAthletes()
                )
        );
    }

    private void populateForm(Athlete athlete) {

        nameInput.setText(athlete.getName());
        surnameInput.setText(athlete.getSurname());
        contactInput.setText(athlete.getContact());
        sheetInput.setText(athlete.getSheet());

        dobInput.setValue(athlete.getDateOfBirth());

        yes.setSelected(
                Boolean.TRUE.equals(athlete.getProfessional())
        );

        no.setSelected(
                Boolean.FALSE.equals(athlete.getProfessional())
        );

        expLevelField.setText(
                String.valueOf(athlete.getExperienceLevel())
        );
    }

    @FXML
    private void onUpdate() {

        Athlete selectedAthlete =
                athleteTable.getSelectionModel().getSelectedItem();

        if (selectedAthlete == null) {
            showMessage(
                    "No athlete selected for update.",
                    false
            );
            return;
        }

        try {
            int experienceLevel = Integer.parseInt(
                    expLevelField.getText().trim()
            );

            athleteService.updateAthlete(
                    selectedAthlete,
                    nameInput.getText().trim(),
                    surnameInput.getText().trim(),
                    sheetInput.getText().trim(),
                    dobInput.getValue(),
                    contactInput.getText().trim(),
                    yes.isSelected(),
                    experienceLevel
            );

        } catch (NumberFormatException e) {

            showMessage(
                    "Experience level must be an integer between 1 and 5.",
                    false
            );
            return;

        } catch (IllegalArgumentException e) {

            showMessage(e.getMessage(), false);
            return;

        } catch (RuntimeException e) {

            // The service may have modified the object
            // before persistence failed.
            athleteTable.getSelectionModel().clearSelection();

            try {
                refreshTable();
            } catch (RuntimeException reloadError) {
                athleteTable.getItems().clear();
            }

            clearFields();

            showMessage(
                    "Update failed: " + e.getMessage(),
                    false
            );
            return;
        }

        athleteTable.getSelectionModel().clearSelection();
        clearFields();

        try {
            refreshTable();
            showMessage("Athlete updated successfully!", true);
        } catch (RuntimeException e) {
            athleteTable.getItems().clear();
            showMessage(
                    "Athlete saved, but the table could not be reloaded.",
                    false
            );
        }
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

    @FXML
    private void onBack() {
        viewManager.navigateTo("athlete_management.fxml");
    }
}