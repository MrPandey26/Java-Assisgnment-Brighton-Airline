package com.brighton.components;

import com.brighton.model.Aircraft;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.Optional;

public final class AircraftDialog {
    private AircraftDialog() {
    }

    public static Optional<Aircraft> show(Window owner, Aircraft existing) {
        boolean editing = existing != null;

        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(editing ? "Edit aircraft" : "Add aircraft");
        stage.setResizable(false);

        Label title = new Label(editing ? "Edit aircraft " + existing.id() : "Add aircraft");
        title.setStyle("-fx-font-size:18px; -fx-font-weight:bold;");
        Label sub = new Label("Aircraft are assigned to flights in the timetable.");
        sub.getStyleClass().add("muted");

        TextField id = input("e.g. A320");
        TextField model = input("e.g. Airbus A320");
        TextField seats = input("e.g. 180");
        TextField flightsToday = input("e.g. BA100, BA310");

        ComboBox<String> status = new ComboBox<>(
                FXCollections.observableArrayList("In service", "Maintenance"));
        status.setValue("In service");
        status.setMaxWidth(Double.MAX_VALUE);
        status.getStyleClass().add("input");

        if (editing) {
            id.setText(existing.id());
            id.setDisable(true);
            model.setText(existing.model());
            status.setValue(existing.status());
            seats.setText(String.valueOf(existing.seats()));
            flightsToday.setText(existing.flightsToday());
        }

        VBox seatsBox = Ui.field("Seat capacity", seats);
        VBox statusBox = Ui.field("Status", status);
        HBox.setHgrow(seatsBox, Priority.ALWAYS);
        HBox.setHgrow(statusBox, Priority.ALWAYS);
        HBox statusSeats = new HBox(12, statusBox, seatsBox);

        Aircraft[] result = new Aircraft[1];

        Button cancel = Ui.outlineButton("Cancel");
        cancel.setOnAction(e -> stage.close());

        Button save = Ui.primaryButton(editing ? "Save changes" : "Add aircraft");
        save.setOnAction(e -> {
            int seatCount;
            try {
                seatCount = Integer.parseInt(seats.getText().trim());
            } catch (NumberFormatException ex) {
                seatCount = 0;
            }
            String flights = flightsToday.getText().trim();
            result[0] = new Aircraft(
                    id.getText().trim().toUpperCase(),
                    model.getText().trim(),
                    status.getValue(),
                    seatCount,
                    flights.isEmpty() ? "None" : flights);
            stage.close();
        });

        HBox buttons = new HBox(8, cancel, save);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(16,
                new VBox(4, title, sub),
                Ui.field("Aircraft id", id),
                Ui.field("Model", model),
                statusSeats,
                Ui.field("Flights today", flightsToday),
                buttons);
        root.setPadding(new Insets(24));
        root.setPrefWidth(480);
        root.setStyle("-fx-background-color:white;");

        Scene scene = new Scene(root);
        if (owner != null && owner.getScene() != null) {
            scene.getStylesheets().addAll(owner.getScene().getStylesheets());
        }
        stage.setScene(scene);
        stage.showAndWait();

        return Optional.ofNullable(result[0]);
    }

    private static TextField input(String prompt) {
        TextField t = new TextField();
        t.setPromptText(prompt);
        t.getStyleClass().add("input");
        return t;
    }
}