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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;


public class DataVisualisationController implements Initializable, Originator, Filters {
    private static final Log log = LogFactory.getLog(DataVisualisationController.class);
    @FXML
    public LineChart lineChart;
    @FXML
    public ScatterChart scatterChart;

    @FXML
    private BarChart barChart;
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
    }

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
    }

    @Override
    public void executeSearch() {
        try {
            List<String> parameters = filterService.collateParameters();
            wines = FXCollections.observableArrayList(wineService.getBatch(parameters));
            mainPageController.setWines(wines);
            if (parameters.get(2) != null) {
                initializeLineChart();
                initializeScatterChart();
            } else {
                lineChart.getData().clear();
                scatterChart.getData().clear();
            }
        } catch (InvalidParameterException e) {
            log.info("User entered at least 1 invalid parameter " + e.getMessage());
        }
    }

    /**
     * Gets appropriate data from wines from mainPageController
     * and plots data as a line chart
     */
    public void initializeLineChart() {
        // Get appropriate data from wines
        lineChart.getData().clear();
        Map<String, XYChart.Series<String, Number>> regionSeriesMap = new HashMap<>();
        int wineCount = 0;
        int maxWinesToPlot = 10000; // Maximum number of wines to plot
        for (Wine wine : mainPageController.getWines()) {
            if (wineCount >= maxWinesToPlot) {
                break; // Stop processing if the limit is reached
            }
            if (!wine.getScores().isEmpty()) {
                String region = wine.getRegion();

                // Create a new series for the region if it doesn't exist
                XYChart.Series<String, Number> series = regionSeriesMap.get(region);
                if (series == null) {
                    series = new XYChart.Series<>();
                    series.setName(region);
                    regionSeriesMap.put(region, series);
                }

                // Add each score as a separate data point
                for (Integer score : wine.getScores()) {
                    XYChart.Data<String, Number> data = new XYChart.Data<>(region, score);
                    data.setNode(new Circle(3));
                    // Add click event to view the corresponding wine details
                    data.getNode().setOnMouseClicked(event -> {
                        mainPageController.setWine(wine);
                        mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                    });
                    series.getData().add(data);
                }
            }
            wineCount++;
        }
        // Plot data
        for (XYChart.Series<String, Number> series : regionSeriesMap.values()) {
            lineChart.getData().add(series);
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
                String scoreLabel = String.valueOf(wine.getScores().get(0)); // Convert first score to String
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
        // Create the series
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Wine Scores by Region");

        // Populate the BarChart
        for (Wine wine : mainPageController.getWines()) {
            // Use the first score from the score list (assuming it exists)
            if (!wine.getScores().isEmpty()) {
                String region = wine.getRegion();
                int score = wine.getScores().get(0);
                XYChart.Data<String, Number> data = new XYChart.Data<>(region, score);
                Rectangle rect = new Rectangle(10, 10);
                data.setNode(rect);

                // Add click event to view the corresponding wine details
                data.getNode().setOnMouseClicked(event -> {
                    mainPageController.setWine(wine);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                });
                series.getData().add(data);
            }
        }
        // Plot data
        barChart.getData().add(series);
    }

    @Override
    public void saveState() {
        try {
            History.addMemento(new GraphingMomento(filterService.collateParameters(), "/fxml/data_visulisation.fxml", DataVisualisationController.class));

        } catch (InvalidParameterException e){
            log.info("User entered at least 1 invalid parameter " + e.getMessage());
        }
    }

    @FXML
    public void onResetFilters(ActionEvent actionEvent) {
        lineChart.getData().clear();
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