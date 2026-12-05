package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.Subscription;
import com.example.SprotsAcademy.model.TrainingProgram;
import com.example.SprotsAcademy.service.SubscriptionService;
import com.example.SprotsAcademy.ui.ViewManager;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class SubscriptionManagementController {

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

    public SubscriptionManagementController(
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
            messageLabel.setText("Failed to load subscriptions: " + e.getMessage());
            messageLabel.getStyleClass().removeAll("error-message");
            messageLabel.getStyleClass().add("error-message");
        }
    }

    @FXML
    private void onCreateSubscription() {
        viewManager.navigateTo("add_subscription.fxml");
    }

    @FXML
    private void onCancelSubscription() {
        viewManager.navigateTo("cancel_subscription.fxml");
    }

    @FXML
    private void onBack() {
        viewManager.navigateTo("main_menu.fxml");
    }
}
