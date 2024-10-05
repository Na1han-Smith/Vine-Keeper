package seng202.team4.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jetbrains.annotations.NotNull;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.models.Wine;
import seng202.team4.services.LocationService;
import seng202.team4.services.TableViewService;
import seng202.team4.services.WineService;

import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.UnaryOperator;
import java.util.logging.Level;
import java.util.logging.Logger;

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
    private int batchNumber = 0;
    private TableViewService tableViewService;
    private LocationService locationService;
    private final ObservableList<String> sortByOptions = FXCollections.observableArrayList("None", "Vintage", "Price", "Score");
    private  ObservableList<Wine> wines;
    private Desktop desktop = Desktop.getDesktop();
    private String[] headerFields = new String[0];;

    /**
     * Initializes the controller class. This method is called automatically after the FXML file has been loaded.
     * It sets up the services required for the table view, initializes the UI components, and configures the state of
     * various controls. This includes disabling the "Get Previous" button and region dropdown, setting up the sort
     * options, applying price formatters, and populating the wine list with the initial batch of wines based on
     * the collated parameters. Additionally, it marks the search button as the default button and configures the rows
     * and columns of the table view.
     * @param url The URL location of the FXML file that was loaded.
     * @param resourceBundle The resource bundle used to localize the FXML file.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        tableViewService = new TableViewService(new LocationService(), new WineService());
        locationService = new LocationService();
        wineService = new WineService();
        getPreviousButton.setDisable(true);
        regionDropdown.setDisable(true);
        sortByDropdown.setItems(sortByOptions);
        addPriceFormatters();
        setFilteredLists();
        wines = FXCollections.observableArrayList(wineService.getBatch(collateParameters()));
        searchButton.setDefaultButton(true);
        setupRows();
        setupColumns();
        checkLastBatch();
        checkFilters();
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
        countryDropdown.getEditor().textProperty().addListener(new InputFilterController(countryDropdown, filteredCountries));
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
            regionDropdown.getEditor().textProperty().addListener(new InputFilterController(regionDropdown, filteredRegions));
            regionDropdown.setItems(filteredRegions);
        });
        ObservableList<String> wineVarieties = FXCollections.observableArrayList(wineService.getVarieties());
        FilteredList<String> filteredVarieties = new FilteredList<String>(wineVarieties);
        varietyDropdown.getEditor().textProperty().addListener(new InputFilterController(varietyDropdown, filteredVarieties));
        varietyDropdown.setItems(filteredVarieties);

        ObservableList<String> years = FXCollections.observableArrayList(wineService.getVintageRange());
        FilteredList<String> filteredYearMin = new FilteredList<String>(years);
        yearMinDropdown.getEditor().textProperty().addListener(new InputFilterController(yearMinDropdown, filteredYearMin));
        yearMinDropdown.setItems(filteredYearMin);

        FilteredList<String> filteredYearMax = new FilteredList<String>(years);
        yearMaxDropdown.getEditor().textProperty().addListener(new InputFilterController(yearMaxDropdown, filteredYearMax));
        yearMaxDropdown.setItems(filteredYearMax);
    }
    /**
     * Configures filtered lists for editable dropdowns and sets up action events for updates.
     */
    private void setupRows() {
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
        mainTableView.setItems(wines);
    }

    /**
     * Sets up columns with the values which they will be getting
     */
    private void setupColumns() {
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
            return new SimpleStringProperty(price);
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
     * Throws {@link InvalidParameterException} if any validation fails,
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
            parameters.addAll(yearRange);
        } else {
            parameters.add(null);
            parameters.add(null);
        }
        if (!priceRange.isEmpty()) {
            parameters.addAll(priceRange);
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

    /**
     * Creates a file chooser to open files of type *.csv, then passes the file into processCSV().
     */
    @FXML
    public void onUploadSourcePressed() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open CSV");
        FileChooser.ExtensionFilter csvFilter = new FileChooser.ExtensionFilter("CSV files (*.csv)", "*.csv");
        fileChooser.setSelectedExtensionFilter(csvFilter);
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));

        // Open file chooser
        File file = fileChooser.showOpenDialog(mainPageController.getStage());
        if (file != null) {
            processCSV(file);
        }

    }

    /**
     * Processes CSV file. Work in progress.
     * @param file The chosen .csv file
     */
    private void processCSV(File file) {
        // TEST CODE
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String headerLine = reader.readLine();
                    
            if (headerLine != null) {
                this.headerFields = headerLine.split(",");
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/csv_column_select.fxml"));
            AnchorPane root = loader.load();

            Stage popupStage = new Stage();

            CSVColumnMatchController columnMatchController = loader.getController();
            columnMatchController.init(headerFields);

            Scene scene = new Scene(root);
            popupStage.setScene(scene);
            popupStage.setResizable(false);
            popupStage.setTitle("Vinekeeper - Import CSV");
            javafx.scene.image.Image icon = new Image(getClass().getResourceAsStream("/images/vk-icon.png"));
            popupStage.getIcons().add(icon);
            popupStage.show();

//            columnMatchController.start(new Stage(), headerFields);
//            columnMatchController.setHeaderFields(headerFields);

        } catch (IOException ex) {
            Logger.getLogger(TableViewController.class.getName()).log(Level.SEVERE, "Error processing CSV file", ex);
        }
    }

    /**
     * Opens a pop-up window to confirm which fields to import from the CSV file.
     * @param headerFields List of all header field names on the CSV
     */
    private void confirmFieldOrder(String[] headerFields) {
        // To be implemented
    }

    /**
     * Handles the action event when the "Search" button is pressed.

     * This method collates the necessary parameters for searching the wine data and retrieves the matching batch of wines
     * using the {@link WineService}. The retrieved wines are displayed by setting up the rows in the UI. If an error
     * occurs during the search due to invalid parameters, an error message is logged.
     */
    public void onSearchPressed() {
        try {
            List<String> parameters = collateParameters();
            wines = FXCollections.observableArrayList(wineService.getBatch(parameters));
            setupRows();
            checkLastBatch();
        } catch (InvalidParameterException e) {
            log.error("Error occurred when searching", e);
        }
    }

    /**
     * Handles event when sortByDropdown value is updated by user.
     * Passes the sortByValue (corresponding to a database attribute) to wineService, which calls the
     * sortBy method in WineDAO.
     * @param actionEvent Event when user changes value of sortByDropdown
     */
    public void onSortBySelected(ActionEvent actionEvent) {
        String sortByValue = (String) sortByDropdown.getValue();
        wines = FXCollections.observableArrayList(wineService.sortBy(sortByValue));
        setupRows();
    }

    /**
     * Handles the action event when the "Get Previous" button is pressed.
     * This method decrements the batch number and updates the state of the "Get Previous" button based on the new
     * batch number. It then collates the necessary parameters for querying the wine data and retrieves the previous
     * batch of wines using the {@link WineService}. The retrieved wines are displayed by setting up the rows in the UI.
     * @param actionEvent The action event triggered by the user pressing the "Get Previous" button.
     */
    public void onGetPreviousPressed(ActionEvent actionEvent) {
        batchNumber -= 1;
        getPreviousButton.setDisable(batchNumber == 0);
        List<String> parameters = collateParameters();
        wines = FXCollections.observableArrayList(wineService.getBatch(parameters));
        setupRows();
        // execute query with collated parameters
        checkLastBatch();
    }

    /**
     * Handles the action event when the "Get Next" button is pressed.
     * This method increments the batch number and updates the state of the "Get Previous" button based on the new
     * batch number. It then collates the necessary parameters for querying the wine data and retrieves the next batch
     * of wines using the WineService. The retrieved wines are displayed by setting up the rows in the UI.
     * @param actionEvent The action event triggered by the user pressing the "Get Next" button.
     */
    public void onGetNextPressed(ActionEvent actionEvent) {
        batchNumber += 1;
        getPreviousButton.setDisable(batchNumber == 0);
        List<String> parameters = collateParameters();
        wines = FXCollections.observableArrayList(wineService.getBatch(parameters));
        setupRows();
        // execute query with collated parameters
        checkLastBatch();
    }

    /**
     * If the table displays the last batch, method disables get next button,
     * and enables it if there are more pages to view.
     * @return true if user is on the last batch on wines, otherwise false.
     */
    public boolean checkLastBatch() {
        batchNumber += 1;
        List<String> parameters = collateParameters();
        if (wineService.getBatch(parameters).size() != 0) {
            getNextButton.setDisable(false);
            batchNumber -= 1;
            return false;  // Another page is available to view
        } else {
            getNextButton.setDisable(true);
        }
        batchNumber -= 1;
        return true;  // User is on the last batch
    }

    /**
     * Creates action events for filters, and executes
     */
    public void checkFilters() {
        countryDropdown.setOnAction(event -> {applyCountryFilters();});
        regionDropdown.setOnAction(event -> {onSearchPressed();});
        varietyDropdown.setOnAction(event -> onSearchPressed());
        yearMinDropdown.setOnAction(event -> onSearchPressed());
        yearMaxDropdown.setOnAction(event -> onSearchPressed());
    }

    public void applyCountryFilters() {
        regionDropdown.setDisable(true);
        regionDropdown.setValue(null);
        varietyDropdown.setValue(null);
        yearMinDropdown.setValue(null);
        yearMaxDropdown.setValue(null);
        onSearchPressed();
        // Get Regions for the selected Country
        try {
            tableViewService.validateCountry(countryDropdown.getValue());
            regionDropdown.setDisable(false);
            ObservableList<String> regions = FXCollections.observableArrayList(locationService.getRegions(countryDropdown.getEditor().getText()));
            FilteredList<String> filteredRegions = new FilteredList<String>(regions);
            regionDropdown.getEditor().textProperty().addListener(new InputFilterController(regionDropdown, filteredRegions));
            regionDropdown.setItems(filteredRegions);
        } catch (InvalidParameterException e) {
            regionDropdown.setDisable(true);
        }
    }
}