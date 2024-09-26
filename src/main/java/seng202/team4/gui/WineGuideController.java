package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import seng202.team4.utils.History;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;
import seng202.team4.utils.StandardMemento;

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

    @Override
    public void saveState() {
        History.addMemento(new StandardMemento<>("/fxml/wine_guide.fxml", WineGuideController.class));
    }

    @Override
    public void restoreState(Memento memento) {

    }
}
