package seng202.team4.gui;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.text.Text;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import kotlin.collections.UCollectionsKt;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.models.Wine;
import seng202.team4.services.*;
import seng202.team4.utils.History;
import seng202.team4.utils.HomePageMemento;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;

import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for the table view of wines in the VineKeeper application.
 * This class manages the display, filtering, and navigation of wine data in a tabular format.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class TableViewController implements Initializable, Originator, Filters {
    private static final Logger log = LogManager.getLogger(TableViewController.class);
    @FXML
    private Button getNextButton;
    @FXML
    private Button getPreviousButton;
    @FXML
    private TextField searchField;
    @FXML
    private Button searchButton;
    @FXML
    private ComboBox<String> sortByDropdown;
    @FXML
    private Button uploadSourceButton;
    @FXML
    private Button addEntryButton;
    @FXML
    private ComboBox<String> countryDropdown;
    @FXML
    private ComboBox<String> regionDropdown;
    @FXML
    private ComboBox<String> varietyDropdown;
    @FXML
    private ComboBox<String> yearMinDropdown;
    @FXML
    private ComboBox<String> yearMaxDropdown;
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
    @FXML
    private Text currentPageText;
    @FXML
    private Button startButton;
    @FXML
    private Button endButton;
    private MainPageController mainPageController;
    private WineService wineService;
    private boolean isNewSearch = false;
    private TableViewService tableViewService;
    private LocationService locationService;
    private FilterService filterService;
    private final ObservableList<String> sortByOptions =
            FXCollections.observableArrayList("None", "Vintage (Low to High)","Vintage (High to Low)",
                    "Price (Low to High)", "Price (High to Low)", "Score (Low to High)", "Score (High to Low)");
    private  ObservableList<Wine> wines;
    private Desktop desktop = Desktop.getDesktop();
    private List<String> headerFields = new ArrayList<>();
    private int totalWinesPages;
    private double pageSize = 14.0;
    private int startIndex;
    private int endIndex;
    private boolean sorted = false;
    private int searchNumber = 0;
    private List<String> previousParameters = new ArrayList<>();


    /**
     * Initialises the controller class. This method is called automatically after the FXML file has been loaded.
     * It sets up the services required for the table view, initialises the UI components, and configures the state of
     * various controls. This includes disabling the "Get Previous" button and region dropdown, and populating the wine
     * list with the initial batch of wines based on the collated parameters.
     * @param url The URL location of the FXML file that was loaded.
     * @param resourceBundle The resource bundle used to localize the FXML file.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        tableViewService = new TableViewService(new LocationService(), new WineService());
        locationService = new LocationService();
        filterService = new FilterService(this);
        wineService = new WineService();

        searchField.setText("");
        countryDropdown.setValue("");
        regionDropdown.setValue("");
        varietyDropdown.setValue("");
        yearMinDropdown.setValue("");
        yearMaxDropdown.setValue("");
        regionDropdown.setDisable(true);
        sortByDropdown.setItems(sortByOptions);
        filterService.addPriceFormatters();
        filterService.addYearFormatters();
        filterService.setFilteredLists();

        wines = FXCollections.observableArrayList();

        searchButton.setDefaultButton(true);
        setupColumns();
        filterService.checkFilters();

        preventSpaceAutoComplete(countryDropdown);
        preventSpaceAutoComplete(regionDropdown);
        preventSpaceAutoComplete(varietyDropdown);
    }

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        if (mainPageController.getWines() == null) {
            executeSearch();
            mainPageController.setWines(wines);
        } else {
            wines = mainPageController.getWines();
            startIndex = 0;
            updateFinalPageText();
            setupRows();
        }
    }

    @Override
    public ComboBox<String> getCountryDropdown() {
        return countryDropdown;
    }

    @Override
    public ComboBox<String> getRegionDropdown() {
        return regionDropdown;
    }

    @Override
    public void setRegionDisabled(boolean state) {
        regionDropdown.setDisable(state);
    }

    @Override
    public ComboBox<String> getVarietyDropdown() {
        return varietyDropdown;
    }

    @Override
    public ComboBox<String> getYearMinDropdown() {
        return yearMinDropdown;
    }

    @Override
    public ComboBox<String> getYearMaxDropdown() {
        return yearMaxDropdown;
    }

    @Override
    public TextField getPriceMinField() {
        return priceMinField;
    }

    @Override
    public TextField getPriceMaxField() {
        return priceMaxField;
    }

    @Override
    public Label getErrorLabel() {
        return errorLabel;
    }

    @Override
    public void setErrorLabelVisibility(boolean state) {
        errorLabel.setVisible(state);
    }


    public ComboBox<String> getSortByDropdown() {
        return sortByDropdown;
    }

    public TextField getSearchField() {
        return searchField;
    }

     /**
     * Saves the current state of the filters and search parameters to history.
     */
    @Override
    public void saveState(){
        try {
            History.addMemento(new HomePageMemento(filterService.collateParameters(),"/fxml/table_view.fxml", TableViewController.class, startIndex, wines));
        } catch (InvalidParameterException e){
            log.info("User entered at least 1 invalid parameter " + e.getMessage());
        }
    }

    /**
     * Restores the state of the filters and search parameters from a given Memento object.
     * @param memento The memento containing the saved state.
     */
    @Override
    public void restoreState(Memento memento) {
        HomePageMemento homePageMemento = (HomePageMemento) memento;
        List<String> parameters = homePageMemento.getSearchParameters();
        wines = FXCollections.observableArrayList(homePageMemento.getWines());

        filterService.detachFilterListeners();

        filterService.restoreFilters(parameters);
        if (!Objects.equals(parameters.get(0), null)) {
            searchField.setText(parameters.get(0));
        }
        if (!Objects.equals(parameters.get(8), "null")) {
            sortByDropdown.setValue(parameters.get(9));
        }
        if (Objects.equals(parameters.get(1), null)) {
            regionDropdown.setDisable(true);
        }
        searchField.requestFocus();
        searchField.positionCaret(searchField.getText().length());
        startIndex = homePageMemento.getStartIndex();

        updateFinalPageText();

        filterService.checkFilters();
        setupRows();

    }

    /**
     * Prevents the ComboBox from auto-completing when the space key is pressed.
     * This method applies a custom skin to the ComboBox, which filters out the space key event
     * to avoid triggering auto-complete when the user presses the space key.
     * @param comboBox the ComboBox to apply the space key prevention behavior to.
     */
    private void preventSpaceAutoComplete(ComboBox<String> comboBox) {
        ComboBoxListViewSkin<String> comboBoxListViewSkin = new ComboBoxListViewSkin<>(comboBox);
        comboBoxListViewSkin.getPopupContent().addEventFilter(KeyEvent.ANY, (event) -> {
            if (event.getCode() == KeyCode.SPACE) {
                event.consume();
            }
        });
        comboBox.setSkin(comboBoxListViewSkin);
    }

    /**
     * Configures filtered lists for editable dropdowns and sets up action events for updates.
     */
    private void setupRows() {
        mainTableView.setRowFactory(tv -> {
            TableRow<Wine> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (! row.isEmpty())) {
                    saveState();
                    Wine rowData = row.getItem();
                    mainPageController.optionsBar.setVisible(false);
                    mainPageController.setWine(rowData);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                }
            });
            return row;
        });

        updateNavigationState();
        updateCurrentPageText();

        if (sorted) {
            sortBy(sortByDropdown.getValue());
        }
