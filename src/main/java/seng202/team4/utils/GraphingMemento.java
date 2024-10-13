package seng202.team4.utils;

import seng202.team4.gui.DataVisualisationController;
import seng202.team4.models.Wine;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A concrete implementation of the memento interface that includes further info about the state
 * of the page, the parameters used for the last search before the page was changed.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class GraphingMemento implements Memento {
    private final List<String> searchParameters;
    private final String fxmlPath;
    private final Class<DataVisualisationController> controller;
    private final String xSelector;
    private final String ySelector;
    private final int currentIndex;
    private final int currentIndexAvg;
    private final String activeTab;
    private final HashMap<String, Integer> distributionData;
    private final  Map<String, Map<String, List<Wine>>> wineCategories;


    /**
     * Constructs a {@code GraphingMemento} with the specified parameters.
     * This memento stores the state of a graphing operation, including
     * search parameters and visualization paths.
     *
     * @param searchParameters A list of search parameters used to filter wines for visualization.
     * @param fxmlPath The path to the FXML file used for the graphical user interface.
     * @param controller The controller class responsible for managing the data visualization.
     * @param xSelector The selector for the X-axis in the graph.
     * @param ySelector The selector for the Y-axis in the graph.
     * @param currentIndex The current index of the data being visualized.
     * @param currentIndexAvg The average index of the data being visualized.
     * @param activeTab The currently active tab in the user interface.
     * @param wineCategories A map categorizing wines by their attributes.
     * @param distributionData A hashmap representing distribution of wine data.
     */
    public GraphingMemento(List<String> searchParameters, String fxmlPath, Class<DataVisualisationController> controller, String xSelector, String ySelector, int currentIndex, int currentIndexAvg, String activeTab, Map<String, Map<String, List<Wine>>> wineCategories, HashMap<String, Integer> distributionData) {
        this.searchParameters = searchParameters;
        this.fxmlPath = fxmlPath;
        this.controller = controller;
        this.xSelector = xSelector;
        this.ySelector = ySelector;
        this.currentIndex = currentIndex;
        this.currentIndexAvg = currentIndexAvg;
        this.activeTab = activeTab;
        this.distributionData = distributionData;
        this.wineCategories = wineCategories;
    }

    public List<String> getSearchParameters() {
        return searchParameters;
    }
    @Override
    public String getFxmlPath() {
        return fxmlPath;
    }
    @Override
    public Class<DataVisualisationController> getController() {
        return controller;
    }

    public HashMap<String, Integer> getDistributionData() {
        return distributionData;
    }

    public Map<String, Map<String, List<Wine>>> getWineCategories() {
        return wineCategories;
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getCurrentIndexAvg() {
        return currentIndexAvg;
    }

    public String getActiveTab() {
        return activeTab;
    }

    public String getxSelector() {
        return xSelector;
    }

    public String getySelector() {
        return ySelector;
    }
}