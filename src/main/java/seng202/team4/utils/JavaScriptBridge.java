package seng202.team4.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import seng202.team4.gui.MappingController;

public class JavaScriptBridge {
    private final MappingController mappingController;
    public JavaScriptBridge(MappingController controller) {
        mappingController = controller;
    }
    private static final Logger log = LogManager.getLogger(JavaScriptBridge.class);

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

    public void passMarkerInfo (String latlng){
        JSONParser parser = new JSONParser();
        try {
            JSONObject marker_json = (JSONObject) parser.parse(latlng);
            float lat = ((Double) marker_json.get("lat")).floatValue();
            float lng = ((Double) marker_json.get("lng")).floatValue();
            String name = ((String) marker_json.get("popupContent"));
            mappingController.setSelectedLat(lat);
            mappingController.setSelectedLong(lng);
            mappingController.setWineryNameTextField(name);
        } catch (ParseException e) {
            log.info("Unable to parse lat/lng: {}", latlng);
        }
    }
}
