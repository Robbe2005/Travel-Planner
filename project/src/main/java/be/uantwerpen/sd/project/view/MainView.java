package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.ActivityItem;
import be.uantwerpen.sd.project.HospitalityItem;
import be.uantwerpen.sd.project.ItemSortStrategy;
import be.uantwerpen.sd.project.ItineraryItem;
import be.uantwerpen.sd.project.Traveller;
import be.uantwerpen.sd.project.TransportItem;
import be.uantwerpen.sd.project.Trip;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The whole UI: trips (left), itinerary items of the selected trip (middle),
 * travellers of the selected trip (right) and a notification panel (bottom).
 *
 * The view only displays data and reports what the user wants to do through handlers.
 * It never changes the model itself; that is the controller's job.
 */
public class MainView extends BorderPane {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final String HEADER_STYLE = "-fx-font-size: 15px; -fx-font-weight: bold;";

    private final ListView<Trip> tripList = new ListView<>();
    private final ListView<ItineraryItem> itemList = new ListView<>();
    private final ListView<Traveller> travellerList = new ListView<>();
    private final ListView<String> notificationList = new ListView<>();

    private final Label itemsTitle = new Label("Itinerary");
    private final Label totalLabel = new Label();
    private final Label travellersTitle = new Label("Travellers");

    private final Button addButton = new Button("Add item");
    private final Button removeButton = new Button("Remove item");
    private final Button priceButton = new Button("Change price");

    private final ComboBox<ItemSortStrategy> sortBox = new ComboBox<>();

    private final Button addTripButton = new Button("Add trip");
    private final Button removeTripButton = new Button("Remove trip");
    private final Button addTravellerButton = new Button("Add traveller");
    private final Button removeTravellerButton = new Button("Remove traveller");

    private Consumer<Trip> onTripSelected = trip -> { };
    private Consumer<NewItemRequest> onAddItem = request -> { };
    private Consumer<ItineraryItem> onRemoveItem = item -> { };
    private BiConsumer<ItineraryItem, Integer> onChangePrice = (item, cents) -> { };
    private Consumer<NewTripRequest> onAddTrip = request -> { };
    private Consumer<Trip> onRemoveTrip = trip -> { };
    private Consumer<TravellerRequest> onAddTraveller = request -> { };
    private Consumer<Traveller> onRemoveTraveller = traveller -> { };
    private Supplier<List<Traveller>> availableTravellers = List::of;
    private Consumer<ItemSortStrategy> onSortStrategySelected = strategy -> { };

    public MainView() {
        setPadding(new Insets(12));

        configureTripList();
        configureItemList();
        configureTravellerList();
        configureSortBox();
        configureButtons();

        GridPane columns = new GridPane();
        columns.setHgap(12);
        columns.getColumnConstraints().addAll(percentColumn(28), percentColumn(44), percentColumn(28));
        RowConstraints growRow = new RowConstraints();
        growRow.setVgrow(Priority.ALWAYS);
        columns.getRowConstraints().add(growRow);
        columns.add(buildTripsColumn(), 0, 0);
        columns.add(buildItemsColumn(), 1, 0);
        columns.add(buildTravellersColumn(), 2, 0);

        setCenter(columns);
        setBottom(buildNotificationPanel());
        updateButtons();
    }

    // ---------------------------------------------------------------- handlers (set by the controller)

    public void setOnTripSelected(Consumer<Trip> handler) {
        this.onTripSelected = handler;
    }

    public void setOnAddItem(Consumer<NewItemRequest> handler) {
        this.onAddItem = handler;
    }

    public void setOnRemoveItem(Consumer<ItineraryItem> handler) {
        this.onRemoveItem = handler;
    }

    public void setOnChangePrice(BiConsumer<ItineraryItem, Integer> handler) {
        this.onChangePrice = handler;
    }

    public void setOnAddTrip(Consumer<NewTripRequest> handler) {
        this.onAddTrip = handler;
    }

