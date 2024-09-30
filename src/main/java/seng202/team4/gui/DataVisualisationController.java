package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.scene.chart.*;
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
        initializeLineChart();
        initializeScatterChart();
        //initializeBarChart();
    }

    public void initializeLineChart() {
        // Assuming lineChart is already set up in SceneBuilder

        // Create a series for each region
        Map<String, XYChart.Series<String, Number>> regionSeriesMap = new HashMap<>();

        // Populate the LineChart with data
        for (Wine wine : mainPageController.getWines()) {
            // Use the scores from the wine and region
            if (!wine.getScores().isEmpty()) {
                String region = wine.getRegion(); // Get the wine's region

                // Check if there's already a series for the region
                XYChart.Series<String, Number> series = regionSeriesMap.get(region);
                if (series == null) {
                    // Create a new series for the region if it doesn't exist
                    series = new XYChart.Series<>();
                    series.setName(region);  // Set the region name as the series name
                    regionSeriesMap.put(region, series);
                }

                // Add each score as a separate data point
                for (Integer score : wine.getScores()) {
                    XYChart.Data<String, Number> data = new XYChart.Data<>(region, score);

                    // Attach a circle for better interactivity
                    data.setNode(new Circle(5));

                    // Add click event to view the corresponding wine details
                    data.getNode().setOnMouseClicked(event -> {
                        mainPageController.setWine(wine);
                        mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                    });

                    // Add data to the series
                    series.getData().add(data);
                }
            }
        }

        // Add all region series to the LineChart
        for (XYChart.Series<String, Number> series : regionSeriesMap.values()) {
            lineChart.getData().add(series);
        }
    }


    // Change the method name accordingly
    public void initializeScatterChart() {
        // Assuming scatterChart is already set up in SceneBuilder

        // Create the series
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Wine Scores and Prices");

        // Populate the ScatterChart
        for (Wine wine : mainPageController.getWines()) {
            // Use the first score from the score list (assuming it exists)
            if (!wine.getScores().isEmpty()) {
                String scoreLabel = String.valueOf(wine.getScores().get(0)); // Convert first score to String
                double price = wine.getPrice(); // Get the price (double)

                // Create data point for ScatterChart
                XYChart.Data<String, Number> data = new XYChart.Data<>(scoreLabel, price);

                // Attach a circle for better interactivity
                data.setNode(new Circle(5)); // Use a circle to represent the data point

                // Add click event to view the corresponding wine details
                data.getNode().setOnMouseClicked(event -> {
                    mainPageController.setWine(wine);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                });

                // Add data to the series
                series.getData().add(data);
            }
        }

        // Add the series to the ScatterChart
        scatterChart.getData().add(series);
    }



    public void initializeBarChart() {
        // Assuming barChart is already set up in SceneBuilder

        // Create the series
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Wine Scores by Region");

        // Populate the BarChart
        for (Wine wine : mainPageController.getWines()) {
            // Use the first score from the score list (assuming it exists)
            if (!wine.getScores().isEmpty()) {
                String region = wine.getRegion(); // Get the wine's region (String)
                int score = wine.getScores().get(0); // Get the first score (int)

                XYChart.Data<String, Number> data = new XYChart.Data<>(region, score);

                // Manually create a Node (e.g., Rectangle) for each bar
                Rectangle rect = new Rectangle(10, 10);
                data.setNode(rect);

                // Add click event to view the corresponding wine details
                data.getNode().setOnMouseClicked(event -> {
                    mainPageController.setWine(wine);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                });

                // Add the data to the series
                series.getData().add(data);
            }
        }

        // Add the series to the BarChart
        barChart.getData().add(series);
    }




    @Override
    public void saveState() {
        History.addMemento(new StandardMemento<>("/fxml/data_visulisation.fxml", DataVisualisationController.class));
    }

    @Override
    public void restoreState(Memento memento) {

    }
}