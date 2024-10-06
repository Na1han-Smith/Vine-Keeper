package seng202.team4.utils;

import seng202.team4.gui.TableViewController;

import java.util.List;
/**
 * A concrete implementation of the momento interface that includes further info about the state
 * of the page, the parameters used for the last search before the page was changed.
 * */
public class HomePageMemento implements Memento {
    private final List<String> searchParameters;
    private final String fxmlPath;
    private final Class<TableViewController> controller;
    private final List<Integer> pageBuffers;

    public HomePageMemento(List<String> searchParameters, String fxmlPath, Class<TableViewController> controller, List<Integer> pageBuffers) {
        this.searchParameters = searchParameters;
        this.fxmlPath = fxmlPath;
        this.controller = controller;
        this.pageBuffers = pageBuffers;
    }

    public List<String> getSearchParameters() {
        return searchParameters;
    }
    @Override
    public String getFxmlPath() {
        return fxmlPath;
    }
    @Override
    public Class<TableViewController> getController() {
        return controller;
    }
    public List<Integer> getPageBuffers() {
        return pageBuffers;
    }
}
