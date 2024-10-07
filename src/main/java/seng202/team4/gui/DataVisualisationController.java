package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.shape.Circle;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.models.Wine;
import seng202.team4.services.*;
import seng202.team4.utils.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.chart.XYChart;

import java.net.URL;
import java.util.*;

import static org.apache.commons.lang3.BooleanUtils.and;

public class DataVisualisationController implements Initializable, Originator, Filters {
    private static final Log log = LogFactory.getLog(DataVisualisationController.class);
    @FXML
    public ScatterChart scatterChart;
    @FXML
    public ComboBox<String> pickerAxisX;
    @FXML
    public ComboBox<String> pickerAxisY;
    @FXML
    private BarChart barChart;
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
    private ObservableList<Wine> wines;
    private int batchNumber = 0;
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

    public void setupAxisSelectors() {
        // setup observable list of options
        optionsPickerAxisY = FXCollections.observableArrayList("Score", "Price", "Vintage");
        optionsDistributionAxisY = FXCollections.observableArrayList("Avg Score", "Avg Price", "Avg Vintage");
        optionsPickerAxisX = FXCollections.observableArrayList("Country", "Region", "Variety", "Winery");
        optionsDistributionAxisX = FXCollections.observableArrayList("Country", "Region", "Variety", "Winery");
        // Add the options to the ComboBoxes
        pickerAxisX.setItems(optionsPickerAxisX);
        pickerAxisY.setItems(optionsPickerAxisY);
        distributionAxisX.setItems(optionsDistributionAxisX);
        distributionAxisY.setItems(optionsDistributionAxisY);
        // Add actionEvents to ComboBoxes
        distributionAxisX.setOnAction(event -> {executeAverages();initializeBarChart();});
        distributionAxisY.setOnAction(event -> {executeAverages();initializeBarChart();});
    }

    @Override
    public void executeSearch() {
        try {
            List<String> parameters = filterService.collateParameters();
            wines = FXCollections.observableArrayList(wineService.getBatch(parameters));
            mainPageController.setWines(wines);
            if (parameters.get(2) != null) {
                initializeScatterChart();
            } else {
                scatterChart.getData().clear();
            }
        } catch (InvalidParameterException e) {
            log.error("Error occurred when searching", e);
        }
    }

    public void executeAverages() {
        String axisX = distributionAxisX.getValue();
        String axisY = distributionAxisY.getValue();
        if ((distributionAxisX.getValue() != null) && (distributionAxisY.getValue() != null)) {
             if (distributionAxisY.getValue() == "Avg Score") {
                 axisY = "Score";
             } else if (distributionAxisY.getValue() == "Avg Price"){
                 axisY = "Price";
             } else if (distributionAxisY.getValue() == "Avg Vintage"){
                 axisY = "Vintage";
             }
            List<String> axisFields = Arrays.asList(axisX, axisY);
            try {
                List<String> parameters = filterService.collateParameters();
                distributionData = wineService.getAverageBatch(parameters, axisFields);
                initializeScatterChart();

            } catch (InvalidParameterException e) {
                log.error("Error occurred when searching", e);
            }
        }
    }

    /**
     * Gets appropriate data from wines from mainPageController
     * and plots data as a scatter chart
     */
    public void initializeScatterChart() {
        // Create the series
        scatterChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Wine Scores and Prices");
        int wineCount = 0;
        int maxWinesToPlot = 10000; // Maximum number of wines to plot

        // Populate the ScatterChart
        for (Wine wine : mainPageController.getWines()) {
            if (wineCount >= maxWinesToPlot) {
                break; // Stop processing if the limit is reached
            }
            if (!wine.getScores().isEmpty()) {
                String scoreLabel = String.valueOf(wine.getAverageScores());
                double price = wine.getPrice();
                // Create data point for ScatterChart
                XYChart.Data<String, Number> data = new XYChart.Data<>(scoreLabel, price);
                data.setNode(new Circle(1));

                // Add click event to view the corresponding wine details
                data.getNode().setOnMouseClicked(event -> {
                    mainPageController.setWine(wine);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                });
                series.getData().add(data);
            }
            wineCount++;
        }
        // Plot data
        scatterChart.getData().add(series);
        handleZooming();
        handleDragging();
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

    // Helper class to store the delta for dragging
    private static class Delta {
        double x, y;
    }

    /**
     * Gets appropriate data from wines from mainPageController
     * and plots data as a bar chart
     */
    public void initializeBarChart() {
        barChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        // Populate the BarChart with data from the HashMap
        for (Map.Entry<String, Integer> entry : distributionData.entrySet()) {
            String category = entry.getKey(); // The key (String) from the HashMap
            Integer value = entry.getValue(); // The value (Integer) from the HashMap

            // Create data point for the bar chart
            XYChart.Data<String, Number> data = new XYChart.Data<>(category, value);

            // Optional: Customize the appearance of the bars
            Rectangle rect = new Rectangle(1, 1);
            data.setNode(rect);

            // Add the data point to the series
            series.getData().add(data);
        }

        // Add the series to the BarChart
        barChart.getData().add(series);
    }


    @Override
    public void saveState() {
        History.addMemento(new GraphingMomento(filterService.collateParameters(), "/fxml/data_visulisation.fxml", DataVisualisationController.class));
    }

    @FXML
    public void onResetFilters(ActionEvent actionEvent) {
        scatterChart.getData().clear();
        filterService.resetFilters();
        countryDropdown.setValue(null);
    }

    @Override
    public void restoreState(Memento memento) {
        wines = mainPageController.getWines();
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