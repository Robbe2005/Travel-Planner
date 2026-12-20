package be.uantwerpen.sd.project.view;

import be.uantwerpen.sd.project.Traveller;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;

/**
 * Form to add a traveller to the selected trip: pick one that already exists, or create a new one.
 */
final class TravellerDialog extends Dialog<TravellerRequest> {

    private final RadioButton existingRadio = new RadioButton("Existing traveller");
    private final RadioButton newRadio = new RadioButton("New traveller");
    private final ComboBox<Traveller> existingBox = new ComboBox<>();

    private final TextField name = new TextField();
    private final TextField age = new TextField();
    private final TextField contactInfo = new TextField();
    private final TextField nationality = new TextField();
    private final GridPane newPane = new GridPane();
    private final Label errorLabel = new Label();

    /**
     * @param available travellers that exist but are not yet on the selected trip
     */
    TravellerDialog(List<Traveller> available) {
        setTitle("Add traveller");
        setHeaderText("Add a traveller to the selected trip");

        ButtonType addType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(addType, ButtonType.CANCEL);

        ToggleGroup group = new ToggleGroup();
        existingRadio.setToggleGroup(group);
        newRadio.setToggleGroup(group);

        existingBox.getItems().setAll(available);
        existingBox.setMaxWidth(Double.MAX_VALUE);
        existingBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Traveller traveller) {
                return traveller == null ? ""
                        : traveller.getName() + " (" + traveller.getAge() + ", " + traveller.getNationality() + ")";
            }

            @Override
            public Traveller fromString(String text) {
                return null;
            }
        });

        if (available.isEmpty()) {
            existingRadio.setDisable(true);
            newRadio.setSelected(true);
        } else {
            existingBox.getSelectionModel().selectFirst();
            existingRadio.setSelected(true);
        }

        newPane.setHgap(10);
        newPane.setVgap(8);
        addRow(newPane, 0, "Name", name);
        addRow(newPane, 1, "Age", age);
        addRow(newPane, 2, "Contact info", contactInfo);
        addRow(newPane, 3, "Nationality", nationality);

        // Only the chosen half of the form is active.
        existingBox.disableProperty().bind(existingRadio.selectedProperty().not());
        newPane.disableProperty().bind(newRadio.selectedProperty().not());

        errorLabel.setStyle("-fx-text-fill: #c0392b;");
        VBox content = new VBox(10, existingRadio, existingBox, new Separator(), newRadio, newPane, errorLabel);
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

    private String validate() {
        if (existingRadio.isSelected()) {
            return existingBox.getValue() == null ? "Choose a traveller." : null;
        }
        if (name.getText().isBlank()) {
            return "Name is required.";
        }
        try {
            if (Integer.parseInt(age.getText().trim()) < 0) {
                return "Age cannot be negative.";
            }
        } catch (NumberFormatException e) {
            return "Age must be a whole number.";
        }
        return null;
    }

    private TravellerRequest buildRequest() {
        if (existingRadio.isSelected()) {
            return new TravellerRequest.Existing(existingBox.getValue());
        }
        return new TravellerRequest.Created(
                name.getText().trim(),
                Integer.parseInt(age.getText().trim()),
                contactInfo.getText().trim(),
                nationality.getText().trim());
    }

    private static void addRow(GridPane grid, int row, String label, Node field) {
        grid.add(new Label(label), 0, row);
        grid.add(field, 1, row);
        GridPane.setHgrow(field, Priority.ALWAYS);
    }
}
