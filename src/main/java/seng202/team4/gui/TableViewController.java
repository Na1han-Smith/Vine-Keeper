package seng202.team4.gui;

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
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jetbrains.annotations.NotNull;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.models.Wine;
import seng202.team4.services.InputFilterService;
import seng202.team4.services.LocationService;
import seng202.team4.services.TableViewService;
import seng202.team4.services.WineService;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.UnaryOperator;

public class TableViewController implements Initializable {
    private static final Log log = LogFactory.getLog(TableViewController.class);
    @FXML
    private Button getNextButton;
    @FXML
    private Button getPreviousButton;
    @FXML
    private TextField searchField;
    @FXML
    private Button searchButton;
    @FXML
    private ComboBox sortByDropdown;
    @FXML
    private Button uploadSourceButton;
    @FXML
    private Button addEntryButton;
    @FXML
    private ComboBox countryDropdown;
    @FXML
    private ComboBox regionDropdown;
    @FXML
    private ComboBox varietyDropdown;
    @FXML
    private ComboBox yearMinDropdown;
    @FXML
    private ComboBox yearMaxDropdown;
    @FXML
    private TextField priceMinField;
    @FXML
    private TextField priceMaxField;
    @FXML
    private Label errorLabel;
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
    private TableColumn<Wine, String> PriceCol;
    @FXML

    private TableColumn<Wine, String> ScoreCol;
    private MainPageController mainPageController;
    private WineService wineService;
    private int batchNumber = 1;
    private TableViewService tableViewService;
    private LocationService locationService;
    private final ObservableList<String> sortByOptions = FXCollections.observableArrayList("None", "Vintage", "Price", "Score");

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        tableViewService = new TableViewService(new LocationService());
        locationService = new LocationService();
        wineService = new WineService();
        getPreviousButton.setDisable(true);
        regionDropdown.setDisable(true);
        sortByDropdown.setItems(sortByOptions);
        addPriceFormatters();
        setFilteredLists();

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
     * Adds the text formatters to the price fields to
     * only allow no input or standard price format eg 1.12, 1 and 1.
     */
    private void addPriceFormatters() {
        // Create a filter that only allows digits and a single decimal point
        UnaryOperator<TextFormatter.Change> priceFilter = change -> {
            String newText = change.getControlNewText();
            // Regular expression allows digits, optional decimal point, and up to two decimal places
            if (newText.matches("|\\d+(\\.\\d{0,2})?|\\.\\d{1,2}")) {
                return change; // Accept input if it matches the pattern
            }
            return null; // Reject invalid input
        };

        // Create text formatters using the price filter
        TextFormatter<String> priceMinTextFormatter = new TextFormatter<>(priceFilter);
        TextFormatter<String> priceMaxTextFormatter = new TextFormatter<>(priceFilter);

        // Set the text formatters to the respective text fields
        priceMinField.setTextFormatter(priceMinTextFormatter);
        priceMaxField.setTextFormatter(priceMaxTextFormatter);
    }

