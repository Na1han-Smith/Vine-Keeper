package seng202.team4.utils;

public class StandardMemento<T extends Originator> implements Memento {
    private final String fxmlPath;
    private final Class<T> controller;
    public StandardMemento(String fxmlPath, Class<T> controller) {
        this.fxmlPath = fxmlPath;
        this.controller = controller;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }
    public Class<T> getController() {
        return controller;
    }
}
