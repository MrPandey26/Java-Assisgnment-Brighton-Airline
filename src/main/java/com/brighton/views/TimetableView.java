package com.brighton.views;

import com.brighton.components.Ui;
import com.brighton.model.Flight;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.function.Function;

public class TimetableView extends VBox {
    private final List<Flight> flights = List.of(
            new Flight("BA100", "LHR", "CDG", "08:00", "10:20", "A320", "Departed"),
            new Flight("BA205", "LHR", "MAD", "08:30", "11:15", "B777", "Scheduled"),
            new Flight("BA310", "CDG", "BEG", "10:15", "11:45", "A320", "Conflict"),
            new Flight("BA415", "LHR", "AMS", "09:00", "10:20", "A321", "Scheduled"),
            new Flight("BA520", "MAD", "LHR", "12:00", "14:45", "B777", "Scheduled"));

    // FIX 1 + 2: the missing fields
    private final FilteredList<Flight> visibleFlights =
            new FilteredList<>(FXCollections.observableArrayList(flights));

    private final TextField searchField = new TextField();
    private final ComboBox<String> flightStatus = new ComboBox<>(
            FXCollections.observableArrayList("All statuses", "Scheduled", "Departed", "Conflict"));

    public TimetableView() {
        super(20);
        setPadding(new Insets(28, 32, 28, 32));
        getChildren().addAll(header(), kpis(), filters(), table());   // table() added
    }

    private Node header() {
        Label title = new Label("Flight timetable");
        title.getStyleClass().add("h1");
        Label subHeading = new Label("Monday 16 November · create, search and modify flights");
        subHeading.getStyleClass().add("muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonsHeader = new HBox(8, Ui.outlineButton("Export"), Ui.primaryButton("+ New flight"));
        buttonsHeader.setAlignment(Pos.CENTER);

        HBox row = new HBox(new VBox(4, title, subHeading), spacer, buttonsHeader);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Node kpis() {
        long departed = flights.stream().filter(f -> f.status().equals("Departed")).count();
        long conflicts = flights.stream().filter(f -> f.status().equals("Conflict")).count();
        long aircraftInUse = flights.stream().map(Flight::aircraft).distinct().count();

        return new HBox(16,
                kpiCard("Flights today", String.valueOf(flights.size()), false),
                kpiCard("Departed", String.valueOf(departed), false),
                kpiCard("Conflicts", String.valueOf(conflicts), conflicts > 0),
                kpiCard("Aircraft in use", aircraftInUse + " / 4", false));
    }

    private Node kpiCard(String label, String value, boolean red) {
        Label l = new Label(label);
        l.getStyleClass().add("muted");
        Label n = new Label(value);
        n.getStyleClass().add("kpi-number");
        if (red) n.getStyleClass().add("kpi-red");

        VBox card = Ui.card();
        card.getStyleClass().add("kpi-card");
        card.setSpacing(4);
        card.getChildren().addAll(l, n);

        card.setPrefWidth(10);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private Node filters() {
        searchField.setPromptText("Search flight, airport or aircraft...");
        searchField.getStyleClass().add("input");
        searchField.setPrefWidth(320);

        flightStatus.setValue("All statuses");
        flightStatus.getStyleClass().add("input");
        flightStatus.setPrefWidth(150);

        searchField.textProperty().addListener((obs, oldV, newV) -> applyFilter());
        flightStatus.valueProperty().addListener((obs, oldV, newV) -> applyFilter());

        return new HBox(12, searchField, flightStatus);
    }

    // FIX 3: setPredicate is now INSIDE the method
    private void applyFilter() {
        String filterText = searchField.getText().toLowerCase().trim();
        String flightStatusOfFlight = flightStatus.getValue();

        visibleFlights.setPredicate(f -> {
            String text = (f.number() + " " + f.origin() + " " + f.destination() + " " + f.aircraft()).toLowerCase();
            boolean matchesText = filterText.isEmpty() || text.contains(filterText);
            boolean matchesStatus = flightStatusOfFlight == null
                    || flightStatusOfFlight.equals("All statuses")
                    || f.status().equals(flightStatusOfFlight);
            return matchesText && matchesStatus;
        });
    }

    private Node table() {
        TableView<Flight> timeTableFlights = new TableView<>(visibleFlights);
        timeTableFlights.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        timeTableFlights.setFixedCellSize(54);
        timeTableFlights.setPrefHeight(44 + 54 * flights.size() + 2);
        timeTableFlights.setMinHeight(timeTableFlights.getPrefHeight());
        timeTableFlights.setPlaceholder(new Label("No flights found"));

        timeTableFlights.getColumns().addAll(
                textCol("FLIGHT", Flight::number, true),
                textCol("ROUTE", f -> f.origin() + " → " + f.destination(), false),
                textCol("DEPARTURE", Flight::departure, false),
                textCol("ARRIVAL", Flight::arrival, false),
                textCol("AIRCRAFT", Flight::aircraft, false),
                statusCol(),
                editCol());

        timeTableFlights.setRowFactory(tableRow -> new TableRow<>() {
            @Override
            protected void updateItem(Flight f, boolean empty) {
                super.updateItem(f, empty);
                getStyleClass().remove("row-conflict");
                if (!empty && f != null && f.status().equals("Conflict")) {
                    getStyleClass().add("row-conflict");
                }
            }
        });
        return timeTableFlights;
    }


    private TableColumn<Flight, String> textCol(String title, Function<Flight, String> value, boolean bold) {
        TableColumn<Flight, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(value.apply(c.getValue())));
        if (bold) col.setStyle("-fx-font-weight:bold;");
        return col;
    }

    private TableColumn<Flight, String> statusCol() {
        TableColumn<Flight, String> col = new TableColumn<>("STATUS");
        col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status()));
        col.setCellFactory(cc -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    return;
                }
                String color = switch (status) {
                    case "Scheduled" -> "green";
                    case "Conflict" -> "red";
                    case "Departed" -> "dark";
                    default -> "blue";
                };
                setGraphic(Ui.badge(status, color));
            }
        });
        return col;
    }

    private TableColumn<Flight, String> editCol() {
        TableColumn<Flight, String> col = new TableColumn<>("");
        col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().number()));
        col.setCellFactory(cc -> new TableCell<>() {
            private final Button edit = Ui.outlineButton("Edit");

            @Override
            protected void updateItem(String number, boolean empty) {
                super.updateItem(number, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                edit.setOnAction(e -> System.out.println("Edit " + number));
                setGraphic(edit);
            }
        });
        return col;
    }
}