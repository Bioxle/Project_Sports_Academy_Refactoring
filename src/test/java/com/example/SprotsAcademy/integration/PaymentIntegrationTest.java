package com.example.SprotsAcademy.integration;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.Payment;
import com.example.SprotsAcademy.repositories.excel.*;
import com.example.SprotsAcademy.service.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PaymentIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldRegisterAndRetrievePayment() {

        AthleteService athleteService = new AthleteService(
                new AthleteExcelRepository(
                        tempDir.resolve("athletes.xlsx")
                )
        );

        Athlete athlete = athleteService.registerAthlete(
                "John", "Smith", "A",
                LocalDate.of(2000, 5, 15),
                "0600000000", false, 3
        );

        Path paymentFile = tempDir.resolve("payments.xlsx");

        PaymentService paymentService = new PaymentService(
                new PaymentExcelRepository(paymentFile)
        );

        Payment payment = paymentService.registerPayment(
                athlete,
                300.0,
                10.0
        );

        PaymentService newService = new PaymentService(
                new PaymentExcelRepository(paymentFile)
        );

        var payments = newService.getAllPayments();

        assertEquals(1, payments.size());

        assertEquals(
                payment.getUniqueCode(),
                payments.get(0).getUniqueCode()
        );
    }
}