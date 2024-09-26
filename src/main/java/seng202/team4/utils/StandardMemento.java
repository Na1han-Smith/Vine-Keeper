package seng202.team4.utils;

public class StandardMemento implements Memento {
    private final String fxmlPath;
    private final Class<?> controller;
    public StandardMemento(String fxmlPath, Class<?> controller) {
        this.fxmlPath = fxmlPath;this.controller = controller;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }

    public Class<?> getController() {
        return controller;
    }
}
