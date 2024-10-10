package seng202.team4.services;

import seng202.team4.models.Location;
import seng202.team4.repository.LocationDAO;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for handling DAO for accessing Locations and attributes from the database.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class LocationService {
    private final LocationDAO locationDAO;

    /**
     * Constructs a new LocationService object.
     * This initializes the LocationDAO instance which
     * is responsible for interacting with the database.
     */
    public LocationService() {
        locationDAO = new LocationDAO();
    }

    /**
     * Adds a new location to the database.
     * @param location The location to add.
     * @return {@code true} if the location was added successfully, {@code false} otherwise.
     */
    public boolean add(Location location) {
        return locationDAO.add(location);
    }

    /**
     * Updates an existing location in the database.
     * @param id The ID of the location to update.
     * @param location The updated location data.
     * @return The number of rows affected by the update.
     */
    public int update(int id, Location location) {
        return locationDAO.update(id, location);
    }

    /**
     * Retrieves a location by its ID.
     * @param id The ID of the location to retrieve.
     * @return The {@link Location} object associated with the specified ID, or {@code null} if not found.
     */
    public Location getOne(int id) {
        return locationDAO.getOne(id);
    }

    /**
     * Retrieves a list of all countries where locations are available.
     * @return the ArrayList of countries
     */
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

    /**
     * Retrieves a list of all regions where locations are available.
     * @return the ArrayList of regions
     */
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
