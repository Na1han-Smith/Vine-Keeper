package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;

import java.util.ArrayList;
import java.util.List;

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
    private TableView<Wine> mainTableView;
    @FXML
    private TableColumn<Wine, String> NameCol;
    @FXML
    private TableColumn<Wine, String> WineryCol;
    @FXML
    private TableColumn<Wine, String> VarietyCol;
    @FXML
    private TableColumn<Wine, Integer> VintageCol;
    @FXML
    private TableColumn<Wine, String> CountryCol;
    @FXML
    private TableColumn<Wine, String> RegionCol;
    @FXML
    private TableColumn<Wine, Double> PriceCol;
    @FXML
    private TableColumn<Wine, Integer> ScoreCol;
    private MainPageController mainPageController;


    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        DatabaseManager databaseManager = DatabaseManager.getInstance(false);
        setupRows();
        setupColumns();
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

    /**
     * Sets up each row or cell of the table. Makes it so each row has the ability to be double-clicked and the fills the table
     * with wine data
     */
    public void setupRows() {
        mainTableView.setRowFactory(tv -> {
            TableRow<Wine> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (! row.isEmpty())) {
                    Wine rowData = row.getItem();
                    mainPageController.optionsBar.setVisible(false);
                    mainPageController.setWine(rowData);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                }
            });
            return row;
        });
        ArrayList<String> awards = new ArrayList<>();
        ArrayList<String> tasters = new ArrayList<>();
        awards.add("Gold Star");
        awards.add("Silver medal");
        tasters.add("Jeff Jones");
        tasters.add("Bob Brookes");
        ObservableList<Wine> wines = FXCollections.observableArrayList(
                new Wine(3, "Cleanskin", "Pinot Noir", 2015, 15, "New Zealand", "Canterbury", "Cleanskin Winery", "very good", awards, List.of(89),tasters, "note", 1, 1),
                new Wine(4, "Pa Road", "Pinot Noir", 2015, 15, "New Zealand", "Canterbury", "Pa Road Winery","pretty good", awards, List.of(84), tasters, "note", 1, 1));
        mainTableView.setItems(wines);
    }

    /**
     * Sets up columns with the values which they will be getting
     */
    public void setupColumns() {
        NameCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("name"));
        WineryCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("winery"));
        VarietyCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("variety"));
        VintageCol.setCellValueFactory(new PropertyValueFactory<Wine, Integer>("vintage"));
        CountryCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("country"));
        RegionCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("region"));
        PriceCol.setCellValueFactory(new PropertyValueFactory<Wine, Double>("price"));
        ScoreCol.setCellValueFactory(new PropertyValueFactory<Wine, Integer>("scores"));
    }

}
