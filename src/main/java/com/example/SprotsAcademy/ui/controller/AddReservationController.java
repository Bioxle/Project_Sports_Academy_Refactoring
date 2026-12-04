package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.TrainingProgram;
import com.example.SprotsAcademy.model.TrainingProgramReservation;
import com.example.SprotsAcademy.service.AthleteService;
import com.example.SprotsAcademy.service.ReservationService;
import com.example.SprotsAcademy.service.TrainingProgramService;
import com.example.SprotsAcademy.ui.ViewManager;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;

public class AddReservationController {

    private final ReservationService reservationService;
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

    @FXML private DatePicker datePicker;

    @FXML private Label messageLabel;

    public AddReservationController(
            ReservationService reservationService,
            AthleteService athleteService,
            TrainingProgramService trainingProgramService,
            ViewManager viewManager) {

        this.reservationService = reservationService;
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
    private void onCreateReservation() {
        Athlete selectedAthlete =
                athleteTable.getSelectionModel().getSelectedItem();
        TrainingProgram selectedProgram =
                programTable.getSelectionModel().getSelectedItem();
        LocalDate selectedDate = datePicker.getValue();

        if (selectedAthlete == null || selectedProgram == null || selectedDate == null) {
            showMessage(
                    "Please select Athlete, Training Program, and enter a date.",
                    false
            );
            return;
        }

        try {
            TrainingProgramReservation reservation = reservationService.createReservation(
                    selectedAthlete,
                    selectedProgram,
                    selectedDate
            );

            clearFields();
            showMessage(
                    "Reservation successful! Code: " + reservation.getUniqueCode(),
                    true
            );

        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), false);

        } catch (RuntimeException e) {
            showMessage(
                    "Failed to create reservation: " + e.getMessage(),
                    false
            );
        }
    }

    @FXML
    private void onBack() {
        viewManager.navigateTo("reservation_management.fxml");
    }

    private void clearFields() {
        athleteTable.getSelectionModel().clearSelection();
        programTable.getSelectionModel().clearSelection();

        datePicker.setValue(null);
        datePicker.getEditor().clear();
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
