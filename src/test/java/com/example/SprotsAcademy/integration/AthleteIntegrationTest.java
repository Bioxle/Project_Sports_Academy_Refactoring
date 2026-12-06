package com.example.SprotsAcademy.integration;

import com.example.SprotsAcademy.model.Athlete;
import com.example.SprotsAcademy.repositories.excel.AthleteExcelRepository;
import com.example.SprotsAcademy.service.AthleteService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AthleteIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldRegisterAndRetrieveAthlete() {

        Path file = tempDir.resolve("athletes.xlsx");

        AthleteService service = new AthleteService(
                new AthleteExcelRepository(file)
        );

        Athlete athlete = service.registerAthlete(
                "John",
                "Smith",
                "A",
                LocalDate.of(2000, 5, 15),
                "0600000000",
                false,
                3
        );

        assertTrue(Files.exists(file));


        AthleteService newService = new AthleteService(
                new AthleteExcelRepository(file)
        );

        Athlete retrieved = newService.findBySerialNumber(
                athlete.getSerialNumber()
        );

        assertNotNull(retrieved);
        assertEquals("John", retrieved.getName());
        assertEquals("Smith", retrieved.getSurname());
        assertEquals(3, retrieved.getExperienceLevel());
        assertEquals(1, newService.getAllAthletes().size());
    }

    @Test
    void shouldUpdateAthleteInExcelFile() {

        Path file = tempDir.resolve("athletes.xlsx");

        AthleteService service = new AthleteService(
                new AthleteExcelRepository(file)
        );

        Athlete athlete = service.registerAthlete(
                "John", "Smith", "A",
                LocalDate.of(2000, 5, 15),
                "0600000000", false, 3
        );

        service.updateAthlete(
                athlete,
                "James", "Smith", "A",
                LocalDate.of(2000, 5, 15),
                "0611111111", true, 4
        );

        AthleteService newService = new AthleteService(
                new AthleteExcelRepository(file)
        );

        Athlete updated = newService.findBySerialNumber(
                athlete.getSerialNumber()
        );

        assertNotNull(updated);
        assertEquals("James", updated.getName());
        assertEquals(4, updated.getExperienceLevel());
        assertEquals(1, newService.getAllAthletes().size());
    }

    @Test
    void shouldDeleteAthleteFromExcelFile() {

        Path file = tempDir.resolve("athletes.xlsx");

        AthleteService service = new AthleteService(
                new AthleteExcelRepository(file)
        );

        Athlete athlete = service.registerAthlete(
                "John", "Smith", "A",
                LocalDate.of(2000, 5, 15),
                "0600000000", false, 3
        );

        assertTrue(service.deleteAthlete(athlete));

        AthleteService newService = new AthleteService(
                new AthleteExcelRepository(file)
        );

        assertTrue(newService.getAllAthletes().isEmpty());
    }
}