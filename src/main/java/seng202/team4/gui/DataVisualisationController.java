package seng202.team4.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.shape.Circle;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jetbrains.annotations.NotNull;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.models.Wine;
import seng202.team4.services.*;
import seng202.team4.utils.*;
import javafx.scene.chart.XYChart;
import java.net.URL;
import java.util.*;

public class DataVisualisationController implements Initializable, Originator, Filters {
    private static final Log log = LogFactory.getLog(DataVisualisationController.class);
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
    private Label pagesLabel;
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
    private Button resetFilters;
    @FXML
    private TextField priceMinField;
    @FXML
    private TextField priceMaxField;
    @FXML
    private Label errorLabel;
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
        setupAxisSelectors();
        setupColumns();
    }

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        wines = mainPageController.getWines();
    }

    public void setupAxisSelectors() {
        // setup observable list of options
        numericOptions = FXCollections.observableArrayList("Score", "Price", "Vintage");
        categoryOptions = FXCollections.observableArrayList("Country", "Region", "Variety", "Winery");
        // Add the options to the ComboBoxes
        numericSelector.setItems(numericOptions);
        categorySelector.setItems(categoryOptions);
        // Add actionEvents to ComboBoxes
        numericSelector.setOnAction(event -> executeGraphs());
        categorySelector.setOnAction(event -> executeGraphs());
        // Give tab pane and action event to setup graphs on tab change
        tabPane.getSelectionModel().selectedItemProperty().addListener((observable, oldTab, newTab) -> {
            executeGraphs();
        });
    }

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


    @Override
    public void executeSearch() {
        alterCategoryOptions();
        executeGraphs();
    }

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
        updatePageNumbers();
    }

    public void updatePageNumbers() {
        String currentPage = "";
        String lastPage = "";
        if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
            int currentPageNumber = (currentIndex / 10) + 1;
            int lastPageNumber = (endIndex / 10) + 1;
            currentPage = Integer.toString(currentPageNumber);
            lastPage = Integer.toString(lastPageNumber);
        } else if (tabPane.getSelectionModel().getSelectedItem() == distributionTab) {
            int currentPageNumber = (currentIndexAvg / 15) + 1;
            int lastPageNumber = (endIndexAvg / 15) + 1;
            currentPage = Integer.toString(currentPageNumber);
            lastPage = Integer.toString(lastPageNumber);
        }
        pagesLabel.setText("page " + currentPage + " /" + lastPage);
    }

    public void getWineCategories() {
        // Clear previous categories
        wineCategories.clear();

        // Group wines by category and create clusters based on price
        for (Wine wine : wines) {
            String category = getString(wine);  // Get the category string from the wine
            double data = getData(wine);         // Get the numeric data (e.g., price)

            // Create a unique key for clustering based on category and price
            String clusterKey = category + "-" + data;

            // Initialize wineClusters if it does not exist for this category
            wineCategories.computeIfAbsent(category, k -> new HashMap<>())
                    .computeIfAbsent(clusterKey, k -> new ArrayList<>()).add(wine);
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

        // Create the series
        XYChart.Series<String, Number> series = new XYChart.Series<>();

        // Limit to displaying up to 10 unique categories
        Set<String> uniqueCategories = new HashSet<>();

        // Iterate over the precomputed wine categories
        for (Map.Entry<String, Map<String, List<Wine>>> entry : wineCategories.entrySet()) {
            String category = entry.getKey();  // Get the category name
            Map<String, List<Wine>> clusters = entry.getValue();  // Get the clusters for this category

            // Stop processing if we reach 10 unique categories
            if (uniqueCategories.size() >= 10) {
                break;
            }

            // Iterate through each cluster for the category
            for (Map.Entry<String, List<Wine>> clusterEntry : clusters.entrySet()) {
                List<Wine> cluster = clusterEntry.getValue();
                Wine representativeWine = cluster.get(0);  // Pick the first wine as the representative

                // Create data point for the cluster
                XYChart.Data<String, Number> data = getStringNumberData(representativeWine, category);
                series.getData().add(data);

                // Create a Circle node for the data point
                Circle circleNode = new Circle(2);
                data.setNode(circleNode);

                // Add click event to display wines in the cluster when clicked
                circleNode.setOnMouseClicked(event -> {
                    System.out.println("Cluster size: " + cluster.size());
                    setupRows(cluster);
                });
            }
            uniqueCategories.add(category);  // Track unique categories to limit to 10
        }

        // Plot the data
        ObservableList<String> categories = FXCollections.observableArrayList(uniqueCategories);
        xAxis.setCategories(categories);
        scatterChart.getData().add(series);

        handleZooming();
        handleDragging();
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

        // Create data point for ScatterChart with the category and numeric data
        return new XYChart.Data<>(category, numericData);
    }


    public void handleZooming() {
        // Zooming functionality
        scatterChart.setOnScroll(event -> {
            double zoomFactor = 1.1; // Zoom factor
            if (event.getDeltaY() < 0) {
                // Zoom out
                scatterChart.setScaleX(scatterChart.getScaleX() / zoomFactor);
                scatterChart.setScaleY(scatterChart.getScaleY() / zoomFactor);
            } else {
                // Zoom in
                scatterChart.setScaleX(scatterChart.getScaleX() * zoomFactor);
                scatterChart.setScaleY(scatterChart.getScaleY() * zoomFactor);
            }
            event.consume(); // Consume the event to prevent further handling
        });
    }

    public void handleDragging() {
        // Dragging functionality
        final Delta dragDelta = new Delta(); // Delta object to store drag distance
        final double dragFactor = 1.4; // Increase this value to make dragging faster

        scatterChart.setOnMousePressed(mouseEvent -> {
            dragDelta.x = mouseEvent.getX();
            dragDelta.y = mouseEvent.getY();
        });

        scatterChart.setOnMouseDragged(mouseEvent -> {
            double offsetX = (mouseEvent.getX() - dragDelta.x) * dragFactor; // Scale by dragFactor
            double offsetY = (mouseEvent.getY() - dragDelta.y) * dragFactor; // Scale by dragFactor
            scatterChart.setTranslateX(scatterChart.getTranslateX() + offsetX);
            scatterChart.setTranslateY(scatterChart.getTranslateY() + offsetY);
            dragDelta.x = mouseEvent.getX(); // Update delta for next drag
            dragDelta.y = mouseEvent.getY();
        });
    }


    public void onGetPreviousPressed() {
        if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
            if (currentIndex >= 10) {
                currentIndex -= 10;
                initializeScatterChart();
                updatePageNumbers();
            }
        } else if (tabPane.getSelectionModel().getSelectedItem() == distributionTab) {
            if (currentIndexAvg >= 15) {
                currentIndexAvg -= 15;
                initializeBarChart();
                updatePageNumbers();
            }
        }

    }

    public void onGetNextPressed() {
        if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
            if (currentIndex + 10 <= endIndex) {
                currentIndex += 10;
                initializeScatterChart();
                updatePageNumbers();
            }
        } else if (tabPane.getSelectionModel().getSelectedItem() == distributionTab) {
            if (currentIndexAvg + 15 <= endIndexAvg) {
                currentIndexAvg += 15;
                initializeBarChart();
                updatePageNumbers();
            }
        }
    }

    private static class Delta {
        double x, y;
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

        // Currently set to allow maximum of 15 categories to graph
        int maxWinesToPlot = 15;
        int wineCount = 0;

        // Create an ObservableList for categories and data points
        ObservableList<String> categories = FXCollections.observableArrayList();
        ObservableList<XYChart.Data<String, Number>> dataPoints = FXCollections.observableArrayList();

        List<Map.Entry<String, Integer>> entryList = new ArrayList<>(distributionData.entrySet());

        // Iterate starting from currentIndex, up to maxWinesToPlot entries or end of list
        for (int i = currentIndexAvg; i < entryList.size() && wineCount < maxWinesToPlot; i++) {
            Map.Entry<String, Integer> entry = entryList.get(i);
        // Iterate through HashMap of averages
            String category = entry.getKey();
            Integer value = entry.getValue();

            // Set the category and corresponding value
            categories.add(category); // Add new category
            dataPoints.add(new XYChart.Data<>(category, value)); // Add actual data point
            wineCount++;
        }

        // Fill up to maxWinesToPlot with blank categories to keep bar width consistent
        int blankCounter = 1;
        while (wineCount < maxWinesToPlot) {
            String blankCategory = " ".repeat(blankCounter++); // Generate blank categories
            categories.add(blankCategory);
            dataPoints.add(new XYChart.Data<>(blankCategory, 0)); // Add placeholder data point
            wineCount++;
        }

        // Add the data to the BarChart
        xAxis.setCategories(categories);
        XYChart.Series<String, Number> series = new XYChart.Series<>(dataPoints);
        barChart.getData().add(series);
        barChart.layout();  // Force layout to ensure categories and data are updated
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
    /**
     * Configures filtered lists for editable dropdowns and sets up action events for updates.
     */
    private void setupRows(List<Wine> cluster) {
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

        int sublistSize = Math.min(cluster.size(), 14); // Use Math.min to get the smaller value between cluster size and 14
        List<Wine> sublist = cluster.subList(0, sublistSize); // Create sublist based on the calculated size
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
}