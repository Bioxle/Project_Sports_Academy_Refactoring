package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.Subscription;
import com.example.SprotsAcademy.model.TrainingProgram;
import com.example.SprotsAcademy.service.AthleteService;
import com.example.SprotsAcademy.service.SubscriptionService;
import com.example.SprotsAcademy.service.TrainingProgramService;
import com.example.SprotsAcademy.ui.ViewManager;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;

public class AddSubscriptionController {

    private final SubscriptionService subscriptionService;
    private final AthleteService athleteService;
    private final TrainingProgramService trainingProgramService;
    private final ViewManager viewManager;

    @FXML private TableView<Athlete> athleteTable;
    @FXML private TableColumn<Athlete, Integer> athleteSerialColumn;
    @FXML private TableColumn<Athlete, String> athleteNameColumn;
    @FXML private TableColumn<Athlete, String> athleteSurnameColumn;

    @FXML private TableView<TrainingProgram> programTable;
    @FXML private TableColumn<TrainingProgram, String> programSportColumn;
    @FXML private TableColumn<TrainingProgram, String> programCoachColumn;
    @FXML private TableColumn<TrainingProgram, Integer> programMinExpColumn;
    @FXML private TableColumn<TrainingProgram, String> programSheetColumn;
    @FXML private TableColumn<TrainingProgram, Integer> programDurationColumn;
    @FXML private TableColumn<TrainingProgram, String> programDayColumn;

    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField costField;
    @FXML private TextField discountField;

    @FXML private Label messageLabel;

    public AddSubscriptionController(
            SubscriptionService subscriptionService,
            AthleteService athleteService,
            TrainingProgramService trainingProgramService,
            ViewManager viewManager) {

        this.subscriptionService = subscriptionService;
        this.athleteService = athleteService;
        this.trainingProgramService = trainingProgramService;
        this.viewManager = viewManager;
    }

    @FXML
    private void initialize() {
        setupAthleteTable();
        setupProgramTable();
        loadData();
    }

    private void setupAthleteTable() {
        athleteSerialColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getSerialNumber()));

        athleteNameColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getName()));

        athleteSurnameColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getSurname()));
    }

    private void setupProgramTable() {
        programSportColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getSport()));

        programCoachColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getCoach()));

        programMinExpColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getMinimumExp()));

        programSheetColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getSheet()));

        programDurationColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getDuration()));

        programDayColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getDayOfTheWeek()));
    }

    private void loadData() {
        try {
            athleteTable.setItems(
                    FXCollections.observableArrayList(
                            athleteService.getAllAthletes()
                    )
            );

            programTable.setItems(
                    FXCollections.observableArrayList(
                            trainingProgramService.getAllTrainingPrograms()
                    )
            );
        } catch (RuntimeException e) {
            showMessage("Failed to load selection data: " + e.getMessage(), false);
        }
    }

    @FXML
    private void onCreateSubscription() {
        Athlete selectedAthlete =
                athleteTable.getSelectionModel().getSelectedItem();
        TrainingProgram selectedProgram =
                programTable.getSelectionModel().getSelectedItem();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String costText = costField.getText().trim();
        String discountText = discountField.getText().trim();

        if (selectedAthlete == null || selectedProgram == null
                || startDate == null || endDate == null
                || costText.isEmpty() || discountText.isEmpty()) {
            showMessage(
                    "Please select Athlete, Training Program, and enter all details.",
                    false
            );
            return;
        }

        try {
            double monthlyCost = Double.parseDouble(costText);
            double discountPercentage = Double.parseDouble(discountText);

            Subscription subscription = subscriptionService.createSubscription(
                    selectedAthlete,
                    selectedProgram,
                    startDate,
                    endDate,
                    monthlyCost,
                    discountPercentage
            );

            clearFields();
            showMessage(
                    "Subscription successful! Serial number: "
                            + subscription.getSerialNumber(),
                    true
            );

        } catch (NumberFormatException e) {
            showMessage(
                    "Invalid input. Please check the numbers.",
                    false
            );

        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), false);

        } catch (RuntimeException e) {
            showMessage(
                    "Failed to create subscription: " + e.getMessage(),
                    false
            );
        }
    }

    @FXML
    private void onBack() {
        viewManager.navigateTo("subscription_management.fxml");
    }

    private void clearFields() {
        athleteTable.getSelectionModel().clearSelection();
        programTable.getSelectionModel().clearSelection();

        startDatePicker.setValue(null);
        startDatePicker.getEditor().clear();

        endDatePicker.setValue(null);
        endDatePicker.getEditor().clear();

        costField.clear();
        discountField.clear();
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
