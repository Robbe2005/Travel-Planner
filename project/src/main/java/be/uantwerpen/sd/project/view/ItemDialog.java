package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.ItemDetails;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * Form to create a new itinerary item. Shows the common fields plus the fields that belong to the chosen type.
 */
final class ItemDialog extends Dialog<NewItemRequest> {

    private enum Kind {
        TRANSPORT("Transport"),
        HOSPITALITY("Hospitality"),
        ACTIVITY("Activity");

        private final String label;

        Kind(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final ComboBox<Kind> kindBox = new ComboBox<>();
    private final TextField title = new TextField();
    private final TextField description = new TextField();
    private final TextField price = new TextField("0.00");

    private final TextField departureLocation = new TextField();
    private final TextField arrivalLocation = new TextField();
    private final TextField departureTime = new TextField();
    private final TextField arrivalTime = new TextField();

    private final TextField address = new TextField();
    private final TextField checkIn = new TextField();
    private final TextField checkOut = new TextField();

    private final TextField location = new TextField();
    private final TextField startTime = new TextField();
    private final TextField duration = new TextField();

    private final GridPane transportPane = grid();
    private final GridPane hospitalityPane = grid();
    private final GridPane activityPane = grid();
    private final VBox detailsBox = new VBox();
    private final Label errorLabel = new Label();

    ItemDialog() {
        setTitle("Add itinerary item");
        setHeaderText("Create a new itinerary item for the selected trip");

        ButtonType addType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(addType, ButtonType.CANCEL);

        kindBox.getItems().setAll(Kind.values());
        kindBox.getSelectionModel().selectFirst();
        price.setPromptText("e.g. 12.50");
        departureTime.setPromptText("e.g. 08:15");
        arrivalTime.setPromptText("e.g. 10:12");
        checkIn.setPromptText("e.g. 15:00");
        checkOut.setPromptText("e.g. 11:00");
        startTime.setPromptText("e.g. 10:00");
        duration.setPromptText("minutes");

        GridPane common = grid();
        addRow(common, 0, "Type", kindBox);
        addRow(common, 1, "Title", title);
        addRow(common, 2, "Description", description);
        addRow(common, 3, "Price (EUR)", price);

        addRow(transportPane, 0, "From", departureLocation);
        addRow(transportPane, 1, "To", arrivalLocation);
        addRow(transportPane, 2, "Departure", departureTime);
        addRow(transportPane, 3, "Arrival", arrivalTime);

        addRow(hospitalityPane, 0, "Address", address);
        addRow(hospitalityPane, 1, "Check-in", checkIn);
        addRow(hospitalityPane, 2, "Check-out", checkOut);

        addRow(activityPane, 0, "Location", location);
        addRow(activityPane, 1, "Start time", startTime);
        addRow(activityPane, 2, "Duration (min)", duration);

        errorLabel.setStyle("-fx-text-fill: #c0392b;");
        showDetailsFor(kindBox.getValue());
        kindBox.valueProperty().addListener((obs, oldKind, newKind) -> {
            showDetailsFor(newKind);
            if (getDialogPane().getScene() != null) {
                getDialogPane().getScene().getWindow().sizeToScene();
            }
        });

        VBox content = new VBox(12, common, new Separator(), detailsBox, errorLabel);
        content.setPadding(new Insets(8, 0, 0, 0));
        getDialogPane().setContent(content);

        // Keep the dialog open when the input is invalid.
        Node addButton = getDialogPane().lookupButton(addType);
        addButton.addEventFilter(ActionEvent.ACTION, event -> {
            String problem = validate();
            if (problem != null) {
                errorLabel.setText(problem);
                event.consume();
            }
        });

        setResultConverter(button -> button == addType ? buildRequest() : null);
    }

    private void showDetailsFor(Kind kind) {
        GridPane pane = switch (kind) {
            case TRANSPORT -> transportPane;
            case HOSPITALITY -> hospitalityPane;
            case ACTIVITY -> activityPane;
        };
        detailsBox.getChildren().setAll(pane);
    }

    private String validate() {
        if (title.getText().isBlank()) {
            return "Title is required.";
        }
        try {
            ViewFormat.parseCents(price.getText());
        } catch (NumberFormatException e) {
            return "Price must be a number, e.g. 12.50.";
        }
        if (kindBox.getValue() == Kind.ACTIVITY) {
            try {
                Integer.parseInt(duration.getText().trim());
            } catch (NumberFormatException e) {
                return "Duration must be a whole number of minutes.";
            }
        }
        return null;
    }

    private NewItemRequest buildRequest() {
        ItemDetails details = switch (kindBox.getValue()) {
            case TRANSPORT -> new ItemDetails.TransportDetails(
                    text(departureLocation), text(arrivalLocation), text(departureTime), text(arrivalTime));
            case HOSPITALITY -> new ItemDetails.HospitalityDetails(
                    text(address), text(checkIn), text(checkOut));
            case ACTIVITY -> new ItemDetails.ActivityDetails(
                    text(location), text(startTime), Integer.parseInt(duration.getText().trim()));
        };
        return new NewItemRequest(
                text(title),
                text(description),
                ViewFormat.parseCents(price.getText()),
                details);
    }

    private static String text(TextField field) {
        return field.getText().trim();
    }

    private static GridPane grid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        return grid;
    }

    private static void addRow(GridPane grid, int row, String label, Node field) {
        grid.add(new Label(label), 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, javafx.scene.layout.Priority.ALWAYS);
        if (field instanceof ComboBox<?> box) {
            box.setMaxWidth(Double.MAX_VALUE);
        }
    }
}
