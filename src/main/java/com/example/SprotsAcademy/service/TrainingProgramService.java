package com.example.SprotsAcademy.service;

import com.example.SprotsAcademy.model.TrainingProgram;
import com.example.SprotsAcademy.repositories.TrainingProgramRepository;

import java.util.List;

public class TrainingProgramService {

    private final TrainingProgramRepository repository;

    public TrainingProgramService(
            TrainingProgramRepository repository) {
        this.repository = repository;
    }

    public List<TrainingProgram> getAllTrainingPrograms() {
        return repository.findAll();
    }
}