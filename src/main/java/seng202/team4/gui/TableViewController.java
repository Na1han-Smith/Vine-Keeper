package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

public class TableViewController {
    @FXML
    private ComboBox countryDropdown;
    @FXML
    private ComboBox yearMinDropdown;
    @FXML
    private ComboBox varietyDropdown;
    @FXML
    private TextField priceMinField;
    @FXML
    private TextField priceMaxField;
    @FXML
    private Button uploadSourceButton;
    @FXML
    private ComboBox sorByDropdown;
    @FXML
    private ComboBox yearMaxDropdown;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox regionDropdown;
    @FXML
    private Button addEntryButton;
    @FXML
    private TableView mainTableView;
    private MainPageController mainPageController;


    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
    }

    /**
     * Handles the event when the "Add Entry" button is pressed.
     * Loads add entry view into {@link BorderPane} with corresponding fxml file path and its controller.
     */
    @FXML
    private void onAddEntryPressed() {
        mainPageController.setMainDisplay("/fxml/add_entry.fxml", AddEntryController.class);
    }

    @FXML
    public void onUploadSourcePressed() {}
}
