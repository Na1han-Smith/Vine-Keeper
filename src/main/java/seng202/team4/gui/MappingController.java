package seng202.team4.gui;

import com.sun.javafx.webkit.WebConsoleListener;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.models.HeatMapMarker;
import seng202.team4.models.Position;
import seng202.team4.models.Winery;
import seng202.team4.services.LocationService;
import seng202.team4.services.MappingService;
import seng202.team4.services.WineService;
import seng202.team4.services.WineryService;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;


public class MappingController implements Originator, Initializable {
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
    private List<Winery> wineries;
    List<HeatMapMarker> heatMapData = new ArrayList<>();


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        wineryService = new WineryService();
        wineService = new WineService();
        mappingService = new MappingService();
        locationService = new LocationService();
        wineries = wineryService.getWineries(List.of("New Zealand"));
        wineryRadioButton.setToggleGroup(mapOptions);
        heatmapRadioButton.setToggleGroup(mapOptions);
        mapOptions.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == wineryRadioButton){
                displayWineries();
            } else {
                javaScriptConnector.call("addHeatMapLayer");
                displayHeatMap();
            }
        });
        initMap();
        log.info("Beginning heatmap dataLoad");
        loadHeatMapData();
        log.info("Finished heatmap dataLoad");

    }

    private void loadHeatMapData(){
        List<String> regions = locationService.getRegions("New Zealand");
        for (int i = 0; i < regions.size(); i++){
            Position position = mappingService.queryAddress(regions.get(i));
            int winesInRegion = wineService.getNumWinesFromRegion(regions.get(i));
            HeatMapMarker point = new HeatMapMarker(position.getLatitude() + 0.001*i, position.getLongitude() -0.001*i, winesInRegion * 7);
            heatMapData.add(point);
        }
    }

    private void displayWineries(){
        for (Winery winery : wineries){
            javaScriptConnector.call("addWineryMarker", winery.getName(), winery.getLatitude(), winery.getLongitude());
        }
    }

    private void displayHeatMap(){
        javaScriptConnector.call("removeAllMarkers");
        for (int i = 0; i < heatMapData.size(); i++) {
            HeatMapMarker currentMarker = heatMapData.get(i);
            javaScriptConnector.call("addHeatMapMarker",currentMarker.getLatitude(), currentMarker.getLongitude(), currentMarker.getIntensity());
        }
    }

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
                        // get a reference to the js object that has a reference to the js methods we need to use in java
                        javaScriptConnector = (JSObject) webEngine.executeScript("jsConnector");
                        javaScriptConnector.call("initMap");
                    } else {
                        log.warn("error loading javascript");
                    }
                });
    }


    @Override
    public void saveState() {

    }

    @Override
    public void restoreState(Memento memento) {

    }
}
