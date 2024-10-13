package seng202.team4.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import seng202.team4.exceptions.InvalidWineryException;
import seng202.team4.models.Position;
import seng202.team4.models.Winery;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Objects;

/**
 * Service class to support the mapping controller with validation and geocoding
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class MappingService {
    WineryService wineryService;
    private static final Logger log = LogManager.getLogger(MappingService.class);

    public MappingService(WineryService wineryService){
        this.wineryService = wineryService;
    }

    /**
     * Runs a query with the address given and finds the most applicable lat, lng co-ordinates
     * @param address address to find lat, lng for
     */
    public Position queryAddress(String address) {
        address = address.replace(' ', '+');
        try {
            // Creating the http request
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder(
                    URI.create("https://nominatim.openstreetmap.org/search?q=" + address + ",+New+Zealand&format=json")
            ).build();
            // Getting the response
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            // Parsing the json response to get the latitude and longitude co-ordinates
            JSONParser parser = new JSONParser();
            JSONArray results = (JSONArray)  parser.parse(response.body());
            JSONObject bestResult = (JSONObject) results.getFirst();
            double lat = Double.parseDouble((String) bestResult.get("lat"));
            double lng = Double.parseDouble((String) bestResult.get("lon"));
            return new Position(lat, lng);
        } catch (IOException | ParseException e) {
            log.info(e.getMessage());
        } catch (InterruptedException ie) {
            log.info(ie.getMessage());
            Thread.currentThread().interrupt();
        }
        return new Position(0d, 0d);
    }

    /**
     * Method to facilitate the validation of a new winery before it is added to the database
     * @param winery the winery object to be validated
     * @return boolean true if valid, false if invalid
     * @throws InvalidWineryException when some field is invalid and the message specifies further details
     */
    public boolean validateWinery(Winery winery) throws InvalidWineryException {
        List<Winery> possibleMatches = wineryService.getWineries(List.of(winery.getCountry()));
        checkNameNotBlank(winery);
        checkNotNullCoords(winery);
        for (Winery possibleMatch : possibleMatches){
            checkNoDuplicateName(winery, possibleMatch);
            checkNoMatchingCoords(winery, possibleMatch);
        }
        return true;
    }

    /**
     * Checks wine name not blank
     * @param winery winery whose proposed name to check
     * @return true if name not blank throw exception otherwise
     * @throws InvalidWineryException when name is blank
     */
    public boolean checkNameNotBlank(Winery winery) throws InvalidWineryException {
        if (winery.getName().isBlank()){
            throw new InvalidWineryException("The name of a winery cannot be blank.");
        } else {
            return true;
        }
    }

    /**
     * Checks another winery doesn't exist at those coords
     * @param winery trying to be submitted
     * @param possibleMatch possible match to the winery
     * @return true if lat long pair doesn't match another pair, throw exception otherwise
     * @throws InvalidWineryException when the coords match
     */
    public boolean checkNoMatchingCoords(Winery winery, Winery possibleMatch) throws InvalidWineryException {
        if (winery.getLatitude() == possibleMatch.getLatitude() && winery.getLongitude() == possibleMatch.getLongitude()) {
            throw new InvalidWineryException("There is already a wine at this location.");
        } else {
            return true;
        }
    }

    /**
     * Checks the coords aren't empty or 0,0.
     * @param winery winery whose coords to be checked
     * @return true if neither coord is 0 throw exception otherwise
     * @throws InvalidWineryException when no coords have been registered
     */
    public boolean checkNotNullCoords(Winery winery) throws InvalidWineryException {
        if (winery.getLatitude() == 0d || winery.getLongitude() == 0d){
            throw new InvalidWineryException("Please click on the map to select a location for a winery.");
        } else {
            return true;
        }
    }

    /**
     * Checks not two wineries have the same name.
     * @param winery the winery whose name needs validate
     * @param possibleMatch a winery whose name may potentially match
     * @return true if there is no duplicate throw exception otherwise
     * @throws InvalidWineryException when the two wineries have the same name
     */
    public boolean checkNoDuplicateName(Winery winery, Winery possibleMatch) throws InvalidWineryException {
        if (Objects.equals(possibleMatch.getName(), winery.getName())) {
            throw new InvalidWineryException("The this name is already in use.");
        } else {
            return true;
        }
    }
}