    public void setOnRemoveTrip(Consumer<Trip> handler) {
        this.onRemoveTrip = handler;
    }

    public void setOnAddTraveller(Consumer<TravellerRequest> handler) {
        this.onAddTraveller = handler;
    }

    public void setOnRemoveTraveller(Consumer<Traveller> handler) {
        this.onRemoveTraveller = handler;
    }

    public void setOnSortStrategySelected(Consumer<ItemSortStrategy> handler) {
        this.onSortStrategySelected = handler;
    }

    /** Fills the "Sort by" drop-down and selects the first strategy. */
    public void setSortStrategies(List<ItemSortStrategy> strategies) {
        sortBox.getItems().setAll(strategies);
        sortBox.getSelectionModel().selectFirst();
    }

    /** Lets the "add traveller" form offer the travellers that exist but are not yet on the selected trip. */
    public void setAvailableTravellers(Supplier<List<Traveller>> supplier) {
        this.availableTravellers = supplier;
    }

    // ---------------------------------------------------------------- what the controller can tell the view

    /** Fills the left column. */
    public void showTrips(List<Trip> trips) {
        tripList.setItems(FXCollections.observableArrayList(trips));
    }

    /** Selects a trip in the left column (this also reports it through the trip-selected handler). */
    public void selectTrip(Trip trip) {
        tripList.getSelectionModel().select(trip);
    }

    /**
     * Shows the given trip: its items (in the order given, the view does not sort) in the middle column
     * and its travellers in the right column. A null trip clears both columns.
     */
    public void showTrip(Trip trip, List<ItineraryItem> items) {
        if (trip == null) {
            itemsTitle.setText("Itinerary");
            totalLabel.setText("");
            travellersTitle.setText("Travellers");
            itemList.setItems(FXCollections.observableArrayList());
            travellerList.setItems(FXCollections.observableArrayList());
            return;
        }
        itemsTitle.setText("Itinerary - " + trip.getName());
        totalLabel.setText("Total price: " + ViewFormat.price(trip.getTotalPrice()));
        travellersTitle.setText("Travellers (" + trip.getTravellers().size() + ")");
        itemList.setItems(FXCollections.observableArrayList(items));
        travellerList.setItems(FXCollections.observableArrayList(trip.getTravellers()));
    }

    /** Redraws the selected trip (after items were added, removed or changed), showing the items in the given order. */
    public void refresh(List<ItineraryItem> items) {
        ItineraryItem selectedItem = itemList.getSelectionModel().getSelectedItem();
        tripList.refresh();
        showTrip(tripList.getSelectionModel().getSelectedItem(), items);
        if (selectedItem != null && itemList.getItems().contains(selectedItem)) {
            itemList.getSelectionModel().select(selectedItem);
        }
    }

