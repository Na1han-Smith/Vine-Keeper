package seng202.team4.utils;

import seng202.team4.gui.IndividualWineController;
import seng202.team4.models.Wine;

public class WinePageMemento implements Memento {

    private final Wine wine;
    private final String fxmlPath;
    private final Class<IndividualWineController> controller;

    public WinePageMemento(Wine wine, String fxmlPath, Class<IndividualWineController> controller) {
        this.wine = wine;
        this.fxmlPath = fxmlPath;
        this.controller = controller;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }

    public Class<IndividualWineController> getController() {
        return controller;
    }

    public Wine getWine() {
        return wine;
    }
}
