package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.TrainingProgram;
import com.example.SprotsAcademy.model.TrainingProgramReservation;
import com.example.SprotsAcademy.service.ReservationService;
import com.example.SprotsAcademy.ui.ViewManager;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CancelReservationController {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ReservationService reservationService;
    private final ViewManager viewManager;

    @FXML private TableView<TrainingProgramReservation> reservationTable;

    @FXML private TableColumn<TrainingProgramReservation, String> sportColumn;
    @FXML private TableColumn<TrainingProgramReservation, String> athleteColumn;
    @FXML private TableColumn<TrainingProgramReservation, String> dateColumn;

    @FXML private Label messageLabel;

    public CancelReservationController(
            ReservationService reservationService,
            ViewManager viewManager) {

        this.reservationService = reservationService;
        this.viewManager = viewManager;
    }

    @FXML
    private void initialize() {
        setupTable();
        refreshTable();
    }

    private void setupTable() {
        sportColumn.setCellValueFactory(data -> {
            TrainingProgram program = data.getValue().getTrainingProgram();
            return new ReadOnlyObjectWrapper<>(
                    program != null ? program.getSport() : ""
            );
        });

        athleteColumn.setCellValueFactory(data -> {
            Athlete athlete = data.getValue().getAthlete();
            return new ReadOnlyObjectWrapper<>(
                    athlete != null ? athlete.getName() : ""
            );
        });

        dateColumn.setCellValueFactory(data -> {
            LocalDate trainingDate = data.getValue().getTrainingProgramDate();
            return new ReadOnlyObjectWrapper<>(
                    trainingDate != null ? trainingDate.format(DATE_FORMATTER) : ""
            );
        });
    }

    private void refreshTable() {
        try {
            reservationTable.setItems(
                    FXCollections.observableArrayList(
                            reservationService.getAllReservations()
                    )
            );
            messageLabel.setText("");
        } catch (RuntimeException e) {
            reservationTable.setItems(FXCollections.observableArrayList());
            showMessage("Failed to load reservations: " + e.getMessage(), false);
        }
    }

    @FXML
    private void onCancelReservation() {
        TrainingProgramReservation selectedReservation =
                reservationTable.getSelectionModel().getSelectedItem();

        if (selectedReservation == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "No Selection",
                    "Please select a reservation to cancel."
            );
            return;
        }

        try {
            reservationService.cancelReservation(selectedReservation);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), false);
            return;
        } catch (RuntimeException e) {
            showMessage("Cancellation failed: " + e.getMessage(), false);
            showAlert(
                    Alert.AlertType.ERROR,
                    "Cancellation Failed",
                    e.getMessage()
            );
            return;
        }

        reservationTable.getSelectionModel().clearSelection();
        refreshTable();

        showMessage("Reservation has been successfully canceled.", true);
        showAlert(
                Alert.AlertType.INFORMATION,
                "Reservation Canceled",
                "Reservation has been successfully canceled."
        );
    }

    @FXML
    private void onBack() {
        viewManager.navigateTo("reservation_management.fxml");
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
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