/*        if (wines.isEmpty()) {
            mainTableView.setItems(FXCollections.observableArrayList());
            return;
        }*/

        List<Wine> sublist = wines.subList(startIndex, endIndex);
        ObservableList<Wine> observableSublist = FXCollections.observableArrayList(sublist);
        mainTableView.setItems(observableSublist);
    }

    /**
     * Sets up the columns for the table view with appropriate value factories.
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
     * Handles the event when the "Add Entry" button is pressed.
     * Loads add entry view into {@link BorderPane} with corresponding fxml file path and its controller.
     */
    @FXML
    private void onAddEntryPressed() {
        saveState();
        mainPageController.launchAddEntryPage(-1);
    }


    /**
     * Creates a file chooser to open files of type *.csv, then passes the chosen CSV file into processCSV().
     */
    @FXML
    public void onUploadSourcePressed() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open CSV");
        FileChooser.ExtensionFilter csvFilter = new FileChooser.ExtensionFilter("CSV files (*.csv)", "*.csv");
        fileChooser.getExtensionFilters().add(csvFilter);
        fileChooser.setSelectedExtensionFilter(csvFilter);
        fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));

        // Open file chooser
        File file = fileChooser.showOpenDialog(mainPageController.getStage());
        if (file != null) {
            processCSV(file);
        }

    }

    /**
     * Creates an instance of CSVColumnMatchController, which handles CSV column matching in a separate popup window.
     * Called by onUploadSourcePressed().
     * @param file The chosen .csv file
     */
    private void processCSV(File file) {
        // TEST CODE
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String headerLine = reader.readLine();

            if (headerLine != null) {
                this.headerFields = List.of(headerLine.split(","));
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/csv_column_select.fxml"));
            AnchorPane root = loader.load();
            String line1 = reader.readLine();
            // Get first line
            if (line1 != null) {
                line1Data = line1.split(",");
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/csv_column_select.fxml"));
            AnchorPane root = loader.load();

            Stage popupStage = new Stage();

            CSVColumnMatchController columnMatchController = loader.getController();
            columnMatchController.init(headerFields, file, wineService);

            CSVColumnMatchController columnMatchController = new CSVColumnMatchController();
            columnMatchController.setHeaderFields(headerFields);
            columnMatchController.start(new Stage(), headerFields);

            Stage popupStage = new Stage();

            CSVColumnMatchController columnMatchController = loader.getController();
            columnMatchController.init(headerFields, file, wineService);

            Scene scene = new Scene(root);
            popupStage.setScene(scene);
            popupStage.setResizable(false);
            popupStage.setTitle("Vinekeeper - Import CSV");
            javafx.scene.image.Image icon = new Image(getClass().getResourceAsStream("/images/vk-icon.png"));
            popupStage.getIcons().add(icon);
            popupStage.show();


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
     * Resets the filters to their default values and refreshes the table view.
     * @param actionEvent The action event triggered by the reset filters button.
     */
    @FXML
    public void onResetFilters(ActionEvent actionEvent) {
        filterService.detachFilterListeners();

        sorted = false;
        sortByDropdown.setValue("None");
        filterService.resetFilters();
        //countryDropdown.setValue("Any Country");
        //regionDropdown.setDisable(true);
        executeSearch();

        filterService.checkFilters();
    }

    /**
     * Handles the action event when the "Search" button is pressed.
     * calls the execute search button.
     */
    public void onSearchPressed() {
        executeSearch();
    }

    /**
     * Handles event when sortByDropdown value is updated by user.
     * Passes the sortByValue (corresponding to a database attribute) to wineService, which calls the
     * sortBy method in WineDAO.
     * @param actionEvent Event when user changes value of sortByDropdown
     */
    public void onSortBySelected(ActionEvent actionEvent) {
        sorted = true;
        setupRows();
    }

    /**
     * Navigates to the start of the wine list.
     * @param actionEvent The action event triggered by the user pressing the "Start" button.
     */
    public void onStartPressed(ActionEvent actionEvent) {
        startIndex = 0;
        setupRows();
    }

    /**
     * Handles the action event when the "Get Previous" button is pressed.
     * This method increments the batch number and updates the state of the "Get Previous" button based on the new
     * batch number. Then calls the execute search method.
     * @param actionEvent The action event triggered by the user pressing the "Get Previous" button.
     */
    public void onGetPreviousPressed(ActionEvent actionEvent) {
        startIndex -= pageSize;
        setupRows();
    }

    /**
     * Handles the action event when the "Get Next" button is pressed.
     * This method increments the batch number and updates the state of the "Get Previous" button based on the new
     * batch number. Then calls the execute search method.
     * @param actionEvent The action event triggered by the user pressing the "Get Next" button.
     */
    public void onGetNextPressed(ActionEvent actionEvent) {
        startIndex += pageSize;
        setupRows();
    }

    /**
     * Navigates to the end of the wine list.
     * @param actionEvent The action event triggered by the user pressing the "End" button.
     */
    public void onEndPressed(ActionEvent actionEvent) {
        if (wines.size() % pageSize == 0) {
            startIndex = (int) (wines.size() - pageSize);
        } else {
            startIndex = (int) (wines.size() - (wines.size() % pageSize));
        }
        setupRows();
    }

    /**
     * Sorts the wine list based on the selected sorting criteria.
     * @param sortByValue The selected sorting criteria.
     */
    private void sortBy(String sortByValue) {
        switch(sortByValue) {
            case "None":
                wines.sort(Comparator.comparing(Wine::getId));
                sorted = false;
                break;

            case "Vintage (Low to High)":
                wines.sort(Comparator.comparing(Wine::getVintage));
                break;

            case "Vintage (High to Low)":
                wines.sort(Comparator.comparing(Wine::getVintage, Comparator.reverseOrder()));
                break;

            case "Price (Low to High)":
                wines.sort(Comparator.comparing(Wine::getPrice));
                int i = 0;
                int firstVal = 0;


                while (i < wines.size()) {
                    if (wines.get(i).getPrice() == 0.0) {
                        i++;
                    } else {
                        firstVal = i;
                        i += wines.size();
                    }
                }

                List<Wine> bad = wines.subList(0, firstVal);
                List<Wine> good = wines.subList(firstVal, wines.size());

                ArrayList<Wine> goodList = new ArrayList<>();
                goodList.addAll(good);
                goodList.addAll(bad);

                //wines = FXCollections.observableArrayList(goodList);
                wines.setAll(goodList);
                break;

            case "Price (High to Low)":
                wines.sort(Comparator.comparing(Wine::getPrice, Comparator.reverseOrder()));
                break;

            case "Score (Low to High)":
                wines.sort(Comparator.comparing(wine -> wine.getScores().stream().max(Integer::compare).orElse(0)));
                int j = 0;
                int firstValS = 0;

                while (j < wines.size()) {
                    if (wines.get(j).getAverageScores() == 0) {
                        j++;
                    } else {
                        firstValS = j;
                        j += wines.size();
                    }
                }

                List<Wine> badS = wines.subList(0, firstValS);
                List<Wine> goodS = wines.subList(firstValS, wines.size());

                ArrayList<Wine> goodListS = new ArrayList<>();
                goodListS.addAll(goodS);
                goodListS.addAll(badS);

                //wines = FXCollections.observableArrayList(goodListS);
                wines.setAll(goodListS);
                break;

            case "Score (High to Low)":
                wines.sort(Comparator.comparing(wine -> wine.getScores().stream().max(Integer::compare).orElse(0), Comparator.reverseOrder()));
                break;
        }
    }

    /**
     * Updates the navigation state of the table view based on the current index.
     */
    private void updateNavigationState() {
        endIndex = (int) Math.min(startIndex + pageSize, wines.size());

        getPreviousButton.setDisable(startIndex == 0);
        startButton.setDisable(startIndex == 0);
        getNextButton.setDisable(endIndex == wines.size());
        endButton.setDisable(endIndex == wines.size());
    }

    /**
     * Updates the current page text displayed in the UI.
     */
    private void updateCurrentPageText() {
        currentPageText.setText("Page: " + String.valueOf((int) (startIndex / pageSize)+1));
    }

    /**
     * Updates the final page text based on the total number of pages.
     */
    private void updateFinalPageText() {
        if (wines.size() == 0) {
            totalWinesPages = 1;
        } else
            totalWinesPages = (int) Math.ceil(wines.size() / pageSize);
        endButton.setText(String.valueOf(totalWinesPages));
    }


    /**
     * Gets the filter/search parameters and then calls getBatch
     * Call this method after a filter has been applied to update the table view
     */
    @Override
    public void executeSearch() {
        try {
            List<String> parameters = filterService.collateParameters();
            if (!parameters.equals(previousParameters)) {
                //wines = FXCollections.observableArrayList(wineService.getBatch(parameters));
                wines.setAll((wineService.getBatch(parameters)));
                mainPageController.setCurrentWines(wines);
                mainPageController.setParameters(parameters);
                startIndex = 0;
                updateFinalPageText();
                setupRows();
                previousParameters = parameters;
            }

        } catch (InvalidParameterException e) {
            log.info("User entered at least 1 invalid parameter " + e.getMessage());
        }
    }

    /**
     * Method to handle changes in the filter selection.
     * It checks if the filter parameters have changed from the previous state, and if so,
     * it triggers a search based on the new parameters.
     * @throws InvalidParameterException if any filter parameters are invalid.
     */
    public void onFilterChange() {
        try {
            List<String> currentParameters = filterService.collateParameters();

            if (!currentParameters.equals(previousParameters)) {
                // Only execute a search if there are changes
                executeSearch();
            }
        } catch (InvalidParameterException e) {
            // Handle validation errors if necessary
            log.error("Error occurred when searching due to invalid parameters", e);
        }
    }


    /**
     * Called by button 'Visualise', launches the graph tab
     */
    @FXML
    public void graphResults(ActionEvent actionEvent) {
        mainPageController.setMainDisplay("/fxml/data_visualisation.fxml", DataVisualisationController.class);
    }
}