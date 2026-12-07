package com.brighton.components;

import com.brighton.model.Airports;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.Optional;

public final class AirportDialog {
    private AirportDialog() {

    }

    public static Optional<Airports> show(Window owner, Airports existing) {
        boolean editing = existing != null;

        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(editing ? "Edit Airport" : "Add Airport");
        stage.setResizable(false);

        Label title = new Label(editing ? "Edit Airport " + existing.id() : "Add Airport");
        title.setStyle("-fx-font-size:18px; -fx-font-weight:bold;");
        Label sub = new Label("Airports are used by routes and airport slots.");
        sub.getStyleClass().add("muted");

        TextField code = input("e.g. LHR");
        TextField name = input("e.g. London Heathrow");
        TextField city = input("e.g. London");
        TextField country = input("e.g. United Kingdom");
        CheckBox home = new CheckBox("This is our home hub");

        if (editing) {
            code.setText(existing.id());
            code.setDisable(true);
            name.setText(existing.airportName());
            city.setText(existing.city());
            country.setText(existing.country());
            home.setSelected(existing.home());
        }

        VBox cityBox = Ui.field("City", city);
        VBox countryBox = Ui.field("Country", country);
        HBox.setHgrow(cityBox, Priority.ALWAYS);
        HBox.setHgrow(countryBox, Priority.ALWAYS);
        HBox cityCountry = new HBox(12, cityBox, countryBox);

        Airports[] result = new Airports[1];

        Button cancel = Ui.outlineButton("Cancel");
        cancel.setOnAction(e -> stage.close());

        Button save = Ui.primaryButton(editing ? "Save Changes" : "Add Airport");

        HBox buttons = new HBox(8, cancel, save);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(16,
                new VBox(4, title, sub),
                Ui.field("Airport Code", code),
                Ui.field("Airport Name", name),
                cityCountry,
                home,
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

    private static void fail(Label error, TextField field, String message) {
        field.getStyleClass().add("input-error");
        error.setText(message);
        error.setVisible(true);
        error.setManaged(true);
        field.requestFocus();
    }
}