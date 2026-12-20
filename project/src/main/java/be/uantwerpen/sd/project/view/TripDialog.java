package be.uantwerpen.sd.project.view;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeParseException;

/**
 * Form to create a new trip.
 */
final class TripDialog extends Dialog<NewTripRequest> {

    private final TextField name = new TextField();
    private final TextField startDate = new TextField();
    private final TextField endDate = new TextField();
    private final Label errorLabel = new Label();

    TripDialog() {
        setTitle("Add trip");
        setHeaderText("Create a new trip");

        ButtonType addType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(addType, ButtonType.CANCEL);

        startDate.setPromptText("e.g. 2026-12-10");
        endDate.setPromptText("e.g. 2026-12-12");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        addRow(grid, 0, "Name", name);
        addRow(grid, 1, "Start date", startDate);
        addRow(grid, 2, "End date", endDate);

        errorLabel.setStyle("-fx-text-fill: #c0392b;");
        VBox content = new VBox(12, grid, errorLabel);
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

        setResultConverter(button -> button == addType
                ? new NewTripRequest(
                        name.getText().trim(),
                        ViewFormat.parseDate(startDate.getText()),
                        ViewFormat.parseDate(endDate.getText()))
                : null);
    }

    private String validate() {
        if (name.getText().isBlank()) {
            return "Name is required.";
        }
        int start;
        int end;
        try {
            start = ViewFormat.parseDate(startDate.getText());
        } catch (DateTimeParseException ex) {
            return "Start date must be a valid date like 2026-12-10.";
        }
        try {
            end = ViewFormat.parseDate(endDate.getText());
        } catch (DateTimeParseException ex) {
            return "End date must be a valid date like 2026-12-12.";
        }
        if (end < start) {
            return "The end date cannot be before the start date.";
        }
        return null;
    }

    private static void addRow(GridPane grid, int row, String label, Node field) {
        grid.add(new Label(label), 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }
}
