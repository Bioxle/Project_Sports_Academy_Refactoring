package com.example.SprotsAcademy.ui;

import com.example.SprotsAcademy.repositories.*;
import com.example.SprotsAcademy.repositories.excel.*;
import com.example.SprotsAcademy.service.*;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {

        // 1. Initialize repositories

        AthleteRepository athleteRepository = new AthleteExcelRepository();

        TrainingProgramRepository trainingProgramRepository = new TrainingProgramExcelRepository();

        SubscriptionRepository subscriptionRepository = new SubscriptionExcelRepository(
                        athleteRepository,
                        trainingProgramRepository
                );

        ReservationRepository reservationRepository = new ReservationExcelRepository(
                        athleteRepository,
                        trainingProgramRepository
                );

        // 2. Initialize services

        AthleteService athleteService = new AthleteService(athleteRepository);

        TrainingProgramService trainingProgramService = new TrainingProgramService(trainingProgramRepository);

        SubscriptionService subscriptionService = new SubscriptionService(subscriptionRepository);

        ReservationService reservationService = new ReservationService(reservationRepository);

        // 3. Initialize navigation

        ViewManager viewManager = new ViewManager(stage);

        // 4. Register dependencies

        ControllerFactory factory = new ControllerFactory();

        factory.register(AthleteService.class, athleteService);

        factory.register(
                TrainingProgramService.class,
                trainingProgramService
        );

        factory.register(
                SubscriptionService.class,
                subscriptionService
        );

        factory.register(
                ReservationService.class,
                reservationService
        );

        factory.register(ViewManager.class, viewManager);

        // 5. Configure navigation

        viewManager.setControllerFactory(factory);

        stage.setTitle("Sports Academy Management");

        viewManager.navigateTo("foundation.fxml");
    }

    public static void main(String[] args) {
        launch(args);
    }
}