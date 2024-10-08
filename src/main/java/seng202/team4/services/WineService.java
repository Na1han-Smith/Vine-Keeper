package seng202.team4.services;

import seng202.team4.models.Wine;
import seng202.team4.repository.WineDAO;

import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Service class for handling DAO for accessing Wines and attributes from the database.
 */
public class WineService {
    private final WineDAO wineDAO;
    int oldestYear;

    /**
     * Construct a new WineDAO object to use for interacting with the
     * database to perform operations related to wines,
     * such as retrieving, updating, adding, and deleting entries.
     */
    public WineService() {
        wineDAO = new WineDAO();
    }

    // call wineDAO functions
    public Wine getOne(int id){return wineDAO.getOne(id); }
    public int update(int id, Wine entry) {return wineDAO.update(id, entry); }
    public boolean add(Wine entry) {return wineDAO.add(entry); }
    public boolean delete(int id) {return wineDAO.delete(id); }

    /**
     * Returns a list of vintage years as strings, from the oldest year in the database
     * to the current year.
     *
     * @return An {@link ArrayList} of vintage years as {@link String}.
     */
    public ArrayList<String> getVintageRange() {
        List<Integer> vintages = wineDAO.getUniqueAttributes("Vintage");
        int oldestYear = Collections.min(vintages);
        ArrayList<String> vintageNames = new ArrayList<>();
        for (int i = Year.now().getValue(); i >= oldestYear; i--) {
            vintageNames.add(Integer.toString(i));
        }
        return vintageNames;
    }

    /**
     * Calls the getUniqueAttributes method in wineDAO to get all distinct wine varieties from WineTable.
     * @return list of unique wine varieties
     */
    public List<String> getVarieties() {
        return wineDAO.getUniqueAttributes("Variety");
    }

    /**
     * Calls getUniqueAttributes method in wineDAO and finds the min and max price from a list of unique prices in WineTable.
     * Used by TableViewService.java to update price selection options in GUI dropdown.
     * @return list where first item is the minimum price in WineTable, and second item is the maximum price.
     */
    public List<Double> getPriceMinMax() {
        List<Double> priceRange = wineDAO.getUniqueAttributes("Price");
        return new ArrayList<>(List.of(Collections.min(priceRange), Collections.max(priceRange)));
    }

    public List<Wine> getBatch(List<String> parameters) {
        return wineDAO.getBatch(parameters);
    }

    public HashMap<String, Integer> getAverageBatch(List<String> parameters, List<String> axis) {return wineDAO.getGraphBatch(parameters, axis);
    }

    public List<Wine> sortBy(String sortByValue) {
        return wineDAO.sortBy(sortByValue);
    }

    public int getOldestYear() {
        return oldestYear;
    }

    public List<Wine> getFavourites() {return wineDAO.getFaveWish("Favourites"); }

    public List<Wine> getWishlist() {return wineDAO.getFaveWish("Wishlist"); }

    public List<Wine> getNotedWines() { return wineDAO.getNotedWines(); }

    public int getLastID() { return wineDAO.getLastID(); }


    public boolean isDuplicate(Wine wine) {
        List<String> parameters = new ArrayList<String>();
        parameters.add("0");
        parameters.add(wine.getName() + " " + wine.getWinery());
        parameters.add(wine.getCountry());
        parameters.add(null);
        parameters.add(wine.getVariety());
        parameters.add(Integer.toString(wine.getVintage()));
        parameters.add(Integer.toString(Year.now().getValue()));
        parameters.add(null);
        parameters.add(null);
        parameters.add(null);
        List<Wine> matches = wineDAO.getBatch(parameters);
        System.out.println(matches);
        if (matches == null || matches.isEmpty()) { // no matches, no possible duplicates
            return false;
        }
        for (Wine match: matches) { // if any wines show up in batch, check that they are equal
            if (wine.equals(match)) {
                return true;
            }
        }
        return false; // no duplicates found
    }
}
