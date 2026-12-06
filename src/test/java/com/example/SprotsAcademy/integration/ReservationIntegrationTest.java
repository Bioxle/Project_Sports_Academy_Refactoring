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

class ReservationIntegrationTest {

    @TempDir
    Path tempDir;

    private AthleteExcelRepository athleteRepository;
    private TrainingProgramExcelRepository programRepository;

    private ReservationService reservationService;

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
                1, "Football", 1, "Coach",
                2, false, "A", 60, "Monday"
        );

        assertTrue(programRepository.save(program));

        reservationService = reopenService();
    }

    private ReservationService reopenService() {

        return new ReservationService(
                new ReservationExcelRepository(
                        tempDir.resolve("reservations.xlsx"),
                        athleteRepository,
                        programRepository
                )
        );
    }

    @Test
    void shouldCreateAndRetrieveReservation() {

        reservationService.createReservation(
                athlete,
                program,
                LocalDate.of(2027, 1, 4)
        );

        assertEquals(
                1,
                reopenService().getAllReservations().size()
        );
    }

    @Test
    void shouldCancelReservation() {

        TrainingProgramReservation reservation =
                reservationService.createReservation(
                        athlete,
                        program,
                        LocalDate.of(2027, 1, 4)
                );

        reservationService.cancelReservation(reservation);

        assertTrue(
                reopenService().getAllReservations().isEmpty()
        );
    }

    @Test
    void shouldRejectAthleteWithInsufficientExperience() {

        program.setMinimumExp(5);

        assertTrue(programRepository.save(program));

        assertThrows(
                IllegalArgumentException.class,
                () -> reservationService.createReservation(
                        athlete,
                        program,
                        LocalDate.of(2027, 1, 4)
                )
        );

        assertTrue(
                reopenService().getAllReservations().isEmpty()
        );
    }
}