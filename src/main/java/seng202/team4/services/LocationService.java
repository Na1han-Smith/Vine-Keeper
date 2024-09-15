package seng202.team4.services;

import seng202.team4.models.Location;
import seng202.team4.repository.LocationDAO;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for handling DAO for accessing Locations and attributes from the database.
 */
public class LocationService {
    private final LocationDAO locationDAO;

    public LocationService() {
        locationDAO = new LocationDAO();
    }

    public boolean add(Location location) {
        boolean result = locationDAO.add(location);
        return result;
    }

    public int update(int id, Location location) {
        int newID = locationDAO.update(id, location);
        return newID;
    }

    public Location getOne(int id) {
        return locationDAO.getOne(id);
    }
    public ArrayList<String> getCountries() {
        ArrayList<String> parameters = new ArrayList<>();
        parameters.add("Country");
        List<Location> locations = locationDAO.getBatch(parameters);
        ArrayList<String> countries = new ArrayList<String>();

        for (Location location : locations) {
            countries.add(location.getCountry());
        }
        return countries;
    }

    public ArrayList<String> getRegions(String country) {
        ArrayList<String> parameters = new ArrayList<>();
        parameters.add("Region");
        parameters.add(country);
        List<Location> locations = locationDAO.getBatch(parameters);
        ArrayList<String> regions = new ArrayList<>();

        for (Location location : locations) {
            regions.add(location.getRegion());
        }
        return regions;
    }
}
