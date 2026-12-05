package com.example.SprotsAcademy.ui.util;

import com.example.SprotsAcademy.model.Athlete;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableColumn;

import java.time.LocalDate;

public final class AthleteTableConfigurer {

    private AthleteTableConfigurer() {
    }

    public static void configure(
            TableColumn<Athlete, String> nameColumn,
            TableColumn<Athlete, String> surnameColumn,
            TableColumn<Athlete, LocalDate> dobColumn,
            TableColumn<Athlete, String> contactColumn,
            TableColumn<Athlete, Boolean> professionalColumn,
            TableColumn<Athlete, Integer> experienceColumn) {

        nameColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getName()));

        surnameColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getSurname()));

        dobColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getDateOfBirth()));

        contactColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getContact()));

        professionalColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getProfessional()));

        experienceColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().getExperienceLevel()));
    }
}