package com.brighton.views;

import com.brighton.components.AirportDialog;
import com.brighton.components.Ui;
import com.brighton.model.AirportSlot;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Optional;
import java.util.function.Function;

public class AirportSlotView extends VBox {

    private final ObservableList<AirportSlot> airSlotView = FXCollections.observableArrayList(
            new AirportSlot("S1", "Departure", "08:00", "08:15", "BA100", "Allocated"),
            new AirportSlot("S2", "Departure", "08:30", "08:45", "BA205", "Allocated"),
            new AirportSlot("S3", "Departure", "09:00", "09:15", "BA415", "Allocated"),
            new AirportSlot("S4", "Departure", "09:30", "09:45", "None", "Free"),
            new AirportSlot("S5", "Arrival", "14:45", "15:00", "BA520", "Allocated"));
    private final FilteredList<AirportSlot> visibleAirportSlots = new FilteredList<>(airSlotView);
    private final TextField searchField = new TextField();


    public AirportSlotView() {
        super(20);
        setPadding(new Insets(28, 32, 28, 32));
        getChildren().addAll(header(), kpis(), search(), table());
    }

    private Node header() {
        Label airportSlotTitle = new Label("Airport Slots");
        airportSlotTitle.getStyleClass().add("h1");
        Label subHeading = new Label("Each slot fits one arrival or departure");
        subHeading.getStyleClass().add("muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addAircraftButton = Ui.primaryButton("+ Add slot");
        // addAircraftButton.setOnAction(e -> openDialog(null));

        HBox row = new HBox(new VBox(4, airportSlotTitle, subHeading), spacer, addAircraftButton);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private Node kpis() {
        long totalDeparture = airSlotView.stream().filter(s -> s.slotType().equals("Departure")).count();
        long usedDeparture = airSlotView.stream()
                .filter(s -> s.slotType().equals("Departure") && s.status().equals("Allocated")).count();
        long totalArrival = airSlotView.stream().filter(s -> s.slotType().equals("Arrival")).count();
        long usedArrival = airSlotView.stream()
                .filter(s -> s.slotType().equals("Arrival") && s.status().equals("Allocated")).count();

        long free = airSlotView.stream().filter(s -> s.status().equals("Free")).count();


        long doubleBookings = airSlotView.stream()
                .filter(s -> s.status().equals("Allocated"))
                .filter(s -> airSlotView.stream().filter(o ->
                        o.status().equals("Allocated")
                                && o.flight().equals(s.flight())
                                && o.slotType().equals(s.slotType())).count() > 1)
                .count();

        return new HBox(16,
                kpiCard("Departure slots used", usedDeparture + " / " + totalDeparture,
                        "Allocated departure windows", "dark", false),
                kpiCard("Arrival slots used", usedArrival + " / " + totalArrival,
                        "Allocated arrival windows", "blue", false),
                kpiCard("Free slots", String.valueOf(free),
                        free == 1 ? "1 slot ready to allocate" : free + " slots ready to allocate", "green", false),
                kpiCard("Double bookings", String.valueOf(doubleBookings),
                        doubleBookings > 0 ? "Conflicting flight allocation" : "No scheduling conflicts",
                        doubleBookings > 0 ? "red" : "muted", doubleBookings > 0));

    }


    private Node kpiCard(String label, String value, String subtitle, String dotColor, boolean red) {
        Label labelCard = new Label(label);
        labelCard.getStyleClass().add("kpi-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Region dot = new Region();
        dot.getStyleClass().addAll("kpi-dot", "kpi-dot-" + dotColor);

        HBox topRow = new HBox(8, labelCard, spacer, dot);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label valueCard = new Label(value);
        valueCard.getStyleClass().add("kpi-number");
        if (red) valueCard.getStyleClass().add("kpi-red");

        Label subCard = new Label(subtitle);
        subCard.getStyleClass().add("kpi-sub");
        if (red) subCard.getStyleClass().add("kpi-red");

        VBox card = Ui.card();
        card.getStyleClass().add("kpi-card");
        if (red) card.getStyleClass().add("kpi-card-alert");
        card.setSpacing(6);
        card.getChildren().addAll(topRow, valueCard, subCard);

        card.setPrefWidth(10);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }


    private Node search() {
        searchField.setPromptText("Search slot, flight or status...");
        searchField.getStyleClass().add("input");
        searchField.setPrefWidth(320);
        searchField.setMaxWidth(320);

        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            String result = newValue.toLowerCase().trim();
            visibleAirportSlots.setPredicate(s -> result.isEmpty()
                    || (s.id() + " " + s.slotType() + " " + s.flight() + " " + s.status())
                    .toLowerCase().contains(result));
        });

        return new HBox(searchField);
    }

    private Node table() {
        TableView<AirportSlot> table = new TableView<>(visibleAirportSlots);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(54);

        var height = Bindings.max(150, Bindings.size(visibleAirportSlots).multiply(54).add(46));
        table.prefHeightProperty().bind(height);
        table.minHeightProperty().bind(height);

        table.setPlaceholder(new Label("No slots found"));

        table.getColumns().addAll(
                textCol("ID", AirportSlot::id, false),
                slotTypeCol(),
                textCol("START DATE", AirportSlot::startDate, false),
                textCol("END DATE", AirportSlot::endDate, false),
                flightCol(),
                statusCol(),
                actionCol());
        return table;
    }

    private TableColumn<AirportSlot, String> textCol(String title, Function<AirportSlot, String> value, boolean bold) {
        TableColumn<AirportSlot, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(value.apply(c.getValue())));
        if (bold) col.setStyle("-fx-font-weight:bold;");
        return col;
    }


    private TableColumn<AirportSlot, String> slotTypeCol() {
        TableColumn<AirportSlot, String> col = new TableColumn<>("SLOT TYPE");
        col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().slotType()));
        col.setCellFactory(cc -> new TableCell<>() {
            @Override
            protected void updateItem(String type, boolean empty) {
                super.updateItem(type, empty);
                if (empty || type == null) {
                    setGraphic(null);
                    return;
                }
                setGraphic(Ui.badge(type, type.equals("Arrival") ? "blue" : "grey"));
            }
        });
        return col;
    }

    private TableColumn<AirportSlot, String> flightCol() {
        TableColumn<AirportSlot, String> col = new TableColumn<>("FLIGHT");
        col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().flight()));
        col.setCellFactory(cc -> new TableCell<>() {
            @Override
            protected void updateItem(String flight, boolean empty) {
                super.updateItem(flight, empty);
                if (empty || flight == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label l = new Label(flight);
                if (flight.equals("None")) {
                    l.getStyleClass().add("muted");
                } else {
                    l.setStyle("-fx-font-weight:bold;");
                }
                setText(null);
                setGraphic(l);
            }
        });
        return col;
    }

    private TableColumn<AirportSlot, String> statusCol() {
        TableColumn<AirportSlot, String> col = new TableColumn<>("STATUS");
        col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status()));
        col.setCellFactory(cc -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    return;
                }
                setGraphic(Ui.badge(status, status.equals("Free") ? "green" : "dark"));
            }
        });
        return col;
    }

    private TableColumn<AirportSlot, String> actionCol() {
        TableColumn<AirportSlot, String> col = new TableColumn<>("");
        col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status()));
        col.setCellFactory(cc -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    return;
                }
                Button b = Ui.outlineButton(status.equals("Free") ? "Allocate" : "Edit");
                b.setOnAction(e -> {
                    AirportSlot slot = getTableView().getItems().get(getIndex());
                    System.out.println("Action on " + slot.id());
                });
                setGraphic(b);
            }
        });
        return col;
    }
}