    /** Adds a line to the notification panel. Safe to call from any thread. */
    public void addNotification(String message) {
        Runnable add = () -> notificationList.getItems().add(0, LocalTime.now().format(TIME) + "  " + message);
        if (Platform.isFxApplicationThread()) {
            add.run();
        } else {
            Platform.runLater(add);
        }
    }

    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        if (getScene() != null) {
            alert.initOwner(getScene().getWindow());
        }
        alert.showAndWait();
    }

    // ---------------------------------------------------------------- building the layout

    private VBox buildTripsColumn() {
        Label header = header("Trips");
        HBox buttons = new HBox(8, addTripButton, removeTripButton);
        buttons.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(tripList, Priority.ALWAYS);
        return new VBox(8, header, tripList, buttons);
    }

    private VBox buildItemsColumn() {
        itemsTitle.setStyle(HEADER_STYLE);
        HBox buttons = new HBox(8, addButton, removeButton, priceButton);
        buttons.setAlignment(Pos.CENTER_LEFT);
        HBox sortRow = new HBox(8, new Label("Sort by:"), sortBox);
        sortRow.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(itemList, Priority.ALWAYS);
        return new VBox(8, itemsTitle, totalLabel, sortRow, itemList, buttons);
    }

    private VBox buildTravellersColumn() {
        travellersTitle.setStyle(HEADER_STYLE);
        HBox buttons = new HBox(8, addTravellerButton, removeTravellerButton);
        buttons.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(travellerList, Priority.ALWAYS);
        return new VBox(8, travellersTitle, travellerList, buttons);
    }

    private VBox buildNotificationPanel() {
        Label header = header("Notifications");
        Button clear = new Button("Clear");
        clear.setOnAction(e -> notificationList.getItems().clear());

        Label spacer = new Label();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(8, header, spacer, clear);
        top.setAlignment(Pos.CENTER_LEFT);

        notificationList.setItems(FXCollections.observableArrayList());
        notificationList.setPlaceholder(new Label("No notifications yet. Change the price of an item to see them."));
        notificationList.setPrefHeight(150);

        VBox panel = new VBox(8, top, notificationList);
        panel.setPadding(new Insets(12, 0, 0, 0));
        return panel;
    }

    private static Label header(String text) {
        Label label = new Label(text);
        label.setStyle(HEADER_STYLE);
        return label;
    }

    private static ColumnConstraints percentColumn(double percent) {
        ColumnConstraints constraints = new ColumnConstraints();
        constraints.setPercentWidth(percent);
        constraints.setHgrow(Priority.ALWAYS);
        return constraints;
    }

    // ---------------------------------------------------------------- lists and cells

    private void configureTripList() {
        tripList.setPlaceholder(new Label("No trips"));
        tripList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Trip trip, boolean empty) {
                super.updateItem(trip, empty);
                if (empty || trip == null) {
                    setGraphic(null);
                } else {
                    setGraphic(twoLines(
                            trip.getName(),
                            ViewFormat.date(trip.getStartDate()) + " to " + ViewFormat.date(trip.getEndDate())
                                    + "\nTotal: " + ViewFormat.price(trip.getTotalPrice())));
                }
            }
        });
        tripList.getSelectionModel().selectedItemProperty().addListener((obs, oldTrip, trip) -> {
            updateButtons();
            onTripSelected.accept(trip);
        });
    }

    private void configureItemList() {
        itemList.setPlaceholder(new Label("Select a trip to see its itinerary"));
        itemList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(ItineraryItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    String subtitle = describe(item);
                    if (item.getDescription() != null && !item.getDescription().isBlank()) {
                        subtitle += "\n" + item.getDescription();
                    }
                    setGraphic(twoLines(
                            "[" + item.getType() + "] " + item.getTitle() + "  -  " + ViewFormat.price(item.getPrice()),
                            subtitle));
                }
            }
        });
        itemList.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, item) -> updateButtons());
    }

    private void configureTravellerList() {
        travellerList.setPlaceholder(new Label("Select a trip to see its travellers"));
        travellerList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Traveller traveller, boolean empty) {
                super.updateItem(traveller, empty);
                if (empty || traveller == null) {
                    setGraphic(null);
                } else {
                    setGraphic(twoLines(
                            traveller.getName() + " (" + traveller.getAge() + ")",
                            traveller.getNationality() + "  |  " + traveller.getContactInfo()));
                }
            }
        });
    }

    private void configureSortBox() {
        sortBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(ItemSortStrategy strategy) {
                return strategy == null ? "" : strategy.getName();
            }

            @Override
            public ItemSortStrategy fromString(String text) {
                return null;
            }
        });
        sortBox.valueProperty().addListener((obs, oldStrategy, strategy) -> {
            if (strategy != null) {
                onSortStrategySelected.accept(strategy);
            }
        });
    }

    private static String describe(ItineraryItem item) {
        if (item instanceof TransportItem t) {
            return t.getDepartureLocation() + " -> " + t.getArrivalLocation()
                    + "  (" + t.getDepartureTime() + " - " + t.getArrivalTime() + ")";
        }
        if (item instanceof HospitalityItem h) {
            return h.getAddress() + "  (check-in " + h.getCheckIn() + ", check-out " + h.getCheckOut() + ")";
        }
        if (item instanceof ActivityItem a) {
            return a.getLocation() + "  (" + a.getStartTime() + ", " + a.getDurationMinutes() + " min)";
        }
        return "";
    }

    private static VBox twoLines(String title, String subtitle) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-weight: bold;");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setStyle("-fx-opacity: 0.75;");
        return new VBox(2, titleLabel, subtitleLabel);
    }

    // ---------------------------------------------------------------- buttons

    private void configureButtons() {
        addButton.setOnAction(e -> {
            ItemDialog dialog = new ItemDialog();
            if (getScene() != null) {
                dialog.initOwner(getScene().getWindow());
            }
            dialog.showAndWait().ifPresent(request -> onAddItem.accept(request));
        });

        removeButton.setOnAction(e -> {
            ItineraryItem selected = itemList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                onRemoveItem.accept(selected);
            }
        });

        priceButton.setOnAction(e -> askNewPrice());

        addTripButton.setOnAction(e -> {
            TripDialog dialog = new TripDialog();
            ownedByThisWindow(dialog);
            dialog.showAndWait().ifPresent(request -> onAddTrip.accept(request));
        });

        removeTripButton.setOnAction(e -> {
            Trip selected = tripList.getSelectionModel().getSelectedItem();
            if (selected != null && confirm("Remove trip '" + selected.getName() + "'?",
                    "Its itinerary items and traveller assignments are removed with it.")) {
                onRemoveTrip.accept(selected);
            }
        });

        addTravellerButton.setOnAction(e -> {
            TravellerDialog dialog = new TravellerDialog(availableTravellers.get());
            ownedByThisWindow(dialog);
            dialog.showAndWait().ifPresent(request -> onAddTraveller.accept(request));
        });

        removeTravellerButton.setTooltip(new Tooltip("Removes the traveller from this trip only"));
        removeTravellerButton.setOnAction(e -> {
            Traveller selected = travellerList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                onRemoveTraveller.accept(selected);
            }
        });

        travellerList.getSelectionModel().selectedItemProperty().addListener((obs, oldTraveller, traveller) -> updateButtons());
    }

    private void ownedByThisWindow(Dialog<?> dialog) {
        if (getScene() != null) {
            dialog.initOwner(getScene().getWindow());
        }
    }

    private boolean confirm(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, content, ButtonType.OK, ButtonType.CANCEL);
        alert.setHeaderText(header);
        if (getScene() != null) {
            alert.initOwner(getScene().getWindow());
        }
        return alert.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }

    private void askNewPrice() {
        ItineraryItem selected = itemList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog(ViewFormat.euroInput(selected.getPrice()));
        dialog.setTitle("Change price");
        dialog.setHeaderText("New price in EUR for '" + selected.getTitle() + "'");
        dialog.setContentText("Price:");
        if (getScene() != null) {
            dialog.initOwner(getScene().getWindow());
        }
        dialog.showAndWait().ifPresent(text -> {
            int cents;
            try {
                cents = ViewFormat.parseCents(text);
            } catch (NumberFormatException ex) {
                showError("Please enter a valid amount, e.g. 12.50.");
                return;
            }
            onChangePrice.accept(selected, cents);
        });
    }

    private void updateButtons() {
        boolean noTripSelected = tripList.getSelectionModel().isEmpty();
        boolean noItemSelected = itemList.getSelectionModel().isEmpty();
        removeTripButton.setDisable(noTripSelected);
        addButton.setDisable(noTripSelected);
        removeButton.setDisable(noItemSelected);
        priceButton.setDisable(noItemSelected);
        addTravellerButton.setDisable(noTripSelected);
        removeTravellerButton.setDisable(travellerList.getSelectionModel().isEmpty());
    }
}
