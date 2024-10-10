package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.shape.Circle;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.models.Wine;
import seng202.team4.services.*;
import seng202.team4.utils.*;
import javafx.scene.chart.XYChart;
import java.net.URL;
import java.util.*;

/**
 * Controller for handling data visualisation in the GUI.
 * Provides functionality for displaying scatter charts and bar charts based on wine data.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class DataVisualisationController implements Initializable, Originator, Filters {
    private static final Log log = LogFactory.getLog(DataVisualisationController.class);

    // FXML fields for UI components
    @FXML
    public ScatterChart<String, Number> scatterChart;
    @FXML
    public ComboBox<String> pickerAxisX;
    @FXML
    public ComboBox<String> pickerAxisY;
    @FXML
    public CategoryAxis distributionLabelX;
    @FXML
    public NumberAxis distributionLabelY;
    @FXML
    public CategoryAxis pickerLabelX;
    @FXML
    public NumberAxis pickerLabelY;
    @FXML
    public Tab distributionTab;
    @FXML
    public Tab pickerTab;
    @FXML
    public TabPane tabPane;
    @FXML
    private BarChart<String, Number> barChart;
    @FXML
    public ComboBox<String> distributionAxisX;
    @FXML
    public ComboBox<String> distributionAxisY;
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
    public Button resetFilters;
    @FXML
    private TextField priceMinField;
    @FXML
    private TextField priceMaxField;
    @FXML
    private Label errorLabel;

    // Data fields for wine storage and filtering services
    private ObservableList<Wine> wines;

    private boolean isNewSearch = false;
    private  MainPageController mainPageController;
    private WineService wineService;
    private FilterService filterService;
    private ObservableList<String> optionsPickerAxisX;
    private ObservableList<String> optionsPickerAxisY;
    private ObservableList<String> optionsDistributionAxisX;
    private ObservableList<String> optionsDistributionAxisY;
    private HashMap<String, Integer> distributionData;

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
        setupAxisSelectors();
    }

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
    }

    /**
     * Sets up the axis selectors for picker and distribution charts.
     * Populates the ComboBoxes with options and adds action events for interaction.
     */
    public void setupAxisSelectors() {
        // setup observable list of options
        optionsPickerAxisY = FXCollections.observableArrayList("Score", "Price", "Vintage");
        optionsDistributionAxisY = FXCollections.observableArrayList("Avg Score", "Avg Price");
        optionsPickerAxisX = FXCollections.observableArrayList("Country", "Region", "Variety", "Winery");
        optionsDistributionAxisX = FXCollections.observableArrayList("Country", "Region", "Variety", "Winery");
        // Add the options to the ComboBoxes
        pickerAxisX.setItems(optionsPickerAxisX);
        pickerAxisY.setItems(optionsPickerAxisY);
        distributionAxisX.setItems(optionsDistributionAxisX);
        distributionAxisY.setItems(optionsDistributionAxisY);
        // Add actionEvents to ComboBoxes
        distributionAxisX.setOnAction(event -> executeAverages());
        distributionAxisY.setOnAction(event -> executeAverages());
        pickerAxisX.setOnAction(event -> executeSearch());
        pickerAxisY.setOnAction(event -> executeSearch());
    }

    /**
     * Executes a search based on the selected filter options and renders data on charts.
     * Fetches filtered wine data, updates the scatter chart, and calculates averages.
     */
    @Override
    public void executeSearch() {
        try {
            List<String> parameters = filterService.collateParameters();
            wines = FXCollections.observableArrayList(wineService.getBatch(parameters));
            mainPageController.setWines(wines);
            executeAverages();
            if (tabPane.getSelectionModel().getSelectedItem() == pickerTab) {
               if ((pickerAxisX.getValue() != null) && (pickerAxisY.getValue() != null)) {
                    initialiseScatterChart();
                }
            }
        } catch (InvalidParameterException e) {
            log.info("User entered at least 1 invalid parameter " + e.getMessage());
        }
    }

    /**
     * Fetches average data for the selected filter options and renders it on the bar chart.
     */
    public void executeAverages() {
        String axisX = distributionAxisX.getValue();
        String axisY = distributionAxisY.getValue();
        if ((distributionAxisX.getValue() != null) && (distributionAxisY.getValue() != null)) {
             if (Objects.equals(distributionAxisY.getValue(), "Avg Score")) {
                 axisY = "Score";
             } else if (Objects.equals(distributionAxisY.getValue(), "Avg Price")){
                 axisY = "Price";
             }
            List<String> axisFields = Arrays.asList(axisX, axisY);
            try {
                List<String> parameters = filterService.collateParameters();
                distributionData = wineService.getAverageBatch(parameters, axisFields);
                initializeBarChart();

            } catch (InvalidParameterException e) {
                log.error("Error occurred when searching", e);
            }
        }
    }

    /**
     * Gets appropriate data from wines from mainPageController
     * and plots data as a scatter chart
     */
    public void initialiseScatterChart() {
        // Clear previous data
        scatterChart.getData().clear();
        scatterChart.setLegendVisible(false);
        scatterChart.getXAxis().setTickLabelRotation(45);
        pickerLabelX.setLabel(pickerAxisX.getValue());
        pickerLabelY.setLabel(pickerAxisY.getValue());
        CategoryAxis xAxis = (CategoryAxis) scatterChart.getXAxis();
        xAxis.getCategories().clear();
        
        // Create the series and HashSet to store unique categories for the X-axis
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        Set<String> uniqueCategories = new HashSet<>();

        // Populate the ScatterChart
        for (Wine wine : mainPageController.getWines()) {
            if (uniqueCategories.size() >= 10) {
                break; // Stop processing if the limit is reached
            }

            // Setup categories
            String category = getString(wine);
            uniqueCategories.add(category);
            XYChart.Data<String, Number> data = getStringNumberData(wine, category);

            // Add click event to view the corresponding wine details
            data.getNode().setOnMouseClicked(event -> {
                mainPageController.setWine(wine);
                mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
            });

            // Add the data point to the series
            series.getData().add(data);
        }

        // Plot the data
        ObservableList<String> categories = FXCollections.observableArrayList(uniqueCategories);
        xAxis.setCategories(categories);
        scatterChart.getData().add(series);

        handleZooming();
        handleDragging();
    }

    /**
     * Determines the category string for a wine object based on the selected X-axis option in the pickerAxisX ComboBox.
     * @param wine The wine object for which the category is being determined.
     * @return A string representing the category of the wine (country, region, variety, or winery).
     */
    private String getString(Wine wine) {
        String category = "";

        // Determine the category based on the selected value in pickerAxisX
        if (Objects.equals(pickerAxisX.getValue(), "Country")) {
            category = wine.getCountry();
        } else if (Objects.equals(pickerAxisX.getValue(), "Region")) {
            category = wine.getRegion();
        } else if (Objects.equals(pickerAxisX.getValue(), "Variety")) {
            category = wine.getVariety();
        } else if (Objects.equals(pickerAxisX.getValue(), "Winery")) {
            category = wine.getWinery();
        }
        return category;
    }

    /**
     * Creates a data point for a ScatterChart based on the selected Y-axis option in the pickerAxisY ComboBox.
     * @param wine The wine object from which the numeric data is extracted.
     * @param category The category (determined by pickerAxisX) for this data point, which represents the X-axis value.
     * @return An XYChart.Data<String, Number> object representing the data point for the scatter chart.
     */
    private XYChart.Data<String, Number> getStringNumberData(Wine wine, String category) {
        double numericData = 0;
        if (Objects.equals(pickerAxisY.getValue(), "Score")) {
            numericData = wine.getAverageScores();
        } else if (Objects.equals(pickerAxisY.getValue(), "Price")) {
            numericData = wine.getPrice();
        } else if (Objects.equals(pickerAxisY.getValue(), "Vintage")) {
            numericData = wine.getVintage();
        }
        // Create data point for ScatterChart with the category and wine price
        XYChart.Data<String, Number> data = new XYChart.Data<>(category, numericData);
        data.setNode(new Circle(2));
        return data;
    }

    /**
     * Zooming functionality for the scatter chart. Allows users to zoom in or out using scroll events.
     */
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

    /**
     * Dragging functionality for the scatter chart. Allows users to drag and reposition the chart.
     */
    public void handleDragging() {
        // Dragging functionality
        final Delta dragDelta = new Delta(); // Delta object to store drag distance
        scatterChart.setOnMousePressed(mouseEvent -> {
            dragDelta.x = mouseEvent.getX();
            dragDelta.y = mouseEvent.getY();
        });
        scatterChart.setOnMouseDragged(mouseEvent -> {
            double offsetX = mouseEvent.getX() - dragDelta.x;
            double offsetY = mouseEvent.getY() - dragDelta.y;
            scatterChart.setTranslateX(scatterChart.getTranslateX() + offsetX);
            scatterChart.setTranslateY(scatterChart.getTranslateY() + offsetY);
            dragDelta.x = mouseEvent.getX(); // Update delta for next drag
            dragDelta.y = mouseEvent.getY();
        });
    }

    private static class Delta {
        double x, y;
    }

    /**
     * Initializes and configures a BarChart for displaying wine distribution data.
     * Clears any existing data from the BarChart and sets various display options,
     * processes the provided distribution data, maintains consistent bar width.
     */
    public void initializeBarChart() {
        barChart.getData().clear();
        barChart.setLegendVisible(false);
        barChart.setCategoryGap(10);
        barChart.getXAxis().setTickLabelRotation(45);
        distributionLabelX.setLabel(distributionAxisX.getValue());
        distributionLabelY.setLabel(distributionAxisY.getValue());
        CategoryAxis xAxis = (CategoryAxis) barChart.getXAxis();
        xAxis.getCategories().clear();

        // Currently set to allow maximum of 15 categories to graph
        int maxWinesToPlot = 15;
        int wineCount = 0;

        // Create an ObservableList for categories and data points
        ObservableList<String> categories = FXCollections.observableArrayList();
        ObservableList<XYChart.Data<String, Number>> dataPoints = FXCollections.observableArrayList();

        // Iterate through HashMap of averages
        for (Map.Entry<String, Integer> entry : distributionData.entrySet()) {
            if (wineCount >= maxWinesToPlot) {
                break;
            }
            String category = entry.getKey();
            Integer value = entry.getValue();
            if (category.length() > 10) {
                category = category.substring(0, 10) + "...";
            }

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

    /**
     * Saves the current state of the data visualisation as a memento for history tracking.
     */
    @Override
    public void saveState() {
        try {
            History.addMemento(new GraphingMomento(filterService.collateParameters(), "/fxml/data_visulisation.fxml", DataVisualisationController.class));

        } catch (InvalidParameterException e){
            log.info("User entered at least 1 invalid parameter " + e.getMessage());
        }
    }

    /**
     * Resets all filters to their default values and clears the scatter chart.
     * @param actionEvent The event triggered when the reset button is clicked.
     */
    @FXML
    public void onResetFilters(ActionEvent actionEvent) {
        scatterChart.getData().clear();
        filterService.resetFilters();
        countryDropdown.setValue(null);
    }

    /**
     * Restores the state of the data visualisation from a memento.
     * @param memento The memento object storing the previous state.
     */
    @Override
    public void restoreState(Memento memento) {
        wines = mainPageController.getWines();
        GraphingMomento graphingMemento = (GraphingMomento) memento;
        List<String> parameters = graphingMemento.getSearchParameters();
        filterService.restoreFilters(parameters);
    }

    // Implementations of interface methods for FXML items on Data Visualisation screen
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

}