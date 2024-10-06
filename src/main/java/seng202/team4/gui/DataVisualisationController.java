package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.ComboBox;
import javafx.scene.shape.Circle;
import seng202.team4.models.Wine;
import seng202.team4.utils.History;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;
import seng202.team4.utils.StandardMemento;
import javafx.scene.shape.Rectangle;
import javafx.scene.chart.XYChart;

import java.util.HashMap;
import java.util.Map;


public class DataVisualisationController implements Originator {
    @FXML
    public LineChart lineChart;
    @FXML
    public ScatterChart scatterChart;
    @FXML
    private BarChart barChart;
    private  MainPageController mainPageController;


    /**
     * Initialize class by setting up attributes, and instances.
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        //initializeLineChart();
        initializeScatterChart();
        //initializeBarChart();
    }

    /**
     * Gets appropriate data from wines from mainPageController
     * and plots data as a line chart
     */
    public void initializeLineChart() {
        // Get appropriate data from wines
        Map<String, XYChart.Series<String, Number>> regionSeriesMap = new HashMap<>();
        for (Wine wine : mainPageController.getWines()) {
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
                    data.setNode(new Circle(5));
                    // Add click event to view the corresponding wine details
                    data.getNode().setOnMouseClicked(event -> {
                        mainPageController.setWine(wine);
                        mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                    });
                    series.getData().add(data);
                }
            }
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
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Wine Scores and Prices");

        // Populate the ScatterChart
        for (Wine wine : mainPageController.getWines()) {
            if (!wine.getScores().isEmpty()) {
                String scoreLabel = String.valueOf(wine.getScores().get(0)); // Convert first score to String
                double price = wine.getPrice();
                // Create data point for ScatterChart
                XYChart.Data<String, Number> data = new XYChart.Data<>(scoreLabel, price);
                data.setNode(new Circle(5));

                // Add click event to view the corresponding wine details
                data.getNode().setOnMouseClicked(event -> {
                    mainPageController.setWine(wine);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                });
                series.getData().add(data);
            }
        }
        // Plot data
        scatterChart.getData().add(series);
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
        History.addMemento(new StandardMemento<>("/fxml/data_visulisation.fxml", DataVisualisationController.class));
    }

    @Override
    public void restoreState(Memento memento) {}
}