    /**
     * Sets the filtered lists for the editable dropdowns and
     */
    public void setFilteredLists() {
        ObservableList<String> countries = FXCollections.observableArrayList(locationService.getCountries());
        FilteredList<String> filteredCountries = new FilteredList<String>(countries);
        countryDropdown.getEditor().textProperty().addListener(new InputFilterService(countryDropdown, filteredCountries));
        countryDropdown.setItems(filteredCountries);

        countryDropdown.setOnAction(event -> {
            try {
                tableViewService.validateCountry(countryDropdown.getValue());
                regionDropdown.setDisable(false);
            } catch (InvalidParameterException e) {
                regionDropdown.setDisable(true);
            }


            ObservableList<String> regions = FXCollections.observableArrayList(locationService.getRegions(countryDropdown.getEditor().getText()));
            FilteredList<String> filteredRegions = new FilteredList<String>(regions);
            regionDropdown.getEditor().textProperty().addListener(new InputFilterService(regionDropdown, filteredRegions));
            regionDropdown.setItems(filteredRegions);
        });

        ObservableList<String> wineVarieties = FXCollections.observableArrayList(
                "Chardonnay",
                "Sauvignon Blanc",
                "Riesling",
                "Pinot Grigio",
                "Gewürztraminer",
                "Merlot",
                "Cabernet Sauvignon",
                "Pinot Noir",
                "Syrah",
                "Zinfandel",
                "Malbec",
                "Tempranillo",
                "Chianti",
                "Sangiovese",
                "Grenache",
                "Shiraz",
                "Cabernet Franc",
                "Petite Sirah",
                "Barbera",
                "Nebbiolo",
                "Montepulciano"
        );

        FilteredList<String> filteredVarieties = new FilteredList<String>(wineVarieties);
        varietyDropdown.getEditor().textProperty().addListener(new InputFilterService(varietyDropdown, filteredVarieties));
        varietyDropdown.setItems(filteredVarieties);

        ObservableList<String> years = FXCollections.observableArrayList();
        for (Integer year = 1960; year <= 2024; year++) {
            years.add(year.toString());
        }

        FilteredList<String> filteredYearMin = new FilteredList<String>(years);
        yearMinDropdown.getEditor().textProperty().addListener(new InputFilterService(yearMinDropdown, filteredYearMin));
        yearMinDropdown.setItems(filteredYearMin);

        FilteredList<String> filteredYearMax = new FilteredList<String>(years);
        yearMaxDropdown.getEditor().textProperty().addListener(new InputFilterService(yearMaxDropdown, filteredYearMax));
        yearMaxDropdown.setItems(filteredYearMax);
    }
    /**
     * Configures filtered lists for editable dropdowns and sets up action events for updates.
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
                new Wine(3, "Cleanskin", "Pinot Noir", 2015, 15, "New Zealand", "Canterbury", "Cleanskin Winery", "", awards, List.of(), List.of(), "note", 1, 1),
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

        PriceCol.setCellValueFactory(wines ->{
            String price = "N/A";
            if (wines.getValue().getPrice() != 0) {
                price = String.format("%.2f", wines.getValue().getPrice());
            }
            return (ObservableValue<String>) new SimpleObjectProperty<String>(price);
        });
        PriceCol.setResizable(false);
        PriceCol.setReorderable(false);

        ScoreCol.setCellValueFactory(wines ->{
            List<Integer> scores = wines.getValue().getScores();
            if (scores.isEmpty()) {
                return new SimpleStringProperty("N/A");
            }
            Integer score = scores.stream().max(Integer::compareTo).get();
            return new SimpleStringProperty(score.toString());
        });
        ScoreCol.setResizable(false);
        ScoreCol.setReorderable(false);
    }

    /**
     * Collects and validates parameters from various UI fields.
     * <p>
     * Throws {@link InvalidParameterException} if any validation fails,
     * </p>
     * @return A {@code List<String>} of valid parameters.
     * @throws InvalidParameterException If validation fails.
     */
    @NotNull
    private List<String> collateParameters() throws InvalidParameterException{
        errorLabel.setVisible(false);
        List<String> parameters = new ArrayList<String>();
        Object country = countryDropdown.getValue();
        Object region = regionDropdown.getValue();
        Object variety = varietyDropdown.getValue();
        Object yearMin = yearMinDropdown.getValue();
        Object yearMax = yearMaxDropdown.getValue();
        String priceMin = priceMinField.getText();
        String priceMax = priceMaxField.getText();
        Object sortOption = sortByDropdown.getValue();
        String validCountry;
        String validRegion = null;
        String validVariety;
        List<String> yearRange;
        List<String> priceRange;

        try {
            parameters.add(String.valueOf(batchNumber));
            if (!searchField.getText().isBlank()) {
                parameters.add(searchField.getText());
            } else {
                parameters.add(null);
            }
            validCountry = tableViewService.validateCountry(country);
            if (validCountry != null) {
                validRegion = tableViewService.validateRegion(region, country.toString());
            }
            validVariety = tableViewService.validateVariety(variety);
            yearRange = tableViewService.validateYearRange(yearMin, yearMax);
            priceRange = tableViewService.validatePriceRange(priceMin, priceMax);
        } catch (InvalidParameterException e) {
            errorLabel.setVisible(true);
            errorLabel.setText(e.getMessage());
           throw new InvalidParameterException(e.getMessage());
        }

        parameters.add(validCountry);
        parameters.add(validRegion);
        parameters.add(validVariety);

        if (!yearRange.isEmpty()) {
            for (String year : yearRange) {
                parameters.add(year);
            }
        } else {
            parameters.add(null);
            parameters.add(null);
        }

        if (!priceRange.isEmpty()) {
            for (String price : priceRange) {
                parameters.add(price);
            }
        } else {
            parameters.add(null);
            parameters.add(null);
        }

        if (sortOption != null && sortOption.toString() != "None") {
            parameters.add(sortOption.toString());
        } else {
            parameters.add(null);
        }

        return parameters;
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

    public void onSearchPressed(ActionEvent actionEvent) {
        try {
            List<String> parameters = collateParameters();
            System.out.println(parameters);
        } catch (InvalidParameterException e) {

        }
    }
    public void onGetPreviousPressed(ActionEvent actionEvent) {
        batchNumber -= 1;
        getPreviousButton.setDisable(batchNumber == 1);
        // execute query with collated parameters
    }

    public void onGetNextPressed(ActionEvent actionEvent) {
        batchNumber += 1;
        getPreviousButton.setDisable(batchNumber == 1);
        // execute query with collated parameters
    }
}
