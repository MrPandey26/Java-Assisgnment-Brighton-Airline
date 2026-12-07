package com.brighton.views;

import com.brighton.components.AirportDialog;
import com.brighton.components.Ui;
import com.brighton.model.Airports;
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

public class AirportsView extends VBox {
    private final ObservableList<Airports> airports = FXCollections.observableArrayList(
            new Airports("LHR", "London Heathrow", "London", "United Kingdom", true),
            new Airports("CDG", "Charles de Gaulle", "Paris", "France", false),
            new Airports("MAD", "Adolfo Suárez Madrid–Barajas", "Madrid", "Spain", false),
            new Airports("AMS", "Schiphol", "Amsterdam", "Netherlands", false),
            new Airports("BEG", "Nikola Tesla", "Belgrade", "Serbia", false));

    private final FilteredList<Airports> visibleAirports = new FilteredList<>(airports);
    private final TextField searchField = new TextField();

    public AirportsView() {
        super(20);
        setPadding(new Insets(28, 32, 28, 32));
        getChildren().addAll(header(), search(), table());
    }

    private Node header() {
        Label airportsTitle = new Label("Airports");
        airportsTitle.getStyleClass().add("h1");
        Label subHeading = new Label("Airports served by Brighton Airline");
        subHeading.getStyleClass().add("muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addButton = Ui.primaryButton("+ Add Airport");
        addButton.setOnAction(e -> openDialog(null));
        HBox row = new HBox(new VBox(4, airportsTitle, subHeading), spacer, addButton);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }


    private void openDialog(Airports existing) {
        Optional<Airports> result = AirportDialog.show(
                getScene().getWindow(),
                existing
        );

        result.ifPresent(updated -> {
            if (existing == null) {
                airports.add(updated);
            } else {
                airports.set(airports.indexOf(existing), updated);
            }
        });
    }

    private Node search() {
        searchField.setPromptText("Search code, name or city");
        searchField.getStyleClass().add("input");
        searchField.setPrefWidth(320);
        searchField.setMaxWidth(320);

        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            String q = newValue.toLowerCase().trim();
            visibleAirports.setPredicate(a ->
                    q.isEmpty()
                            || (a.id() + " " + a.airportName() + " " + a.city()).toLowerCase().contains(q));
        });

        return new HBox(searchField);
    }

    private Node table() {
        TableView<Airports> table = new TableView<>(visibleAirports);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(54);

        var height = Bindings.max(150, Bindings.size(visibleAirports).multiply(54).add(46));
        table.prefHeightProperty().bind(height);
        table.minHeightProperty().bind(height);

        table.setPlaceholder(new Label("No airports found"));

        table.getColumns().addAll(
                textCol("CODE", Airports::id, true),
                textCol("NAME", Airports::airportName, false),
                textCol("CITY", Airports::city, false),
                textCol("COUNTRY", Airports::country, false),
                homeCol(),
                editCol());
        return table;
    }

    private TableColumn<Airports, String> textCol(String title, Function<Airports, String> value, boolean bold) {
        TableColumn<Airports, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(value.apply(c.getValue())));
        if (bold) col.setStyle("-fx-font-weight:bold;");
        return col;
    }

    private TableColumn<Airports, String> homeCol() {
        TableColumn<Airports, String> col = new TableColumn<>("HOME");
        col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().home() ? "Home hub" : "No"));
        col.setCellFactory(cc -> new TableCell<>() {
            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                if (empty || text == null) {
                    setGraphic(null);
                } else if (text.equals("Home hub")) {
                    setGraphic(Ui.badge(text, "dark"));
                } else {
                    Label no = new Label(text);
                    no.getStyleClass().add("muted");
                    setGraphic(no);
                }
            }
        });
        return col;
    }

    private TableColumn<Airports, String> editCol() {
        TableColumn<Airports, String> col = new TableColumn<>("Actions");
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