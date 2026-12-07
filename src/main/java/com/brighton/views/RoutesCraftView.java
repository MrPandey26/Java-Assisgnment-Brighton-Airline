package com.brighton.views;

import com.brighton.components.RoutesDialog;
import com.brighton.components.Ui;
import com.brighton.model.RoutesCraft;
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

public class RoutesCraftView extends VBox {

    private final List<RoutesCraft> routes = List.of(
            new RoutesCraft("R1", "LHR", "CDG", "344", "BA100")
    );

    private final FilteredList<RoutesCraft> visibleRoutes =
            new FilteredList<>(FXCollections.observableArrayList(routes));
    private final TextField searchField = new TextField();


    public RoutesCraftView() {
        super(20);
        setPadding(new Insets(28, 32, 28, 32));
        getChildren().addAll(header(), search(), table());

    }

    public Node header() {
        Label routesTitle = new Label("Routes");
        routesTitle.getStyleClass().add("h1");
        Label subHeading = new Label("Origin and destination pairs flights operate on");
        subHeading.getStyleClass().add("muted");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addRouteButton = Ui.primaryButton("+ Add Route");
        addRouteButton.setOnAction(e -> openDialog(null));


        HBox row = new HBox(new VBox(4, routesTitle, subHeading), spacer, addRouteButton);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void openDialog(RoutesCraft existing) {
        Optional<RoutesCraft> result = RoutesDialog.show(
                getScene().getWindow(),
                existing
        );

        result.ifPresent(updated -> {
            if (existing == null) {
                routes.add(updated);
            } else {
                routes.set(routes.indexOf(existing), updated);
            }
        });
    }


    private Node search() {
        searchField.setPromptText("Search by airpot code");
        searchField.getStyleClass().add("input");
        searchField.setPrefWidth(320);
        searchField.setMaxWidth(320);

        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            String routeSearch = newValue.toLowerCase().trim();
            visibleRoutes.setPredicate(a ->
                    routeSearch.isEmpty() || (a.id() + " " + a.origin()).toLowerCase().contains(routeSearch));
        });

        HBox row = new HBox(searchField);
        return row;
    }

    private Node table() {
        TableView<RoutesCraft> table = new TableView<>(visibleRoutes);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setFixedCellSize(54);
        table.setPrefHeight(44 + 54 * routes.size() + 2);
        table.setMinHeight(table.getPrefHeight());
        table.setPlaceholder(new Label("No routes found"));

        table.getColumns().addAll(
                textCol("ID", RoutesCraft::id, true),
                textCol("Origin", RoutesCraft::origin, false),
                // statusCol(),
                textCol("Destination", RoutesCraft::destination, false),
                textCol("Distance", a -> String.valueOf(a.distance()), false),
                textCol("Flights", RoutesCraft::statusOfFlight, false),
                editCol());
        return table;
    }


    private TableColumn<RoutesCraft, String> textCol(String title, Function<RoutesCraft, String> value, boolean bold) {
        TableColumn<RoutesCraft, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new SimpleStringProperty(value.apply(c.getValue())));
        if (bold) col.setStyle("-fx-font-weight:bold;");
        return col;
    }


    private TableColumn<RoutesCraft, String> editCol() {
        TableColumn<RoutesCraft, String> col = new TableColumn<>("Actions");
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
