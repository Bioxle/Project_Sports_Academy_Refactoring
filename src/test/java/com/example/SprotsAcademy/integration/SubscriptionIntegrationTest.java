package com.example.SprotsAcademy.integration;

import com.example.SprotsAcademy.model.*;
import com.example.SprotsAcademy.repositories.excel.*;
import com.example.SprotsAcademy.service.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SubscriptionIntegrationTest {

    @TempDir
    Path tempDir;

    private AthleteExcelRepository athleteRepository;
    private TrainingProgramExcelRepository programRepository;

    private SubscriptionService subscriptionService;

    private Athlete athlete;
    private TrainingProgram program;

    @BeforeEach
    void setUp() {

        athleteRepository = new AthleteExcelRepository(
                tempDir.resolve("athletes.xlsx")
        );

        programRepository = new TrainingProgramExcelRepository(
                tempDir.resolve("programs.xlsx")
        );

        AthleteService athleteService =
                new AthleteService(athleteRepository);

        athlete = athleteService.registerAthlete(
                "John", "Smith", "A",
                LocalDate.of(2000, 5, 15),
                "0600000000", false, 3
        );

        program = new TrainingProgram(
                1,
                "Football",
                1,
                "Coach",
                2,
                false,
                "A",
                60,
                "Monday"
        );

        assertTrue(programRepository.save(program));

        subscriptionService = reopenService();
    }

    private SubscriptionService reopenService() {

        return new SubscriptionService(
                new SubscriptionExcelRepository(
                        tempDir.resolve("subscriptions.xlsx"),
                        athleteRepository,
                        programRepository
                )
        );
    }

    @Test
    void shouldCreateAndRetrieveSubscription() {

        Subscription subscription =
                subscriptionService.createSubscription(
                        athlete,
                        program,
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2027, 1, 1),
                        300.0,
                        10.0
                );

        SubscriptionService newService = reopenService();

        var subscriptions = newService.getAllSubscriptions();

        assertEquals(1, subscriptions.size());

        assertEquals(
                subscription.getSerialNumber(),
                subscriptions.get(0).getSerialNumber()
        );
    }

    @Test
    void shouldCancelSubscription() {

        Subscription subscription =
                subscriptionService.createSubscription(
                        athlete,
                        program,
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2027, 1, 1),
                        300.0,
                        0.0
                );

        subscriptionService.cancelSubscription(subscription);

        assertTrue(
                reopenService().getAllSubscriptions().isEmpty()
        );
    }

    @Test
    void shouldNotPersistInvalidSubscription() {

        assertThrows(
                IllegalArgumentException.class,
                () -> subscriptionService.createSubscription(
                        athlete,
                        program,
                        LocalDate.of(2027, 1, 1),
                        LocalDate.of(2026, 12, 1),
                        300.0,
                        0.0
                )
        );

        assertTrue(
                reopenService().getAllSubscriptions().isEmpty()
        );
    }
}