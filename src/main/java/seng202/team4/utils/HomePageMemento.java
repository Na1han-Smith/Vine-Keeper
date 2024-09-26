package seng202.team4.utils;

import java.util.List;

public class HomePageMemento implements Memento {
    private final List<String> searchParameters;
    private final String fxmlPath;
    private final Class<?> controller;

    public HomePageMemento(List<String> searchParameters, String fxmlPath, Class<?> controller) {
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
    public Class getController() {
        return controller;
    }
}
