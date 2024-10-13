package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import seng202.team4.models.WineCharacteristic;
import seng202.team4.models.WineType;
import seng202.team4.services.WineGuideService;
import seng202.team4.utils.History;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;
import seng202.team4.utils.StandardMemento;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the Wine Guide page.
 * This class is responsible for managing the Wine Guide user interface, including navigation and
 * functionality related to various wine-related tabs and buttons.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class WineGuideController implements Initializable, Originator {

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
    @FXML
    private Label wineTypeLabel;
    @FXML
    private Label pronunciationLabel;
    @FXML
    private Label descriptionLabel;
    @FXML
    private Label tryWithLabel;
    @FXML
    private Label wineCharacteristicLabel;
    @FXML
    private Label definitionLabel;
    @FXML
    private Label secondaryInfoLabel;
    @FXML
    private Label examplesLabel;
    private WineGuideService wineGuideService;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.wineGuideService = new WineGuideService();
    }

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
     * @param memento the memento to restore from
     */
    @Override
    public void restoreState(Memento memento) {

    }

    /**
     * Sets label text for the right-hand-side wine type information pane.
     * @param wineType The type of wine to be displayed.
     */
    public void setWineTypeInfo(WineType wineType) {
        wineTypeLabel.setText(wineType.getWineTypeName());
        pronunciationLabel.setText(wineType.getPronunciation());
        descriptionLabel.setText(wineType.getDescription());
        tryWithLabel.setText(wineType.getTryWith());
    }

    public void setWineCharacteristicInfo(WineCharacteristic wineCharacteristic) {
        wineCharacteristicLabel.setText(wineCharacteristic.getName());
        definitionLabel.setText(wineCharacteristic.getDefinition());
        secondaryInfoLabel.setText(wineCharacteristic.getSecondaryInfo());
        examplesLabel.setText(wineCharacteristic.getExamples());
    }

    /**
     * Loads right-hand-side pane with information on the Riesling wine type.
     */
    public void onRieslingPressed() {
        WineType riesling = wineGuideService.getWineType("Riesling");
        setWineTypeInfo(riesling);
    }

    /**
     * Loads right-hand-side pane with information on the Pinot Gris wine type.
     */
    public void onPinotGrisPressed() {
        WineType pinotGris = wineGuideService.getWineType("Pinot Gris");
        setWineTypeInfo(pinotGris);
    }

    /**
     * Loads right-hand-side pane with information on the Chardonnay wine type.
     */
    public void onChardonnayPressed() {
        WineType chardonnay = wineGuideService.getWineType("Chardonnay");
        setWineTypeInfo(chardonnay);
    }

    /**
     * Loads right-hand-side pane with information on the Sauvignon Blanc wine type.
     */
    public void onSauvignonBlancPressed() {
        WineType sauvignonBlanc = wineGuideService.getWineType("Sauvignon Blanc");
        setWineTypeInfo(sauvignonBlanc);
    }

    /**
     * Loads right-hand-side pane with information on the Pinot Noir wine type.
     */
    public void onPinotNoirPressed() {
        WineType pinotNoir = wineGuideService.getWineType("Pinot Noir");
        setWineTypeInfo(pinotNoir);
    }

    /**
     * Loads right-hand-side pane with information on the Zinfandel wine type.
     */
    public void onZinfandelPressed() {
        WineType zinfandel = wineGuideService.getWineType("Zinfandel");
        setWineTypeInfo(zinfandel);
    }

    /**
     * Loads right-hand-side pane with information on the Syrah wine type.
     */
    public void onSyrahPressed() {
        WineType syrah = wineGuideService.getWineType("Syrah");
        setWineTypeInfo(syrah);
    }

    /**
     * Loads right-hand-side pane with information on the Cabernet wine type.
     */
    public void onCabernetPressed() {
        WineType cabernet = wineGuideService.getWineType("Cabernet Sauvignon");
        setWineTypeInfo(cabernet);
    }

    public void onTanninsPressed() {
        WineCharacteristic tannins = wineGuideService.getWineCharacteristic("What are Tannins?");
        setWineCharacteristicInfo(tannins);
    }

    public void onBodyPressed() {
        WineCharacteristic body = wineGuideService.getWineCharacteristic("What is Body?");
        setWineCharacteristicInfo(body);
    }

    public void onAcidityPressed() {
        WineCharacteristic acidity = wineGuideService.getWineCharacteristic("What is Acidity?");
        setWineCharacteristicInfo(acidity);
    }

    public void onVintagePressed() {
        WineCharacteristic vintage = wineGuideService.getWineCharacteristic("What is Vintage?");
        setWineCharacteristicInfo(vintage);
    }

    public void onOakPressed() {
        WineCharacteristic oak = wineGuideService.getWineCharacteristic("What is Oak?");
        setWineCharacteristicInfo(oak);
    }

    public void onWineLegsPressed() {
        WineCharacteristic wineLegs = wineGuideService.getWineCharacteristic("What are Wine Legs?");
        setWineCharacteristicInfo(wineLegs);
    }

    public void onSweetVsDryPressed() {
        WineCharacteristic sweetVsDry = wineGuideService.getWineCharacteristic("Sweet vs Dry");
        setWineCharacteristicInfo(sweetVsDry);
    }

    public void onFortifiedPressed() {
        WineCharacteristic fortified = wineGuideService.getWineCharacteristic("Fortified Wines");
        setWineCharacteristicInfo(fortified);
    }
}
