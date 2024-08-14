package seng202.team4.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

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

    public void onUploadSourcePressed(ActionEvent actionEvent) {
    }

    public void onAddEntryPressed(ActionEvent actionEvent) {
    }
}
