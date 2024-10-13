package seng202.team4.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import seng202.team4.gui.MappingController;

/**
 * Class to facilitate the transfer of information from a javascript program
 * to a java mapping controller.
 * <p>
 * Note - All methods in this class are designed to be called from a javascript program so are flagged as unused by IDE
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class JavaScriptBridge {
    private final MappingController mappingController;
    private static final Logger log = LogManager.getLogger(JavaScriptBridge.class);

    /**
     * Constructor for bridge object with a MappingPageController instance injected
     * @param controller MappingController instance whose methods should be called
     */
    public JavaScriptBridge(MappingController controller) {
        mappingController = controller;
    }

    /**
     * sets the lat and long of the last place a mouse click event was triggered from
     * @param latlng lat and long as a string in JSON format
     * Adapted from method provided by SENG202 teaching team in mapping lab
     */
    public void setTargetLatLong (String latlng){
        JSONParser parser = new JSONParser();
        try {
            JSONObject latlng_json = (JSONObject) parser.parse(latlng);
            float lat = ((Double)latlng_json.get("lat")).floatValue();
            float lng = ((Double) latlng_json.get("lng")).floatValue();
            mappingController.setSelectedLat(lat);
            mappingController.setSelectedLong(lng);
        } catch (ParseException e) {
            log.info("Unable to parse lat/lng: {}", latlng);
        }
    }

    /**
     * Passes information about the marker that was clicked on to the
     * mapping page controller instance.
     * @param info name, lat and long of the winery as a string in JSON format
     */
    public void passMarkerInfo (String info){
        JSONParser parser = new JSONParser();
        try {
            JSONObject marker_json = (JSONObject) parser.parse(info);
            float lat = ((Double) marker_json.get("lat")).floatValue();
            float lng = ((Double) marker_json.get("lng")).floatValue();
            String name = ((String) marker_json.get("popupContent"));
            mappingController.setSelectedLat(lat);
            mappingController.setSelectedLong(lng);
            mappingController.setMarkerClicked(name);
        } catch (ParseException e) {
            log.info("Unable to parse lat/lng: {}", info);
        }
    }
}
