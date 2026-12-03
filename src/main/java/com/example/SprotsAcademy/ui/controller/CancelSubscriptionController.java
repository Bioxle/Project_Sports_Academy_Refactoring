package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.Subscription;
import com.example.SprotsAcademy.model.TrainingProgram;
import com.example.SprotsAcademy.service.SubscriptionService;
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

public class CancelSubscriptionController {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final SubscriptionService subscriptionService;
    private final ViewManager viewManager;

    @FXML private TableView<Subscription> subscriptionTable;

    @FXML private TableColumn<Subscription, String> athleteColumn;
    @FXML private TableColumn<Subscription, String> programColumn;
    @FXML private TableColumn<Subscription, String> startDateColumn;
    @FXML private TableColumn<Subscription, String> endDateColumn;

    @FXML private Label messageLabel;

    public CancelSubscriptionController(
            SubscriptionService subscriptionService,
            ViewManager viewManager) {

        this.subscriptionService = subscriptionService;
        this.viewManager = viewManager;
    }

    @FXML
    private void initialize() {
        setupTable();
        refreshTable();
    }

    private void setupTable() {
        athleteColumn.setCellValueFactory(data -> {
            Athlete athlete = data.getValue().getAthlete();
            return new ReadOnlyObjectWrapper<>(
                    athlete != null ? athlete.getName() : ""
            );
        });

        programColumn.setCellValueFactory(data -> {
            TrainingProgram program = data.getValue().getTrainingProgram();
            return new ReadOnlyObjectWrapper<>(
                    program != null ? program.getSport() : ""
            );
        });

        startDateColumn.setCellValueFactory(data -> {
            LocalDate startDate = data.getValue().getStartDate();
            return new ReadOnlyObjectWrapper<>(
                    startDate != null ? startDate.format(DATE_FORMATTER) : ""
            );
        });

        endDateColumn.setCellValueFactory(data -> {
            LocalDate endDate = data.getValue().getEndDate();
            return new ReadOnlyObjectWrapper<>(
                    endDate != null ? endDate.format(DATE_FORMATTER) : ""
            );
        });
    }

    private void refreshTable() {
        try {
            subscriptionTable.setItems(
                    FXCollections.observableArrayList(
                            subscriptionService.getAllSubscriptions()
                    )
            );
            messageLabel.setText("");
        } catch (RuntimeException e) {
            subscriptionTable.setItems(FXCollections.observableArrayList());
            showMessage("Failed to load subscriptions: " + e.getMessage(), false);
        }
    }

    @FXML
    private void onCancelSubscription() {
        Subscription selectedSubscription =
                subscriptionTable.getSelectionModel().getSelectedItem();

        if (selectedSubscription == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "No Selection",
                    "Please select a subscription to cancel."
            );
            return;
        }

        try {
            subscriptionService.cancelSubscription(selectedSubscription);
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

        subscriptionTable.getSelectionModel().clearSelection();
        refreshTable();

        showMessage("Subscription has been successfully canceled.", true);
        showAlert(
                Alert.AlertType.INFORMATION,
                "Subscription Canceled",
                "Subscription has been successfully canceled."
        );
    }

    @FXML
    private void onBack() {
        viewManager.navigateTo("subscription_management.fxml");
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
