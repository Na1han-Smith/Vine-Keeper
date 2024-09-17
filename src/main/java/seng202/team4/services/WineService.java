package seng202.team4.services;

import seng202.team4.models.Wine;
import seng202.team4.repository.WineDAO;

import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for handling DAO for accessing Wines and attributes from the database.
 */
public class WineService {
    private final WineDAO wineDAO;
    int oldestYear;
    int currentYear;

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


    public ArrayList<String> getVintageRange() {
        List<Integer> vintages = wineDAO.getUniqueAttributes("Vintage");
        int oldestYear = Collections.min(vintages);
        ArrayList<String> vintageNames = new ArrayList<>();
        for (int i = oldestYear; i <= Year.now().getValue(); i++) {
            vintageNames.add(Integer.toString(i));
        }
        return vintageNames;
    }

    /**
     * Calls the getUniqueAttributes method in wineDAO to get all distinct wine varieties from WineTable.
     * @return list of unique wine varieties
     */
    public List<String> getVarieties() {
        List<String> varieties = wineDAO.getUniqueAttributes("Variety");
        return varieties;
    }

    /**
     * Calls getUniqueAttributes method in wineDAO and finds the min and max price from a list of uniqe prices in WineTable.
     * Used by TableViewService.java to update price selection options in GUI dropdown.
     * @return list where first item is the minimum price in WineTable, and second item is the maximum price.
     */
    public List<Double> getPriceMinMax() {
        List<Double> priceRange = wineDAO.getUniqueAttributes("Price");
        List<Double> MinMax = new ArrayList<>(List.of(Collections.min(priceRange), Collections.max(priceRange)));
        return MinMax;
    }

    /**
     *
     * @param parameters
     * @return list of Wine objects returned by getBatch
     */
    public List<Wine> getBatch(List<String> parameters) {
        return wineDAO.getBatch(parameters);
    }

    public List<Wine> sortBy(String sortByValue) {
        return wineDAO.sortBy(sortByValue);
    }

    public int getOldestYear() {
        return oldestYear;
    }

    public List<Wine> getFavourites() {return wineDAO.getFaveWish("Favourites"); }

    public List<Wine> getWishlist() {return wineDAO.getFaveWish("Wishlist"); }

    public List<Wine> getNotedWines() {return wineDAO.getNotedWines(); }

}
