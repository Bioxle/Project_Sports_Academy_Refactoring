package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.service.AthleteService;
import com.example.SprotsAcademy.ui.ViewManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.beans.property.ReadOnlyObjectWrapper;

public class AthleteManagementController {

    private final AthleteService athleteService;
    private final ViewManager viewManager;

    @FXML private TableView<Athlete> athleteTable;

    @FXML private TableColumn<Athlete, Integer> serialColumn;
    @FXML private TableColumn<Athlete, String> nameColumn;
    @FXML private TableColumn<Athlete, String> surnameColumn;
    @FXML private TableColumn<Athlete, String> contactColumn;

    public AthleteManagementController(
            AthleteService athleteService,
            ViewManager viewManager) {

        this.athleteService = athleteService;
        this.viewManager = viewManager;
    }

    @FXML
    private void initialize() {
        setupTable();
        refreshTable();
    }

    private void setupTable() {

        serialColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getSerialNumber()));

        nameColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getName()));

        surnameColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getSurname()));

        contactColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getContact()));
    }

    private void refreshTable() {
        athleteTable.setItems(
                FXCollections.observableArrayList(
                        athleteService.getAllAthletes()
                )
        );
    }

    @FXML
    private void onRegister() {
        viewManager.navigateTo("athlete_registration.fxml");
    }

    @FXML
    private void onUpdate() {
        viewManager.navigateTo("change_athlete.fxml");
    }

    @FXML
    private void onPayment() {
        viewManager.navigateTo("payment.fxml");
    }

    @FXML
    private void onBack() {
        viewManager.navigateTo("main_menu.fxml");
    }
}