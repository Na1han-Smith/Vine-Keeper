package seng202.team4.gui;

import com.sun.javafx.webkit.WebConsoleListener;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.exceptions.InvalidWineryException;
import seng202.team4.models.HeatMapMarker;
import seng202.team4.models.Position;
import seng202.team4.models.Winery;
import seng202.team4.services.LocationService;
import seng202.team4.services.MappingService;
import seng202.team4.services.WineService;
import seng202.team4.services.WineryService;
import seng202.team4.utils.*;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manages the mapping interface for this application including loading of data for map.
 * Implements the Originator interface for saving and restoring its state.
 */
public class MappingController implements Originator, Initializable {
    public TextField wineryNameTextField;
    public Button submitWineryButton;
    public Label latitudeLabel;
    public Label longitudeLabel;
    public Label submitWineryErrorLabel;
    public Button deleteWineryButton;
    @FXML
    private RadioButton heatmapRadioButton;
    @FXML
    private RadioButton wineryRadioButton;
    ToggleGroup mapOptions = new ToggleGroup();
    @FXML
    private WebView mapWebView;
    private WebEngine webEngine;
    private JSObject javaScriptConnector;
    private static final Logger log = LogManager.getLogger(MappingController.class);
    private WineryService wineryService;
    private WineService wineService;
    private LocationService locationService;
    private MappingService mappingService;
    private JavaScriptBridge javaScriptBridge;
    private List<Winery> wineries;
    private double selectedLat;
    private double selectedLong;
    private Winery selectedWinery;
    List<HeatMapMarker> heatMapData = new ArrayList<>();

    /**
     * Initializes the controller. Sets up the necessary services, initializes the map,
     * and loads heatmap data.
     * @param url the location used to resolve relative paths for the root object, or null if the location is not known
     * @param resourceBundle the resource bundle for the root object, or null if the bundle is not needed
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        wineryService = new WineryService();
        wineService = new WineService();
        mappingService = new MappingService(wineryService);
        locationService = new LocationService();
        javaScriptBridge = new JavaScriptBridge(this);
        wineries = wineryService.getWineries(List.of("New Zealand"));
        wineryRadioButton.setToggleGroup(mapOptions);
        heatmapRadioButton.setToggleGroup(mapOptions);
        mapOptions.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == wineryRadioButton){
                displayWineries();
                submitWineryButton.setVisible(true);
            } else {
                displayHeatMap();
                submitWineryButton.setVisible(false);
            }
        });
        initMap();
        loadHeatMapData();
    }

    /**
     * Initializes the map by configuring the WebEngine and loading the map HTML.
     * It sets up a listener for the console log and JavaScript calls.
     * <P>Adapted from method provided by SENG202 teaching team in mapping lab
     */
    private void initMap() {
        webEngine = mapWebView.getEngine();
        webEngine.setJavaScriptEnabled(true);
        webEngine.load(getClass().getResource("/html/map.html").toExternalForm());
        // Forwards console.log() output from any javascript to info log
        WebConsoleListener.setDefaultListener((view, message, lineNumber, sourceId) ->
                System.out.printf("Map WebView console log line: %d, message : %s%n", lineNumber, message));

        webEngine.getLoadWorker().stateProperty().addListener(
                (ov, oldState, newState) -> {
                    // if javascript loads successfully
                    if (newState == Worker.State.SUCCEEDED) {
                        JSObject window = (JSObject) webEngine.executeScript("window");
                        // sets the bridge object to pass info from javascript to java
                        window.setMember("javaScriptBridge", javaScriptBridge);

                        // get a reference to the js object that has a reference to the js methods we need to use in java
                        javaScriptConnector = (JSObject) webEngine.executeScript("jsConnector");
                        javaScriptConnector.call("initMap");
                        javaScriptConnector.call("addHeatMapLayer");
                        wineryRadioButton.setSelected(true);
                    } else {
                        log.warn("error loading javascript");
                    }
                });
    }

    /**
     * Loads heatmap data asynchronously using a fixed thread pool. It retrieves regional data,
     * calculates the number of wines per region, and adds heatmap markers.
     */
    private void loadHeatMapData() {
        List<String> regions = locationService.getRegions("New Zealand");
        int totalRegions = regions.size();
        int numThreads = 10;
        int regionsPerThread = (int) Math.ceil((double) totalRegions / numThreads);
        ExecutorService executorService = Executors.newFixedThreadPool(numThreads);

        // Assign each thread its own chunk of the region list
        for (int i = 0; i < numThreads; i++) {
            int start = i * regionsPerThread;
            int end = Math.min(start + regionsPerThread, totalRegions);

            executorService.submit(() -> {
                for (int j = start; j < end; j++) {
                    Position position = mappingService.queryAddress(regions.get(j));
                    int winesInRegion = wineService.getNumWinesFromRegion(regions.get(j));
                    if (winesInRegion > 5) { // filter out regions that don't have many wines as they don't display well
                        HeatMapMarker point = new HeatMapMarker(position.getLatitude(), position.getLongitude(), Math.log(winesInRegion) + 700);
                        heatMapData.add(point);

                        if (heatmapRadioButton.isSelected()) {
                            javafx.application.Platform.runLater(() -> {
                                javaScriptConnector.call("addHeatMapMarker", point.getLatitude(), point.getLongitude(), point.getIntensity());
                            });
                        }
                    }
                }
            });
        }
        executorService.shutdown();
    }

