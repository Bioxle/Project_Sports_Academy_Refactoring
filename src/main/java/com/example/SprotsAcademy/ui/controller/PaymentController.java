package com.example.SprotsAcademy.ui.controller;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.Payment;
import com.example.SprotsAcademy.service.AthleteService;
import com.example.SprotsAcademy.service.PaymentService;
import com.example.SprotsAcademy.ui.ViewManager;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class PaymentController {

    private final AthleteService athleteService;
    private final PaymentService paymentService;
    private final ViewManager viewManager;

    @FXML private TableView<Athlete> athleteTable;

    @FXML private TableColumn<Athlete, String> nameColumn;
    @FXML private TableColumn<Athlete, String> surnameColumn;
    @FXML private TableColumn<Athlete, LocalDate> dobColumn;
    @FXML private TableColumn<Athlete, String> contactColumn;
    @FXML private TableColumn<Athlete, Boolean> professionalColumn;
    @FXML private TableColumn<Athlete, Integer> experienceColumn;

    @FXML private TextField registrationCostField;
    @FXML private TextField discountField;
    @FXML private TextArea resultArea;

    public PaymentController(
            AthleteService athleteService,
            PaymentService paymentService,
            ViewManager viewManager) {

        this.athleteService = athleteService;
        this.paymentService = paymentService;
        this.viewManager = viewManager;
    }

    @FXML
    private void initialize() {
        setupTable();
        refreshTable();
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

    @FXML
    private void onEnroll() {

        Athlete selectedAthlete =
                athleteTable.getSelectionModel().getSelectedItem();

        if (selectedAthlete == null) {
            showError("Please select an athlete to enroll.");
            return;
        }

        try {
            double cost = Double.parseDouble(
                    registrationCostField.getText().trim()
            );

            double discount = Double.parseDouble(
                    discountField.getText().trim()
            );

            Payment payment = paymentService.registerPayment(
                    selectedAthlete,
                    cost,
                    discount
            );

            showReceipt(
                    selectedAthlete,
                    payment,
                    cost,
                    discount
            );

            registrationCostField.clear();
            discountField.clear();
            athleteTable.getSelectionModel().clearSelection();

        } catch (NumberFormatException e) {

            showError(
                    "Please enter valid numbers for cost and discount."
            );

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (RuntimeException e) {

            showError("Payment failed: " + e.getMessage());
        }
    }

    private void showReceipt(
            Athlete athlete,
            Payment payment,
            double cost,
            double discount) {

        String receipt = String.format(
                """
                Enrollment Details
                ------------------------------
                Athlete: %s %s
                Athlete ID: %d
    
                Registration Cost: $%.2f
                Discount: %.2f%%
    
                Payment Details
                ------------------------------
                Payment ID: %d
                Payment Date: %s
                Payment Method: %s
                Payment Type: %s
    
                Total Payment Amount: $%.2f
    
                Payment recorded successfully!
                """,
                athlete.getName(),
                athlete.getSurname(),
                athlete.getSerialNumber(),
                cost,
                discount,
                payment.getUniqueCode(),
                payment.getDate(),
                payment.getPaymentMethod(),
                payment.getSubscriptionOrRegistration(),
                payment.getTotalCost()
        );

        resultArea.setText(receipt);

        resultArea.getStyleClass().removeAll(
                "success-result", "error-result"
        );

        resultArea.getStyleClass().add("success-result");
    }

    private void showError(String message) {

        resultArea.setText(message);

        resultArea.getStyleClass().removeAll(
                "success-result", "error-result"
        );

        resultArea.getStyleClass().add("error-result");
    }

    @FXML
    private void onBack() {
        viewManager.navigateTo("athlete_management.fxml");
    }
}