package seng202.team4.gui;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;

/**
 * Controller for filtering the items of a ComboBox based on user input.
 * This class implements a change listener for the text input in the ComboBox's editor,
 * dynamically filtering the available items in the dropdown list according to the current input.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class InputFilterController implements ChangeListener<String> {

    private final ComboBox<String> box;
    private final FilteredList<String> items;

    /**
     * Initialises the InputFilterController with the combo box and the filtered list of items.
     * @param box The combo box to whose textProperty this listener is added.
     * @param items The FilteredList containing the items in the list.
     */
    public InputFilterController(ComboBox<String> box, FilteredList<String> items) {
        this.box = box;
        this.items = items;
    }

    /**
     * Handles changes to the ComboBox editor text, filtering the list of items based on input.
     * Displays the dropdown list when the input matches items in the list and manages the visibility
     * of the popup based on user input and selection.
     * @param observable The current value of the editor text.
     * @param oldValue The previous text value.
     * @param newValue The updated text value.
     */
    @Override
    public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
        StringProperty value = new SimpleStringProperty(newValue);
        // If any item is selected we save that reference.
        String selected = box.getSelectionModel().getSelectedItem() != null
                ? box.getSelectionModel().getSelectedItem() : null;
        String selectedString = null;
        // We save the String of the selected item.
        if (selected != null) {
            selectedString = selected;
        }

        // If an item is selected and the value in the editor is the same
        // as the selected item we don't filter the list.
        if (selected != null && value.get().equals(selectedString)) {
            // This will place the caret at the end of the string when
            // something is selected.
            Platform.runLater(() -> box.getEditor().end());
        } else {
            items.setPredicate(item -> {
                return item.toUpperCase().contains(value.get().toUpperCase());
            });
        }

        // If the popup isn't already showing we show it.
        if (!box.isShowing()) {
            // If the new value is empty we don't want to show the popup,
            // since this will happen when the combo box gets manually reset.
            if (!newValue.isEmpty() && box.isFocused()) {
                box.show();
            }
        }
        // If it is showing and there's only one item in the popup, which is an
        // exact match to the text, we hide the dropdown.
        else {
            if (items.size() == 1) {
                // We need to get the String differently depending on the
                // nature of the object.

                // To get the value we want to compare with the written
                // value, we need to crop the value according to the current
                // selectionCrop.
                String comparableItem = items.get(0);

                if (value.get().equals(comparableItem)) {
                    Platform.runLater(box::hide);
                }
            }
        }
        box.getEditor().setText(value.get());
    }
}