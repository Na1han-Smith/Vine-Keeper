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
import seng202.team4.models.Winery;
import seng202.team4.services.WineryService;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;

import java.net.URL;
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
    private List<Winery> wineries;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        wineryService = new WineryService();
        wineries = wineryService.getWineries(List.of("New Zealand"));
        wineryRadioButton.setToggleGroup(mapOptions);
        heatmapRadioButton.setToggleGroup(mapOptions);
        mapOptions.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == wineryRadioButton){
                for (Winery winery : wineries){
                    javaScriptConnector.call("addMarker", winery.getName(), winery.getLatitude(), winery.getLongitude());
                }
            } else {
                javaScriptConnector.call("removeAllMarkers");
            }
        });
        initMap();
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
                        // call the javascript function to initialise the map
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
