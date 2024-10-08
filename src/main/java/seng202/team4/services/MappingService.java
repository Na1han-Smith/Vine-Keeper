package seng202.team4.services;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import seng202.team4.exceptions.InvalidWIneryException;
import seng202.team4.models.Position;
import seng202.team4.models.Winery;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Objects;

public class MappingService {
    WineryService wineryService;

    public MappingService(){
        wineryService = new WineryService();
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
            JSONObject bestResult = (JSONObject) results.get(0);
            double lat = Double.parseDouble((String) bestResult.get("lat"));
            double lng = Double.parseDouble((String) bestResult.get("lon"));
            return new Position(lat, lng);
        } catch (IOException | ParseException e) {
            System.err.println(e);
        } catch (InterruptedException ie) {
            System.err.println(ie);
            Thread.currentThread().interrupt();
        }
        return new Position(0d, 0d);
    }

    public boolean validateWinery(Winery winery) throws InvalidWIneryException {
        List<Winery> possibleMatches = wineryService.getWineries(List.of(winery.getCountry()));
        checkNameNotBlank(winery);
        checkNotNullCoords(winery);

        for (Winery possibleMatch : possibleMatches){
            checkDuplicateName(winery, possibleMatch);
            checkNoMatchingCoords(winery, possibleMatch);
        }
        return true;
    }

    private static void checkNameNotBlank(Winery winery) throws InvalidWIneryException {
        if (winery.getName().isBlank()){
            throw new InvalidWIneryException("The name of a winery cannot be blank.");
        }
    }

    private static void checkNoMatchingCoords(Winery winery, Winery possibleMatch) throws InvalidWIneryException {
        if (winery.getLatitude() == possibleMatch.getLatitude() && winery.getLongitude() == possibleMatch.getLongitude()) {
            throw new InvalidWIneryException("There is already a wine at this location.");
        }
    }

    private static void checkNotNullCoords(Winery winery) throws InvalidWIneryException {
        if (winery.getLatitude() == 0d || winery.getLongitude() == 0d){
            throw new InvalidWIneryException("Please click on the map to select a location for a winery.");
        }
    }

    private static void checkDuplicateName(Winery winery, Winery possibleMatch) throws InvalidWIneryException {
        if (Objects.equals(possibleMatch.getName(), winery.getName())) {
            throw new InvalidWIneryException("The name of a winery is already in use.");
        }
    }
}

