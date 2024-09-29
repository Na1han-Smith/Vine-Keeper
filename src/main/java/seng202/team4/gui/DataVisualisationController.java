package seng202.team4.gui;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.shape.Circle;
import seng202.team4.models.Wine;
import seng202.team4.utils.History;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;
import seng202.team4.utils.StandardMemento;
import javafx.collections.FXCollections;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.BubbleChart;
import javafx.scene.chart.XYChart;
import javafx.scene.shape.Circle;


public class DataVisualisationController implements Originator {
    @FXML
    public LineChart lineChart;
    @FXML
    public ScatterChart scatterChart;
    @FXML
    private BubbleChart bubbleChart;
    private  MainPageController mainPageController;

    /**
     * Initialize class by setting up attributes, and instances.
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        initializeLineChart();
        initializeScatterChart();
        initializeBubbleChart();
    }

    public void initializeLineChart() {
        // Assuming lineChart is already set up in SceneBuilder
        lineChart.setTitle("Wine Scores vs Price");

        // Create the series
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Wine Scores and Prices");

        // Populate the LineChart
        for (Wine wine : mainPageController.getWines()) {
            // Use the first score from the score list (assuming it exists)
            if (!wine.getScores().isEmpty()) {
                String scoreLabel = String.valueOf(wine.getScores().get(0)); // Convert first score to String
                double price = wine.getPrice(); // Get the price (double)

                XYChart.Data<String, Number> data = new XYChart.Data<>(scoreLabel, price);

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

        // Add the series to the LineChart
        lineChart.getData().add(series);
    }

    // Change the method name accordingly
    public void initializeScatterChart() {
        // Assuming scatterChart is already set up in SceneBuilder
        scatterChart.setTitle("Wine Scores vs Price");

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



    public void initializeBubbleChart() {
        // Assuming bubbleChart is already set up in SceneBuilder
        bubbleChart.setTitle("Wine Scores vs Price");

        // Create the series
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Wine Scores and Prices");

        // Populate the BubbleChart
        for (Wine wine : mainPageController.getWines()) {
            // Use the first score from the score list (assuming it exists)
            if (!wine.getScores().isEmpty()) {
                double score = wine.getScores().get(0); // Get the first score (double)
                double price = wine.getPrice(); // Get the price (double)

                // Create a BubbleChart data point
                XYChart.Data<Number, Number> data = new XYChart.Data<>(price, score); // X is price, Y is score

                // Attach a circle for better interactivity
                Circle circle = new Circle(5); // Create a circle for the bubble
                data.setNode(circle);

                // Add click event to view the corresponding wine details
                circle.setOnMouseClicked(event -> {
                    mainPageController.setWine(wine);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                });

                // Add data to the series
                series.getData().add(data);
            }
        }

        // Add the series to the BubbleChart
        bubbleChart.getData().add(series);
    }





    @Override
    public void saveState() {
        History.addMemento(new StandardMemento<>("/fxml/data_visulisation.fxml", DataVisualisationController.class));
    }

    @Override
    public void restoreState(Memento memento) {

    }
    // Class not implemented for deliverable 2.
}