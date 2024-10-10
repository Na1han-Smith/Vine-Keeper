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
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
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

    /**
     * Retrieves a wine entry by its ID.
     * @param id The ID of the wine entry to retrieve.
     * @return The {@link Wine} object associated with the specified ID, or {@code null} if not found.
     */
    public Wine getOne(int id){return wineDAO.getOne(id); }

    /**
     * Updates an existing wine entry in the database.
     * @param id The ID of the wine entry to update.
     * @param entry The updated wine data.
     * @return The number of rows affected by the update.
     */
    public int update(int id, Wine entry) {return wineDAO.update(id, entry); }

    /**
     * Adds a new wine entry to the database.
     * @param entry The wine entry to add.
     * @return {@code true} if the wine was added successfully, {@code false} otherwise.
     */
    public boolean add(Wine entry) {return wineDAO.add(entry); }

    /**
     * Deletes a wine entry from the database by its ID.
     * @param id The ID of the wine entry to delete.
     * @return {@code true} if the wine was deleted successfully, {@code false} otherwise.
     */
    public boolean delete(int id) {return wineDAO.delete(id); }

    /**
     * Returns a list of vintage years as strings, from the oldest year in the database
     * to the current year.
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

    /**
     * Retrieves a batch of wines based on specified parameters.
     * @param parameters The list of parameters for filtering the wines.
     * @return A list of {@link Wine} objects that match the specified parameters.
     */
    public List<Wine> getBatch(List<String> parameters) {
        return wineDAO.getBatch(parameters);
    }

    /**
     * Retrieves the average values for a batch of wines based on specified parameters and axes.
     * @param parameters The list of parameters for filtering the wines.
     * @param axis The axes for which to retrieve averages.
     * @return A {@link HashMap} containing average values.
     */
    public HashMap<String, Integer> getAverageBatch(List<String> parameters, List<String> axis) {return wineDAO.getGraphBatch(parameters, axis);
    }

    /**
     * Sorts a list of wines based on a specified value.
     * @param sortByValue The attribute by which to sort the wines.
     * @return A list of sorted {@link Wine} objects.
     */
    public List<Wine> sortBy(String sortByValue) {
        return wineDAO.sortBy(sortByValue);
    }

    /**
     * Retrieves the oldest vintage year in the database.
     * @return The oldest year as an integer.
     */
    public int getOldestYear() {
        return oldestYear;
    }

    /**
     * Retrieves a list of wines marked as favorites.
     * @return A list of favorite {@link Wine} objects.
     */
    public List<Wine> getFavourites() {return wineDAO.getFaveWish("Favourites"); }

    /**
     * Retrieves a list of wines in the wishlist.
     * @return A list of wishlist {@link Wine} objects.
     */
    public List<Wine> getWishlist() {return wineDAO.getFaveWish("Wishlist"); }

    /**
     * Retrieves a list of noted wines.
     * @return A list of noted {@link Wine} objects.
     */
    public List<Wine> getNotedWines() { return wineDAO.getNotedWines(); }

    /**
     * Retrieves the last assigned ID from the database.
     * @return The last ID as an integer.
     */
    public int getLastID() { return wineDAO.getLastID(); }
    public int getNumWinesFromRegion(String region){
        return wineDAO.getNumWinesFromRegion(region);
    }

    /**
     * Checks if a wine entry is a duplicate of an existing entry in the database.
     * @param wine The {@link Wine} object to check for duplicates.
     * @return {@code true} if a duplicate is found, {@code false} otherwise.
     */
    public boolean isDuplicate(Wine wine) {
        List<String> parameters = new ArrayList<String>((Collections.nCopies(10, null)));
        parameters.set(0,wine.getName() + " " + wine.getWinery());
        parameters.set(1,wine.getCountry());
        parameters.set(3, wine.getVariety());
        parameters.set(4, Integer.toString(wine.getVintage()));
        parameters.set(5, Integer.toString(Year.now().getValue()));
        List<Wine> matches = wineDAO.getBatch(parameters);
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
