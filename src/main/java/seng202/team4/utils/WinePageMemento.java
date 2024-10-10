package seng202.team4.utils;

import seng202.team4.gui.IndividualWineController;
import seng202.team4.models.Wine;
/**
 * A concrete implementation of the momento interface that includes further info about the state
 * of the page, the wine object whose information was displayed on the page at that time.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class WinePageMemento implements Memento {

    private final Wine wine;
    private final String fxmlPath;
    private final Class<IndividualWineController> controller;

    /**
     * Constructs a WinePageMemento object with the specified parameters.
     * @param wine The Wine object that was displayed on the page.
     * @param fxmlPath The path to the associated FXML file.
     * @param controller The class of the associated IndividualWineController.
     */
    public WinePageMemento(Wine wine, String fxmlPath, Class<IndividualWineController> controller) {
        this.wine = wine;
        this.fxmlPath = fxmlPath;
        this.controller = controller;
    }

    /**
     * Retrieves the FXML path associated with this memento.
     * @return The path as a {@link String}.
     */
    public String getFxmlPath() {
        return fxmlPath;
    }

    /**
     * Retrieves the controller class associated with this memento.
     * @return The {@link Class} of the IndividualWineController.
     */
    public Class<IndividualWineController> getController() {
        return controller;
    }

    /**
     * Retrieves the wine object associated with this memento.
     * @return The {@link Wine} object.
     */
    public Wine getWine() {
        return wine;
    }
}
