package seng202.team4.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Text;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.models.Wine;
import seng202.team4.services.*;
import seng202.team4.utils.History;
import seng202.team4.utils.HomePageMemento;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;

import java.net.URL;
import java.util.*;

public class TableViewController implements Initializable, Originator, Filters {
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
    @FXML
    private Text currentPageText;
    @FXML
    private Text finalPageText;
    @FXML private Button startButton;
    @FXML private Button endButton;
    private MainPageController mainPageController;
    private WineService wineService;
    private int batchNumber = 0;
    private boolean isNewSearch = false;
    private TableViewService tableViewService;
    private LocationService locationService;
    private FilterService filterService;
    private final ObservableList<String> sortByOptions = FXCollections.observableArrayList("None", "Vintage", "Price", "Score");
    private  ObservableList<Wine> wines;
    private int totalWinesPages;
    private int currentPage;
    private int startIndex;
    private int endIndex;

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
        filterService = new FilterService(this);
        wineService = new WineService();
        getPreviousButton.setDisable(true);
        startButton.setDisable(true);
        regionDropdown.setDisable(true);
        sortByDropdown.setItems(sortByOptions);
        filterService.addPriceFormatters();
        filterService.setFilteredLists();
        wines = FXCollections.observableArrayList(wineService.getBatch(filterService.collateParameters()));
        totalWinesPages = (int) Math.ceil(wines.size()/14.0);
        currentPage = 1;
        startIndex = 0;
        endIndex = Math.min(startIndex + 14, wines.size()-1);
        if (endIndex >= wines.size() - 1) {
            getNextButton.setDisable(true);
            endButton.setDisable(true);
        } else {
            getNextButton.setDisable(false);
            endButton.setDisable(false);
        }
        searchButton.setDefaultButton(true);
        setupRows();
        setupColumns();
        checkLastBatch();
        filterService.checkFilters();
        currentPageText.setVisible(false);
        updateFinalPageText(totalWinesPages);
        System.out.println(endIndex);
    }

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        mainPageController.setWines(wines);
    }

    public ComboBox<String> getCountryDropdown() {
        return countryDropdown;
    }

    public ComboBox<String> getRegionDropdown() {
        return regionDropdown;
    }

    public void setRegionDisabled(boolean state) {
        regionDropdown.setDisable(state);
    }

    public ComboBox<String> getVarietyDropdown() {
        return varietyDropdown;
    }

    public ComboBox<String> getYearMinDropdown() {
        return yearMinDropdown;
    }

    public ComboBox<String> getYearMaxDropdown() {
        return yearMaxDropdown;
    }

    public TextField getPriceMinField() {
        return priceMinField;
    }

    public TextField getPriceMaxField() {
        return priceMaxField;
    }

    public void setIsNewSearch(boolean state) {
        this.isNewSearch = state;
    }
    public Label getErrorLabel() {
        return errorLabel;
    }

    public void setErrorLabelVisibility(boolean state) {
        errorLabel.setVisible(state);
    }

    public int getBatchNumber() {
        return batchNumber;
    }

    public ComboBox getSortByDropdown() {
        return sortByDropdown;
    }

    public TextField getSearchField() {
        return searchField;
    }

    @Override
    public void saveState(){
        History.addMemento(new HomePageMemento(filterService.collateParameters(),"/fxml/table_view.fxml", TableViewController.class));
    }

    @Override
    public void restoreState(Memento memento) {
        HomePageMemento homePageMemento = (HomePageMemento) memento;
        List<String> parameters = homePageMemento.getSearchParameters();
        batchNumber = Integer.parseInt(parameters.getFirst());
        getPreviousButton.setDisable(batchNumber == 0);
        startButton.setDisable(batchNumber == 0);
        wines = FXCollections.observableArrayList(wineService.getBatch(parameters));
        mainPageController.setWines(wines);
        setupRows();
        checkLastBatch();
        if (!Objects.equals(parameters.get(1), null)) {
            searchField.setText(parameters.get(1));
        }
        if (!Objects.equals(parameters.get(2), "null")){
            countryDropdown.setValue(parameters.get(2));
        }
        if (!Objects.equals(parameters.get(3), "null")){
            regionDropdown.setValue(parameters.get(3));
        }
        if (!Objects.equals(parameters.get(4), "null")){
            varietyDropdown.setValue(parameters.get(4));
        }
        if (!Objects.equals(parameters.get(5), "null")){
            yearMinDropdown.setValue(parameters.get(5));
        }
        if (!Objects.equals(parameters.get(6), "null")){
            yearMaxDropdown.setValue(parameters.get(6));
        }
        if (!Objects.equals(parameters.get(7), "null")) {
            priceMinField.setText(parameters.get(7));
        }
        if (!Objects.equals(parameters.get(8), "null")) {
            priceMaxField.setText(parameters.get(8));
        }
        if (!Objects.equals(parameters.get(9), "null")) {
            sortByDropdown.setValue(parameters.get(9));
        }
        try {
            tableViewService.validateCountry(countryDropdown.getValue());
            regionDropdown.setDisable(countryDropdown.getValue() == null);
        } catch (InvalidParameterException e) {
            regionDropdown.setDisable(true);
        }
        searchField.requestFocus();
        searchField.positionCaret(searchField.getText().length());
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

        List<Wine> sublist = wines.subList(startIndex, endIndex);
        ObservableList<Wine> observableSublist = FXCollections.observableArrayList(sublist);
        mainTableView.setItems(observableSublist);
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
     * Handles the event when the "Add Entry" button is pressed.
     * Loads add entry view into {@link BorderPane} with corresponding fxml file path and its controller.
     */
    @FXML
    private void onAddEntryPressed() {
        saveState();
        mainPageController.launchAddEntryPage(-1);
    }
    @FXML
    public void onUploadSourcePressed() {
        // Not implemented for deliverable 2.
    }
    @FXML
    public void onResetFilters(ActionEvent actionEvent) {
        filterService.resetFilters();
        countryDropdown.setValue(null);
        regionDropdown.setDisable(true);
    }
    /**
     * Handles the action event when the "Search" button is pressed.
     * calls the execute search button.
     */
    public void onSearchPressed() {
        isNewSearch = true;
        executeSearch();
    }

    /**
     * Handles event when sortByDropdown value is updated by user.
     * Passes the sortByValue (corresponding to a database attribute) to wineService, which calls the
     * sortBy method in WineDAO.
     * @param actionEvent Event when user changes value of sortByDropdown
     */
    public void onSortBySelected(ActionEvent actionEvent) {
        String sortByValue = (String) sortByDropdown.getValue();
        //wines = FXCollections.observableArrayList(wineService.sortBy(sortByValue));

        switch(sortByValue) {
            case "Vintage":
                Collections.sort(wines, Comparator.comparing(Wine::getVintage));
                break;

            case "Price":
                Collections.sort(wines, Comparator.comparing(Wine::getPrice));
                break;

            case "Score":
                Collections.sort(wines, Comparator.comparing(Wine::getAverageScores));
                break;
        }
        setupRows();
    }

    public void onStartPressed(ActionEvent actionEvent) {
        /*batchNumber = 0;
        isNewSearch = false;
        getPreviousButton.setDisable(true);
        startButton.setDisable(true);
        executeSearch();*/
        currentPage = 1;
        updateCurrentPageText();
        startIndex = 0;
        endIndex = Math.min(startIndex + 14, wines.size()-1);
        getPreviousButton.setDisable(true);
        startButton.setDisable(true);
        getNextButton.setDisable(false);
        endButton.setDisable(false);
        setupRows();
    }

    /**
     * Handles the action event when the "Get Previous" button is pressed.
     * This method increments the batch number and updates the state of the "Get Previous" button based on the new
     * batch number. Then calls the execute search method.
     * @param actionEvent The action event triggered by the user pressing the "Get Previous" button.
     */
    public void onGetPreviousPressed(ActionEvent actionEvent) {
        /*batchNumber -= 1;
        isNewSearch = false;
        getPreviousButton.setDisable(batchNumber == 0);
        startButton.setDisable(batchNumber == 0);
        executeSearch();*/
        currentPage -= 1;
        updateCurrentPageText();
        startIndex -= 14;
        endIndex = startIndex + 14;
        getNextButton.setDisable(false);
        endButton.setDisable(false);
        if (startIndex != 0) {
            getPreviousButton.setDisable(false);
            startButton.setDisable(false);
        } else {
            getPreviousButton.setDisable(true);
            startButton.setDisable(true);
        }
        setupRows();
    }

    /**
     * Handles the action event when the "Get Next" button is pressed.
     * This method increments the batch number and updates the state of the "Get Previous" button based on the new
     * batch number. Then calls the execute search method.
     * @param actionEvent The action event triggered by the user pressing the "Get Next" button.
     */
    public void onGetNextPressed(ActionEvent actionEvent) {
        currentPage += 1;
        updateCurrentPageText();
        startIndex += 14;
        endIndex = Math.min(startIndex + 14, wines.size()-1);
        getPreviousButton.setDisable(false);
        startButton.setDisable(false);
        if (endIndex >= wines.size()-1) {
            getNextButton.setDisable(true);
            endButton.setDisable(true);
        }
        setupRows();
        System.out.println(endIndex);
    }

    public void onEndPressed(ActionEvent actionEvent) {
        currentPage = totalWinesPages;
        updateCurrentPageText();
        startIndex = wines.size() -15;
        endIndex = wines.size()-1;
        getPreviousButton.setDisable(false);
        startButton.setDisable(false);
        getNextButton.setDisable(true);
        endButton.setDisable(true);
        setupRows();
    }

    private void updateCurrentPageText() {
        currentPageText.setText(String.valueOf(currentPage));
        if (currentPageText.getText().equals("1")) {
            currentPageText.setVisible(false);
        } else {
            currentPageText.setVisible(true);
        }
    }

    private void updateFinalPageText(int pages) {
        finalPageText.setText(String.valueOf(pages));
    }

    /**
     * Gets the filter/search parameters and then calls getBatch
     * Call this method after a filter has been applied to update the table view
     */
    public void executeSearch() {
        try {
            List<String> parameters = filterService.collateParameters();
/*            if (isNewSearch) {
                batchNumber = 0;
                parameters = collateParameters();
                isNewSearch = false;
                getPreviousButton.setDisable(true);
                startButton.setDisable(true);
                totalWinesPages = (int) Math.ceil(wines.size()/14);
                updateFinalPageText(totalWinesPages);
            }*/
            wines = FXCollections.observableArrayList(wineService.getBatch(parameters));

            mainPageController.setWines(wines);
            startIndex = 0;
            endIndex = Math.min(startIndex + 14, wines.size()-1);
            setupRows();
            currentPage = 1;
            updateCurrentPageText();
            totalWinesPages = (int) Math.ceil(wines.size()/14.0);
            updateFinalPageText(totalWinesPages);
            startButton.setDisable(true);
            getPreviousButton.setDisable(true);
            if (endIndex >= wines.size() - 1) {
                getNextButton.setDisable(true);
                endButton.setDisable(true);
            } else {
                getNextButton.setDisable(false);
                endButton.setDisable(false);
            }
            System.out.println(endIndex);
            /*checkLastBatch();*/
        } catch (InvalidParameterException e) {
            log.error("Error occurred when searching", e);
        }
    }

    /**
     * If the table displays the last batch, method disables get next button,
     * and enables it if there are more pages to view.
     */
    public void checkLastBatch() {
        batchNumber += 1;
        List<String> parameters = filterService.collateParameters();
        if (!wineService.getBatch(parameters).isEmpty()) {
            getNextButton.setDisable(false);
            endButton.setDisable(false);
            batchNumber -= 1;
            return;  // Another page is available to view
        } else {
            getNextButton.setDisable(true);
            endButton.setDisable(true);
        }
        batchNumber -= 1;
    }


    /**
     * method called by button 'Visualise', and launches the graph tab
     */
    @FXML
    public void graphResults(ActionEvent actionEvent) {
        mainPageController.setMainDisplay("/fxml/data_visualisation.fxml", DataVisualisationController.class);
    }
}