package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.ui.ViewManager;
import javafx.fxml.FXML;

public class MainMenuController {

    private final ViewManager viewManager;

    public MainMenuController(ViewManager viewManager) {
        this.viewManager = viewManager;
    }

    @FXML
    private void onAthleteManagement() {
        viewManager.navigateTo("athlete_management.fxml");
    }

    @FXML
    private void onSubscriptionManagement() {
        viewManager.navigateTo("subscription_management.fxml");
    }

    @FXML
    private void onReservationManagement() {
        viewManager.navigateTo("reservation_management.fxml");
    }
}