package seng202.team4.utils;

import seng202.team4.gui.DataVisualisationController;

import java.util.List;
/**
 * A concrete implementation of the momento interface that includes further info about the state
 * of the page, the parameters used for the last search before the page was changed.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class GraphingMomento implements Memento {
    private final List<String> searchParameters;
    private final String fxmlPath;
    private final Class<DataVisualisationController> controller;

    public GraphingMomento(List<String> searchParameters, String fxmlPath, Class<DataVisualisationController> controller) {
        this.searchParameters = searchParameters;
        this.fxmlPath = fxmlPath;
        this.controller = controller;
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
}