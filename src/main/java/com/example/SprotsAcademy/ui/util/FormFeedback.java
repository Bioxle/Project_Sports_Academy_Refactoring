package com.example.SprotsAcademy.ui.util;

import javafx.scene.control.Label;

public final class FormFeedback {

    private FormFeedback() {
    }

    public static void show(
            Label label,
            String message,
            boolean success) {

        label.setText(message);

        label.getStyleClass().removeAll(
                "success-message",
                "error-message"
        );

        label.getStyleClass().add(
                success ? "success-message" : "error-message"
        );
    }
}