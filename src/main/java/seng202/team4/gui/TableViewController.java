package seng202.team4.gui;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.InputFilterService;
import seng202.team4.services.LocationService;
import seng202.team4.services.WineService;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import static java.lang.System.in;

public class TableViewController implements Initializable {
    public Button getNextButton;
    public Button getPreviousButton;
    @FXML
    private Button searchButton;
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
    private TableColumn<Wine, String> ScoreCol;
    private MainPageController mainPageController;
    private int batchNumber = 1;
    private LocationService locationService;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        locationService = new LocationService();
        getPreviousButton.setDisable(true);

        ObservableList<String> countries = FXCollections.observableArrayList(locationService.getCountries());
        FilteredList<String> filteredCountries = new FilteredList<String>(countries);
        countryDropdown.getEditor().textProperty().addListener(new InputFilterService(countryDropdown, filteredCountries));
        countryDropdown.setItems(filteredCountries);

        countryDropdown.setOnAction(event -> {
            ObservableList<String> regions = FXCollections.observableArrayList(locationService.getRegions(countryDropdown.getEditor().getText()));
            FilteredList<String> filteredRegions = new FilteredList<String>(regions);
            regionDropdown.getEditor().textProperty().addListener(new InputFilterService(regionDropdown, filteredRegions));
            regionDropdown.setItems(filteredRegions);
        });
        countryDropdown.setItems(FXCollections.observableList(locationService.getCountries()));

        setupRows();
        setupColumns();
    }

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
        mainPageController.launchAddEntryPage();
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
        awards.add("Bronze");
        tasters.add("Bob Brookes");
        tasters.add("John Doe");
        tasters.add("Jane Doe");
        ObservableList<Wine> wines = FXCollections.observableArrayList(
                new Wine(3, "Cleanskin", "Pinot Noir", 2015, 15, "New Zealand", "Canterbury", "Cleanskin Winery", "very good", awards, List.of(), List.of(), "note", 1, 1),
                new Wine(4, "Pa Road", "Pinot Noir", 2015, 15, "New Zealand", "Canterbury", "Pa Road Winery","pretty good", awards, List.of(73, 70,76), tasters, "note", 1, 1));
        mainTableView.setItems(wines);
    }

    /**
     * Sets up columns with the values which they will be getting
     */
    public void setupColumns() {
        NameCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("name"));
        NameCol.setResizable(false);
        NameCol.setReorderable(false);

        WineryCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("winery"));
        WineryCol.setResizable(false);
        WineryCol.setReorderable(false);

        VarietyCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("variety"));
        VarietyCol.setResizable(false);
        VarietyCol.setReorderable(false);

        VintageCol.setCellValueFactory(new PropertyValueFactory<Wine, Integer>("vintage"));
        VintageCol.setResizable(false);
        VintageCol.setReorderable(false);

        CountryCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("country"));
        CountryCol.setResizable(false);
        CountryCol.setReorderable(false);

        RegionCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("region"));
        RegionCol.setResizable(false);
        RegionCol.setReorderable(false);

        PriceCol.setCellValueFactory(new PropertyValueFactory<Wine, Double>("price"));
        PriceCol.setResizable(false);
        PriceCol.setReorderable(false);

        ScoreCol.setCellValueFactory(wines ->{
            List<Integer> scores = wines.getValue().getScores();
            if (scores.isEmpty()) {
                return new SimpleStringProperty("NA");
            }
            Integer score = scores.stream().max(Integer::compareTo).get();
            return new SimpleStringProperty(score.toString());
        });
        ScoreCol.setResizable(false);
        ScoreCol.setReorderable(false);
    }

    private List<String> collateParameters() {
        List<String> parameters = new ArrayList<String>();
        parameters.add(searchField.getText().strip());
        if (locationService.getCountries().contains(countryDropdown.getValue().toString())) {
            parameters.add(countryDropdown.getValue().toString());
        } else if (countryDropdown.getValue() != null){
            // SHow error message: Please enter a valid country or select one from the dropdown
        }
        return parameters;
    }

    public void onSearchPressed(ActionEvent actionEvent) {
        System.out.println(collateParameters());
//        wineService.geBatch(collateParameters());
    }

    public void onGetPreviousPressed(ActionEvent actionEvent) {
        batchNumber -= 1;
        getPreviousButton.setDisable(batchNumber == 1);
        // execute the query
    }

    public void onGetNextPressed(ActionEvent actionEvent) {
        batchNumber += 1;
        getPreviousButton.setDisable(batchNumber == 1);
        //execute the query
    }
}
