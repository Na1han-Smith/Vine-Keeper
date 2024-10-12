package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import seng202.team4.utils.History;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;
import seng202.team4.utils.StandardMemento;

/**
 * Controller for the Wine Guide page.
 * This class is responsible for managing the Wine Guide user interface, including navigation and
 * functionality related to various wine-related tabs and buttons.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class WineGuideController implements Originator {

    // class not yet implemented
    @FXML
    private Tab guideHomeTab;
    @FXML
    private Tab wineLabelsTab;
    @FXML
    private Tab wineTypesTab;
    @FXML
    private Button mapButton;
    @FXML
    private Button graphDataButton;
    @FXML
    private Button wishlistButton;
    @FXML
    private Button wineGuideButton;
    @FXML
    private Button tastingNotesButton;
    @FXML
    private Button favouritesButton;

    /**
     * Stores the current page details as a memento in the {@link History} class,
     * allowing this state to be restored later.
     */
    @Override
    public void saveState() {
        History.addMemento(new StandardMemento<>("/fxml/wine_guide.fxml", WineGuideController.class));
    }

    /**
     * Restores the state of the controller from a given Memento object.
     * <P> Not implemented as there are no extra steps that need to be taken to restore this page.
     * @param memento the memento to restore from
     */
    @Override
    public void restoreState(Memento memento) {

    }
}
