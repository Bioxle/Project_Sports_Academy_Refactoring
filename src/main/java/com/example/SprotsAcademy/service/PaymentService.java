package com.example.SprotsAcademy.service;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.Enrollment;
import com.example.SprotsAcademy.model.Payment;
import com.example.SprotsAcademy.repositories.PaymentRepository;

import java.time.LocalDate;
import java.util.List;

public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment registerPayment(
            Athlete athlete,
            double cost,
            double discountPercentage) {

        validatePayment(athlete, cost, discountPercentage);

        LocalDate date = LocalDate.now();

        Enrollment enrollment = new Enrollment(
                athlete.getSerialNumber(),
                athlete.getName(),
                date,
                cost,
                discountPercentage
        );

        Payment payment = new Payment(
                nextPaymentSerialNumber(),
                date,
                "Online Banking",
                enrollment,
                "Registration"
        );

        if (!paymentRepository.save(payment)) {
            throw new IllegalStateException(
                    "Could not save payment."
            );
        }

        return payment;
    }

    private void validatePayment(
            Athlete athlete,
            double cost,
            double discountPercentage) {

        if (athlete == null) {
            throw new IllegalArgumentException(
                    "Please select an athlete."
            );
        }

        if (!Double.isFinite(cost) || cost < 0) {
            throw new IllegalArgumentException(
                    "Registration cost must be a finite, non-negative number."
            );
        }

        if (!Double.isFinite(discountPercentage)
                || discountPercentage < 0
                || discountPercentage > 100) {

            throw new IllegalArgumentException(
                    "Discount percentage must be between 0 and 100."
            );
        }
    }

    private int nextPaymentSerialNumber() {

        int maxSerialNumber = paymentRepository.findAll()
                .stream()
                .mapToInt(Payment::getUniqueCode)
                .max()
                .orElse(0);

        return Math.incrementExact(maxSerialNumber);
    }
}