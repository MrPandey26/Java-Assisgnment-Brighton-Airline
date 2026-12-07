package com.brighton.components;

import com.brighton.model.RoutesCraft;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.Optional;

public final class RoutesDialog {
    private RoutesDialog() {
    }

    public static Optional<RoutesCraft> show(Window owner, RoutesCraft existing) {
        boolean editing = existing != null;

        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(editing ? "Edit Route" : "Add Route");
        stage.setResizable(false);

        Label title = new Label(editing ? "Edit Route " + existing.id() : "Add Route");
        title.setStyle("-fx-font-size:18px; -fx-font-weight:bold;");
        Label sub = new Label("Routes are the origin and destination pairs flights operate on.");
        sub.getStyleClass().add("muted");

        TextField id = input("e.g. R1");
        TextField origin = input("e.g. LHR");
        TextField destination = input("e.g. CDG");
        TextField distance = input("e.g. 344 km");
        TextField flights = input("e.g. BA100");

        if (editing) {
            id.setText(existing.id());
            id.setDisable(true);
            origin.setText(existing.origin());
            destination.setText(existing.destination());
            distance.setText(String.valueOf(existing.distance()));
            flights.setText(existing.statusOfFlight());
        }

        VBox originBox = Ui.field("Origin", origin);
        VBox destinationBox = Ui.field("Destination", destination);
        HBox.setHgrow(originBox, Priority.ALWAYS);
        HBox.setHgrow(destinationBox, Priority.ALWAYS);
        HBox originDestination = new HBox(12, originBox, destinationBox);

        RoutesCraft[] result = new RoutesCraft[1];

        Button cancel = Ui.outlineButton("Cancel");
        cancel.setOnAction(e -> stage.close());

        Button save = Ui.primaryButton(editing ? "Save changes" : "Add Route");
        save.setOnAction(e -> {
            result[0] = new RoutesCraft(
                    id.getText().trim().toUpperCase(),
                    origin.getText().trim().toUpperCase(),
                    destination.getText().trim().toUpperCase(),
                    distance.getText().trim(),
                    flights.getText().trim());
            stage.close();
        });

        HBox buttons = new HBox(8, cancel, save);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(16,
                new VBox(4, title, sub),
                Ui.field("Route ID", id),
                originDestination,
                Ui.field("Distance", distance),
                Ui.field("Flights", flights),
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