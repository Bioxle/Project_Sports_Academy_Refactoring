module com.example.SprotsAcademy {

    requires javafx.controls;
    requires javafx.fxml;
    requires org.apache.poi.poi;
    requires org.apache.poi.ooxml;
    requires java.desktop;
    requires commons.math3;

    exports com.example.SprotsAcademy.model;
    exports com.example.SprotsAcademy.ui;

    opens com.example.SprotsAcademy.model to javafx.fxml;

    opens com.example.SprotsAcademy.ui.controller
            to javafx.fxml;
    opens com.example.SprotsAcademy.ui.util to javafx.fxml;
}