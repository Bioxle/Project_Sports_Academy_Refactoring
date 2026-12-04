package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.TrainingProgram;
import com.example.SprotsAcademy.model.TrainingProgramReservation;
import com.example.SprotsAcademy.service.ReservationService;
import com.example.SprotsAcademy.ui.ViewManager;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ReservationManagementController {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ReservationService reservationService;
    private final ViewManager viewManager;

    @FXML private TableView<TrainingProgramReservation> reservationTable;

    @FXML private TableColumn<TrainingProgramReservation, String> sportColumn;
    @FXML private TableColumn<TrainingProgramReservation, String> athleteColumn;
    @FXML private TableColumn<TrainingProgramReservation, String> dateColumn;

    @FXML private Label messageLabel;

    public ReservationManagementController(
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
            messageLabel.setText("Failed to load reservations: " + e.getMessage());
            messageLabel.getStyleClass().removeAll("error-message");
            messageLabel.getStyleClass().add("error-message");
        }
    }

    @FXML
    private void onCreateReservation() {
        viewManager.navigateTo("add_reservation.fxml");
    }

    @FXML
    private void onCancelReservation() {
        viewManager.navigateTo("cancel_reservation.fxml");
    }

    @FXML
    private void onBack() {
        viewManager.navigateTo("main_menu.fxml");
    }
}
