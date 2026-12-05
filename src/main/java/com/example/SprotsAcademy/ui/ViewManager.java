package com.example.SprotsAcademy.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;
import java.net.URL;

public class ViewManager {

    private final Stage stage;
    private Callback<Class<?>, Object> controllerFactory;

    public ViewManager(Stage stage) {
        this.stage = stage;
    }

    public void setControllerFactory(
            Callback<Class<?>, Object> controllerFactory) {
        this.controllerFactory = controllerFactory;
    }

    public void navigateTo(String fxmlFile) {
        String path = "/com/example/SprotsAcademy/ui/" + fxmlFile;

        URL resource = getClass().getResource(path);

        if (resource == null) {
            throw new IllegalArgumentException(
                    "FXML file not found: " + path
            );
        }

        try {
            FXMLLoader loader = new FXMLLoader(resource);
            loader.setControllerFactory(controllerFactory);

            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Cannot load view: " + fxmlFile, e
            );
        }
    }
}