package com.example.SprotsAcademy.service;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.model.Enrollment;
import com.example.SprotsAcademy.model.Payment;
import com.example.SprotsAcademy.repositories.PaymentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    private PaymentRepository repository;
    private PaymentService service;
    private Athlete athlete;

    @BeforeEach
    void setUp() {

        repository = mock(PaymentRepository.class);
        service = new PaymentService(repository);

        athlete = new Athlete(
                7,
                "John",
                "Doe",
                "Male",
                LocalDate.of(2000, 1, 1),
                "0600000000",
                false,
                3
        );
    }

    @Test
    void registerPayment_validInput_savesPayment() {

        when(repository.findAll()).thenReturn(List.of());
        when(repository.save(any(Payment.class)))
                .thenReturn(true);

        Payment payment = service.registerPayment(
                athlete, 500, 20
        );

        assertNotNull(payment);
        assertEquals(1, payment.getUniqueCode());
        assertEquals(400.0, payment.getTotalCost(), 0.001);
        assertEquals("Online Banking", payment.getPaymentMethod());
        assertEquals("Registration",
                payment.getSubscriptionOrRegistration());

        assertEquals(7, payment.getEnrollment().getUniqueCode());

        verify(repository).save(payment);
    }

    @Test
    void registerPayment_noDiscount_returnsOriginalCost() {

        when(repository.findAll()).thenReturn(List.of());
        when(repository.save(any(Payment.class)))
                .thenReturn(true);

        Payment payment = service.registerPayment(
                athlete, 500, 0
        );

        assertEquals(500.0, payment.getTotalCost(), 0.001);
    }

    @Test
    void registerPayment_fullDiscount_returnsZero() {

        when(repository.findAll()).thenReturn(List.of());
        when(repository.save(any(Payment.class)))
                .thenReturn(true);

        Payment payment = service.registerPayment(
                athlete, 500, 100
        );

        assertEquals(0.0, payment.getTotalCost(), 0.001);
    }

    @Test
    void registerPayment_nullAthlete_throwsException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPayment(null, 500, 20)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void registerPayment_negativeCost_throwsException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPayment(athlete, -500, 20)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void registerPayment_negativeDiscount_throwsException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPayment(athlete, 500, -10)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void registerPayment_discountAbove100_throwsException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPayment(athlete, 500, 110)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void registerPayment_nonFiniteCost_throwsException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPayment(
                        athlete, Double.NaN, 20
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPayment(
                        athlete, Double.POSITIVE_INFINITY, 20
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void registerPayment_nonFiniteDiscount_throwsException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerPayment(
                        athlete, 500, Double.NaN
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void registerPayment_existingPayments_generatesNextId() {

        LocalDate date = LocalDate.now();

        Enrollment enrollment = new Enrollment(
                7, "John", date, 500, 20
        );

        Payment existingPayment1 = new Payment(
                3, date, "Online Banking",
                enrollment, "Registration"
        );

        Payment existingPayment2 = new Payment(
                8, date, "Online Banking",
                enrollment, "Registration"
        );

        when(repository.findAll()).thenReturn(
                List.of(existingPayment1, existingPayment2)
        );

        when(repository.save(any(Payment.class)))
                .thenReturn(true);

        Payment newPayment = service.registerPayment(
                athlete, 300, 10
        );

        assertEquals(9, newPayment.getUniqueCode());

        verify(repository).save(newPayment);
    }

    @Test
    void registerPayment_saveFails_throwsException() {

        when(repository.findAll()).thenReturn(List.of());

        when(repository.save(any(Payment.class)))
                .thenReturn(false);

        assertThrows(
                IllegalStateException.class,
                () -> service.registerPayment(athlete, 500, 20)
        );

        verify(repository).save(any(Payment.class));
    }

    @Test
    void getAllPayments_returnsRepositoryPayments() {

        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllPayments().isEmpty());

        verify(repository).findAll();
    }
}