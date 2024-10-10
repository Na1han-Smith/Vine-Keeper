package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.models.Wine;
import seng202.team4.services.*;
import seng202.team4.utils.*;
import javafx.scene.chart.XYChart;
import java.net.URL;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class DataVisualisationController implements Initializable, Originator, Filters {
    private static final Log log = LogFactory.getLog(DataVisualisationController.class);
    @FXML
    public TextField inputPage;
    @FXML
    public Label totalPageLabel;
    @FXML
    private ScatterChart<String, Number> scatterChart;
    @FXML
    private CategoryAxis distributionLabelX;
    @FXML
    private NumberAxis distributionLabelY;
    @FXML
    private CategoryAxis pickerLabelX;
    @FXML
    private NumberAxis pickerLabelY;
    @FXML
    private Tab distributionTab;
    @FXML
    private Tab pickerTab;
    @FXML
    private TabPane tabPane;
    @FXML
    private BarChart<String, Number> barChart;
    @FXML
    private ComboBox<String> categorySelector;
    @FXML
    private ComboBox<String> numericSelector;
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
    private Button previousButton;
    @FXML
    private Button nextButton;
    private ObservableList<Wine> wines;
    private int batchNumber = 0;
    private boolean isNewSearch = false;
    private  MainPageController mainPageController;
    private WineService wineService;
    private FilterService filterService;
    private ObservableList<String> numericOptions;
    private ObservableList<String> categoryOptions;
    private HashMap<String, Integer> distributionData;
    private int currentIndexAvg;
    private int endIndexAvg;
    private int currentIndex;
    private int endIndex;
    private int lastPageNumber;
    private final int NUM_CATEGORIES = 10;
    Map<String, Map<String, List<Wine>>> wineCategories;

    /**
     * Initializes the controller class. This method is called automatically after the FXML file has been loaded.
     * It sets up the services required for the table view, initializes the UI components, and configures the state of
     * various controls.
     * @param url The URL location of the FXML file that was loaded.
     * @param resourceBundle The resource bundle used to localize the FXML file.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        filterService = new FilterService(this);
        wineService = new WineService();
        filterService.addPriceFormatters();
        filterService.setFilteredLists();
        filterService.checkFilters();
        distributionData = new HashMap<>();
        wineCategories = new HashMap<>();
        previousButton.setDisable(true);
        setupAxisSelectors();
    }

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        wines = mainPageController.getWines();
    }

    /**
     * Sets up the axis selectors for the data visualization by initializing
     * the ComboBoxes with available options and adding action events for user
     * interaction.
     */
    public void setupAxisSelectors() {
        // setup observable list of options
        numericOptions = FXCollections.observableArrayList("Score", "Price");
        categoryOptions = FXCollections.observableArrayList("Country", "Region", "Variety", "Winery");
        // Add the options to the ComboBoxes
        numericSelector.setItems(numericOptions);
        categorySelector.setItems(categoryOptions);
        // Add actionEvents to ComboBoxes
        numericSelector.setOnAction(event -> executeGraphs());
        categorySelector.setOnAction(event -> executeGraphs());
        // Give tab pane and action event to set up graphs on tab change
        tabPane.getSelectionModel().selectedItemProperty().addListener((observable, oldTab, newTab) -> {
            executeGraphs();
        });
    }

    /**
     * Alters the options available in the category selector based on the currently
     * selected country in the country dropdown.
     */
    public void alterCategoryOptions() {
        // Treat null value of countryDropdown as "Any Country"
        String country = countryDropdown.getValue() == null ? "Any Country" : countryDropdown.getValue();
        String currentCategory = categorySelector.getValue();

        if (!country.equals("Any Country")) {
            categoryOptions = FXCollections.observableArrayList("Region", "Variety", "Winery");
            if ("Country".equals(currentCategory)) {
                categorySelector.setValue("Region");
            }
        } else {
            categoryOptions = FXCollections.observableArrayList("Country", "Region", "Variety", "Winery");
        }
        categorySelector.setItems(categoryOptions);
        // If no specific country is selected, retain the previous selection
        if (!"Country".equals(currentCategory)) {
            categorySelector.setValue(currentCategory);
        }
    }

    /**
     * method called from filter service, alter categories before executing graphs
     */
    @Override
    public void executeSearch() {
        alterCategoryOptions();
        executeGraphs();
    }

    /**
     * runs the executions of getting data, graphing data and initialize age setup
     */
    public void executeGraphs() {
        if ((categorySelector.getValue() != null) && (numericSelector.getValue() != null)) {
            executeBatch();
            executeAverages();
            initializePages();
            if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
                initializeScatterChart();
            } else if (tabPane.getSelectionModel().getSelectedItem() == distributionTab) {
                initializeBarChart();
            }
        }
    }

    /**
     * gets a list of wines from using getBatch and then runs getWineCategory to create map
     */
    public void executeBatch() {
        try {
            List<String> parameters = filterService.collateParameters();
            wines = FXCollections.observableArrayList(wineService.getBatch(parameters));
            mainPageController.setWines(wines);
            getWineCategories();
        } catch (InvalidParameterException e) {
            log.error("Error occurred when searching", e);
        }
    }

    public void executeAverages() {
        String axisX = categorySelector.getValue();
        String axisY = numericSelector.getValue();
        List<String> axisFields = Arrays.asList(axisX, axisY);
        try {
            List<String> parameters = filterService.collateParameters();
            distributionData = wineService.getAverageBatch(parameters, axisFields);
        } catch (InvalidParameterException e) {
            log.error("Error occurred when searching", e);
        }
    }

    public void initializePages() {
        currentIndexAvg = 0;
        currentIndex = 0;
        endIndexAvg = distributionData.size() - 1;
        endIndex = wineCategories.size() - 1;
        inputPage.setOnKeyPressed(event -> {
            // Check if the Enter key is pressed
            if (event.getCode() == KeyCode.ENTER) {
                handlePageInput();
            }
        });
        updatePageNumbers();
    }

    public void handlePageInput() {
        String inputText = inputPage.getText();
        // Check if the input is a valid integer
        if (isInteger(inputText)) {
            int newPage = Integer.parseInt(inputText);
            if (newPage <= 0) {
                newPage = 1;
            } else if (newPage > lastPageNumber) {
                newPage = lastPageNumber;
            }
            inputPage.setText(String.valueOf(newPage));
            updateCurrentIndex(newPage);
            updatePageNumbers();
            updateGraphs();
        }
    }

    public void updateGraphs() {
        if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
            initializeScatterChart();
        } else if (tabPane.getSelectionModel().getSelectedItem() == distributionTab) {
            initializeBarChart();
        }
    }

    private boolean isInteger(String input) {
        try {
            Integer.parseInt(input);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }


    public void updateCurrentIndex(int newPage) {
        // Calculate currentIndex based on which tab is selected
        if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
            currentIndex = (newPage - 1) * NUM_CATEGORIES;
        } else if (tabPane.getSelectionModel().getSelectedItem() == distributionTab) {
            currentIndexAvg = (newPage - 1) * NUM_CATEGORIES;
        }
    }

    public void updatePageNumbers() {
        String currentPage = "";
        String lastPage = "";
        if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
            int currentPageNumber = (currentIndex / NUM_CATEGORIES) + 1;
            lastPageNumber = (endIndex / NUM_CATEGORIES) + 1;
            currentPage = Integer.toString(currentPageNumber);
            lastPage = Integer.toString(lastPageNumber);
        } else if (tabPane.getSelectionModel().getSelectedItem() == distributionTab) {
            int currentPageNumber = (currentIndexAvg / NUM_CATEGORIES) + 1;
            lastPageNumber = (endIndexAvg / NUM_CATEGORIES) + 1;
            currentPage = Integer.toString(currentPageNumber);
            lastPage = Integer.toString(lastPageNumber);
        }
        inputPage.setText(currentPage);
        totalPageLabel.setText(" /" + lastPage);

        // Disable or enable next previous buttons
        if (currentPage.equals(lastPage)) {
            nextButton.setDisable(true);
        } else {
            nextButton.setDisable(false);
        }
        if ((Integer.parseInt(currentPage)) == 1) {
            previousButton.setDisable(true);
        } else {
            previousButton.setDisable(false);
        }
    }

    public void getWineCategories() {
        wineCategories.clear();
        for (Wine wine : wines) {
            String category = getString(wine);
            // If this category does not already have a wine, store this one
            wineCategories.computeIfAbsent(category, k -> new HashMap<>())
                    .computeIfAbsent("single", k -> new ArrayList<>()).add(wine);
        }
    }

    /**
     * Gets appropriate data from wines from mainPageController
     * and plots data as a scatter chart
     */
    public void initializeScatterChart() {
        // Clear previous data
        scatterChart.getData().clear();
        scatterChart.setLegendVisible(false);
        scatterChart.getXAxis().setTickLabelRotation(45);
        pickerLabelX.setLabel(categorySelector.getValue());
        pickerLabelY.setLabel(numericSelector.getValue());
        CategoryAxis xAxis = (CategoryAxis) scatterChart.getXAxis();
        xAxis.getCategories().clear();
        xAxis.setTickLabelFont(new Font("Arial", 8));
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        int categoryCount = 0;
        List<Map.Entry<String, Map<String, List<Wine>>>> entryList = new ArrayList<>(wineCategories.entrySet());

        // Iterate starting from currentIndex, up to maxCategoriesToPlot or end of the list
        for (int i = currentIndex; i < entryList.size() && categoryCount < NUM_CATEGORIES; i++) {
            Map.Entry<String, Map<String, List<Wine>>> entry = entryList.get(i);
            String category = entry.getKey();
            Map<String, List<Wine>> clusters = entry.getValue();
            Set<Number> uniqueYValues = new HashSet<>();

            // Iterate through each cluster for the category
            for (Map.Entry<String, List<Wine>> clusterEntry : clusters.entrySet()) {
                List<Wine> cluster = clusterEntry.getValue();
                for (Wine wine : cluster) {
                    Number yValue = getData(wine);

                    // Check if this Y-axis value is already used for the current category
                    if (uniqueYValues.add(yValue)) {
                        XYChart.Data<String, Number> data = getStringNumberData(wine, category);
                        series.getData().add(data);
                        Circle circleNode = new Circle(2);
                        circleNode.setFill(Color.web("#793c33"));
                        data.setNode(circleNode);
                    }
                }
            }
            categoryCount++;
        }
        // Extract the current categories being plotted
        List<String> categoriesToPlot = entryList.subList(currentIndex,
                        Math.min(currentIndex + NUM_CATEGORIES, entryList.size()))
                .stream()
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // Set the categories on the X-axis
        ObservableList<String> categories = FXCollections.observableArrayList(categoriesToPlot);
        xAxis.setCategories(categories);
        scatterChart.getData().add(series);
    }

    private String getString(Wine wine) {
        String category = "";
        // Determine the category based on the selected value in pickerAxisX
        if (Objects.equals(categorySelector.getValue(), "Country")) {
            category = wine.getCountry();
        } else if (Objects.equals(categorySelector.getValue(), "Region")) {
            category = wine.getRegion();
        } else if (Objects.equals(categorySelector.getValue(), "Variety")) {
            category = wine.getVariety();
        } else if (Objects.equals(categorySelector.getValue(), "Winery")) {
            category = wine.getWinery();
        }
        return category;
    }

    private double getData(Wine wine) {
        double numericData = 0;
        if (Objects.equals(numericSelector.getValue(), "Score")) {
            numericData = wine.getAverageScores();
        } else if (Objects.equals(numericSelector.getValue(), "Price")) {
            numericData = wine.getPrice();
        } else if (Objects.equals(numericSelector.getValue(), "Vintage")) {
            numericData = wine.getVintage();
        }
        return numericData;
    }

    private XYChart.Data<String, Number> getStringNumberData(Wine wine, String category) {
        double numericData = 0;
        if (Objects.equals(numericSelector.getValue(), "Score")) {
            numericData = wine.getAverageScores();
        } else if (Objects.equals(numericSelector.getValue(), "Price")) {
            numericData = wine.getPrice();
        } else if (Objects.equals(numericSelector.getValue(), "Vintage")) {
            numericData = wine.getVintage();
        }
        return new XYChart.Data<>(category, numericData);
    }


    public void onGetPreviousPressed() {
        if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
            if (currentIndex >= NUM_CATEGORIES) {
                currentIndex -= NUM_CATEGORIES;
                initializeScatterChart();
                updatePageNumbers();
            }
        } else if (tabPane.getSelectionModel().getSelectedItem() == distributionTab) {
            if (currentIndexAvg >= NUM_CATEGORIES) {
                currentIndexAvg -= NUM_CATEGORIES;
                initializeBarChart();
                updatePageNumbers();
            }
        }
    }

    public void onGetNextPressed() {
        if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
            if (currentIndex + NUM_CATEGORIES <= endIndex) {
                currentIndex += NUM_CATEGORIES;
                initializeScatterChart();
                updatePageNumbers();
            }
        } else if (tabPane.getSelectionModel().getSelectedItem() == distributionTab) {
            if (currentIndexAvg + NUM_CATEGORIES <= endIndexAvg) {
                currentIndexAvg += NUM_CATEGORIES;
                initializeBarChart();
                updatePageNumbers();
            }
        }
    }

    /**
     * Initializes and configures a BarChart for displaying wine distribution data.
     * The method clears any existing data from the BarChart and sets various display
     * options, such as hiding the X-axis labels and positioning the legend on the right.
     * It processes the provided distribution data, adding up to 15 data points to the chart.
     * If there are fewer than 15 data points,
     * additional blank categories are added to maintain consistent bar width.
     */
    public void initializeBarChart() {
        barChart.getData().clear();
        barChart.setLegendVisible(false);
        barChart.setCategoryGap(10);
        barChart.getXAxis().setTickLabelRotation(45);
        distributionLabelX.setLabel(categorySelector.getValue());
        distributionLabelY.setLabel(numericSelector.getValue());
        CategoryAxis xAxis = (CategoryAxis) barChart.getXAxis();
        xAxis.getCategories().clear();
        xAxis.setAutoRanging(false);
        xAxis.setTickLength(10);
        xAxis.setTickLabelFont(new Font("Arial", 8));
        int wineCount = 0;

        // Create an ObservableList for categories and data points
        ObservableList<String> categories = FXCollections.observableArrayList();
        ObservableList<XYChart.Data<String, Number>> dataPoints = FXCollections.observableArrayList();
        List<Map.Entry<String, Integer>> entryList = new ArrayList<>(distributionData.entrySet());

        // Iterate starting from currentIndex, up to maxWinesToPlot entries or end of list
        for (int i = currentIndexAvg; i < entryList.size() && wineCount < NUM_CATEGORIES; i++) {
            Map.Entry<String, Integer> entry = entryList.get(i);
            String category = entry.getKey();
            Integer value = entry.getValue();
            // Set the category and corresponding value
            categories.add(category);
            dataPoints.add(new XYChart.Data<>(category, value));
            wineCount++;
        }

        // Fill up to maxWinesToPlot with blank categories to keep bar width consistent
        int blankCounter = 1;
        while (wineCount < NUM_CATEGORIES) {
            String blankCategory = " ".repeat(blankCounter++); // Generate blank categories
            categories.add(blankCategory);
            dataPoints.add(new XYChart.Data<>(blankCategory, 0));
            wineCount++;
        }

        // Add the data to the BarChart
        xAxis.setCategories(categories);
        XYChart.Series<String, Number> series = new XYChart.Series<>(dataPoints);
        barChart.getData().add(series);
        setBarColours();
        barChart.layout();
    }

    public void setBarColours() {
        for (int i = 0; i < 12; i++) {
            barChart.lookupAll(".default-color"+ i +".chart-bar").forEach(node -> node.setStyle("-fx-bar-fill: #e6cdc4;"));
        }
    }

    @Override
    public void saveState() {
        History.addMemento(new GraphingMomento(filterService.collateParameters(), "/fxml/data_visulisation.fxml", DataVisualisationController.class));
    }

    @FXML
    public void onResetFilters() {
        scatterChart.getData().clear();
        filterService.resetFilters();
        countryDropdown.setValue(null);
    }

    @Override
    public void restoreState(Memento memento) {
        GraphingMomento graphingMemento = (GraphingMomento) memento;
        List<String> parameters = graphingMemento.getSearchParameters();
        filterService.restoreFilters(parameters);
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
    public void setIsNewSearch(boolean state) {
        this.isNewSearch = state;
    }

    @Override
    public Label getErrorLabel() {
        return errorLabel;
    }

    @Override
    public void setErrorLabelVisibility(boolean state) {
        errorLabel.setVisible(state);
    }

    @Override
    public int getBatchNumber() {
        return batchNumber;
    }
}