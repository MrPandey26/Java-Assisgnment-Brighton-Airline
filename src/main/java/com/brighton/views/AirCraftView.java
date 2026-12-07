package com.brighton.views;

import com.brighton.components.AircraftDialog;
import com.brighton.components.Ui;
import com.brighton.model.Aircraft;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Optional;
import java.util.List;
import java.util.function.Function;

public class AirCraftView extends VBox {


    private final List<Aircraft> aircrafts = List.of(
            new Aircraft("A320", "Airbus A320", "In service", 180, "BA100, BA310"),
            new Aircraft("A321", "Airbus A321", "In service", 220, "BA415"),
            new Aircraft("B777", "Boeing 777", "In service", 350, "BA205, BA520"),
            new Aircraft("A319", "Airbus A319", "Maintenance", 180, "None"));

    private final FilteredList<Aircraft> visibleAircrafts =
            new FilteredList<>(FXCollections.observableArrayList(aircrafts));

    private final TextField searchField = new TextField();

    public AirCraftView() {
        super(20);
        setPadding(new Insets(28, 32, 28, 32));
        getChildren().addAll(header(), Kpis(), search(), table());
    }

    private Node header() {
        Label airCraftTitle = new Label("Aircraft");
        airCraftTitle.getStyleClass().add("h1");
        Label subHeading = new Label("Fleet used for flight assignments");
        subHeading.getStyleClass().add("muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addAircraftButton = Ui.primaryButton("+ Add aircraft");
        addAircraftButton.setOnAction(e -> openDialog(null));

        HBox row = new HBox(new VBox(4, airCraftTitle, subHeading), spacer, addAircraftButton);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }


    private void openDialog(Aircraft existing) {
        Optional<Aircraft> result = AircraftDialog.show(
                getScene().getWindow(),
                existing
        );
        result.ifPresent(updated -> {
            if (existing == null) {
                aircrafts.add(updated);
            } else {
                aircrafts.set(aircrafts.indexOf(existing), updated);
            }
        });
    }

    private Node Kpis() {
        long currentlyInService = aircrafts.stream().filter(a -> a.status().equals("In service")).count();
        long maintenance = aircrafts.stream().filter(a -> a.status().equals("Maintenance")).count();
        int totalSeats = aircrafts.stream().mapToInt(Aircraft::seats).sum();


        return new HBox(16,
                kpiCard("Fleet size", String.valueOf(aircrafts.size())),
                kpiCard("In service", String.valueOf(currentlyInService)),
                kpiCard("Maintenance", String.valueOf(maintenance)),
                kpiCard("Total seats", String.valueOf(totalSeats)));
    }

    private Node kpiCard(String label, String value) {
        Label l = new Label(label);
        l.getStyleClass().add("muted");
        Label n = new Label(value);
        n.getStyleClass().add("kpi-number");

        VBox card = Ui.card();
        card.getStyleClass().add("kpi-card");
        card.setSpacing(4);
        card.getChildren().addAll(l, n);

        card.setPrefWidth(10);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    ;

    private Node search() {
        searchField.setPromptText("Search aircraft or model...");
        searchField.getStyleClass().add("input");
        searchField.setPrefWidth(320);
        searchField.setMaxWidth(320);

        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            String airCraftSearch = newValue.toLowerCase().trim();
            visibleAircrafts.setPredicate(a ->
                    airCraftSearch.isEmpty() || (a.id() + " " + a.model()).toLowerCase().contains(airCraftSearch));
        });

        HBox row = new HBox(searchField);
        return row;
    }

    private Node table() {
        TableView<Aircraft> table = new TableView<>(visibleAircrafts);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(54);
        table.setPrefHeight(44 + 54 * aircrafts.size() + 2);
        table.setMinHeight(table.getPrefHeight());
        table.setPlaceholder(new Label("No aircraft found"));

        table.getColumns().addAll(
                textCol("ID", Aircraft::id, true),
                textCol("MODEL", Aircraft::model, false),
                statusCol(),
                textCol("SEAT CAPACITY", a -> String.valueOf(a.seats()), false),
                textCol("FLIGHTS TODAY", Aircraft::flightsToday, false),
                editCol());
        return table;
    }

    private TableColumn<Aircraft, String> textCol(String title, Function<Aircraft, String> value, boolean bold) {
        TableColumn<Aircraft, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(value.apply(c.getValue())));
        if (bold) col.setStyle("-fx-font-weight:bold;");
        return col;
    }

    private TableColumn<Aircraft, String> statusCol() {
        TableColumn<Aircraft, String> col = new TableColumn<>("STATUS");
        col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status()));
        col.setCellFactory(cc -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    return;
                }
                String color = status.equals("Maintenance") ? "amber" : "green";
                setGraphic(Ui.badge(status, color));
            }
        });
        return col;
    }

    private TableColumn<Aircraft, String> editCol() {
        TableColumn<Aircraft, String> col = new TableColumn<>("Actions");
        col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().id()));
        col.setCellFactory(cc -> new TableCell<>() {
            private final Button edit = Ui.outlineButton("Edit");

            @Override
            protected void updateItem(String id, boolean empty) {
                super.updateItem(id, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                edit.setOnAction(e -> openDialog(getTableView().getItems().get(getIndex())));
                setGraphic(edit);
            }
        });
        return col;
    }

}