    /**
     * Displays wineries on the map.
     */
    private void displayWineries(){
        javaScriptConnector.call("toggleMarkerMode", true);
        javaScriptConnector.call("removeHeatMapLayer");
        for (Winery winery : wineries){
            javaScriptConnector.call("addWineryMarker", winery.getName(), winery.getLatitude(), winery.getLongitude());
        }
    }

    /**
     * Displays the heatmap on the map.
     */
    private void displayHeatMap(){
        javaScriptConnector.call("toggleMarkerMode", false);
        javaScriptConnector.call("removeAllMarkers");
        javaScriptConnector.call("addHeatMapLayer");
        wineryNameTextField.setEditable(false);
        wineryNameTextField.setText("");
        latitudeLabel.setText("click on map to get a latitude");
        longitudeLabel.setText("click on map to get a longitude");
        for (HeatMapMarker currentMarker : heatMapData) {
            javaScriptConnector.call("addHeatMapMarker", currentMarker.getLatitude(), currentMarker.getLongitude(), currentMarker.getIntensity());
        }
    }

    /**
     * Handles the event when the submitWineryButton is pressed.
     * Validates the winery information and adds the marker to the map.
     */
    @FXML
    public void onSubmitWineryPressed() {
        String wineryName = wineryNameTextField.getText();
        Winery newWinery = new Winery(wineryName, "New Zealand", selectedLat, selectedLong);
        try {
            if (mappingService.validateWinery(newWinery)){
                javaScriptConnector.call("addWineryMarker", wineryName, selectedLat, selectedLong);
                submitWineryErrorLabel.setVisible(false);
                wineryService.add(new Winery(wineryName, "New Zealand", selectedLat, selectedLong));
                wineries = wineryService.getWineries(List.of("New Zealand"));
                wineryNameTextField.setText("");
                latitudeLabel.setText("click on map to select latitude");
                longitudeLabel.setText("click on map to select latitude");
            }
        } catch (InvalidWineryException e) {
            submitWineryErrorLabel.setVisible(true);
            submitWineryErrorLabel.setText(e.getMessage());
        }
    }
    /**
     * Handles the event when the deleteWineryButton is pressed
     * It removes the selected winery marker from the map and the DB.
     * */
    public void onDeleteWineryPressed() {
        Alert deleteAlert = new Alert(Alert.AlertType.CONFIRMATION);
        deleteAlert.setContentText("Are you sure you would like to delete this winery? This operation is permanent and cannot be undone.");
        Optional<ButtonType> result = deleteAlert.showAndWait();

        if (result.get() == ButtonType.OK) {
            if (!wineryService.delete(selectedWinery.getName())) {
                deleteAlert.setAlertType(Alert.AlertType.ERROR);
                deleteAlert.setContentText("An error occurred trying to delete this item.");
                deleteAlert.show();
            } else {
                log.info("Deleting winery");
                wineryNameTextField.setText("");
                latitudeLabel.setText("click on map to get a latitude");
                longitudeLabel.setText("click on map to get a longitude");
                javaScriptConnector.call("removeSelectedMarker", selectedWinery.getName());
            }
        }

    }

    /**
     * Sets the selected latitude value and updates the UI.
     * @param selectedLat the selected latitude value
     */
    public void setSelectedLat(double selectedLat) {
        this.selectedLat = selectedLat;
        if (wineryRadioButton.isSelected()) {
            wineryNameTextField.setEditable(true);
            deleteWineryButton.setVisible(false);
            submitWineryButton.setVisible(true);
            wineryNameTextField.setText("");
            latitudeLabel.setText(String.valueOf(this.selectedLat));
        }
    }

    /**
     * Sets the selected longitude value and updates the UI accordingly.
     * @param selectedLong the selected longitude value
     */
    public void setSelectedLong(double selectedLong) {
        this.selectedLong = selectedLong;
        longitudeLabel.setText(String.valueOf(this.selectedLong));
    }

    /**
     * Sets the winery information when a marker is clicked on the map.
     * @param wineryName the name of the clicked winery
     */
    public void setMarkerClicked(String wineryName) {
        wineryNameTextField.setText(wineryName);
        wineryNameTextField.setEditable(false);
        selectedWinery = new Winery(wineryName, "New Zealand", selectedLat, selectedLong);
        deleteWineryButton.setVisible(true);
        submitWineryButton.setVisible(false);
    }

    /**
     * Saves the current state of the MappingController to a memento.
     */
    @Override
    public void saveState() {
        History.addMemento(new StandardMemento<>("/fxml/mapping.fxml", MappingController.class));

    }
    /**
     * Restores the state of the MappingController from a given memento.
     * No specific action other than standard initialization required for
     * restoring this page so implementation omitted.
     * @param memento the memento containing the state information
     */
    @Override
    public void restoreState(Memento memento) {

    }
}
