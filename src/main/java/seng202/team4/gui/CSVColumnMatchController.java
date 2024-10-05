package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.services.LocationService;
import seng202.team4.services.TableViewService;
import seng202.team4.services.WineService;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Logger;

/**
 * Controller class for the popup window which allows users to select the column names from the CSV they wish to import.
 * Used by processCSV() in TableViewController.java.
 */

public class CSVColumnMatchController {
    @FXML
    private ComboBox<String> nameColDropdown;
    @FXML
    private ComboBox<String> wineryColDropdown;
    @FXML
    private ComboBox<String> varietyColDropdown;
    @FXML
    private ComboBox<String> vintageColDropdown;
    @FXML
    private ComboBox<String> descriptionColDropdown;
    @FXML
    private ComboBox<String> countryColDropdown;
    @FXML
    private ComboBox<String> regionColDropdown;
    @FXML
    private ComboBox<String> priceColDropdown;
    @FXML
    private ComboBox<String> scoreColDropdown;
    @FXML
    private ComboBox<String> tasterColDropdown;
    @FXML
    private Button cancelButton;
    @FXML
    private Button confirmButton;
    private String[] headerFields;
    private List<ComboBox<String>> dropdowns = new ArrayList<>();
    private static final Logger logger = Logger.getLogger(CSVColumnMatchController.class.getName());

    /**
     * Initialises the dropdown lists containing column names from the imported CSV file.
     * @param headerFields List of CSV column names
     */
    public void init(String[] headerFields) {
        this.headerFields = headerFields;
        setColumnNameDropdowns();
    }

    /**
     * Loops through each Combobox, setting their list of dropdown items to the imported column header names.
     */
    public void setColumnNameDropdowns() {
        this.dropdowns = List.of(nameColDropdown, wineryColDropdown, varietyColDropdown, vintageColDropdown,
                descriptionColDropdown, countryColDropdown, regionColDropdown, priceColDropdown,
                scoreColDropdown, tasterColDropdown);

        if (dropdowns.isEmpty()) {
            logger.severe("No ComboBox elements were initialized");
            return;
        }
        ObservableList<String> headers = FXCollections.observableArrayList(headerFields);

        if (headerFields != null) {
            for (ComboBox<String> dropdown : dropdowns) {
                dropdown.setItems(headers);
            }
        } else {
            logger.severe("No header fields found to set items for.");
        }

    }

    public void onConfirmPressed() {
    }

    public void onCancelPressed() {
    }
}
