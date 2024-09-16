package seng202.team4.services;

import seng202.team4.models.Wine;
import seng202.team4.repository.WineDAO;

import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Service class for handling DAO for accessing Wines and attributes from the database.
 */
public class WineService {
    private final WineDAO wineDAO;
    int oldestYear;
    int currentYear;

    public WineService() {
        wineDAO = new WineDAO();
    }

    public Wine getOne(int id){
        return wineDAO.getOne(id);
    }
    public int update(int id, Wine entry) {
        return wineDAO.update(id, entry);
    }
    public boolean add(Wine entry) {
        return wineDAO.add(entry);
    }
    public boolean delete(int id) {return wineDAO.delete(id);}


    public ArrayList<String> getVintages() {
        ArrayList<String> parameters = new ArrayList<>();
        parameters.add("Vintage");
        List<Wine> wines = wineDAO.getWines(parameters);

        ArrayList<Integer> vintages = new ArrayList<Integer>();
        for (Wine wine : wines) {
            vintages.add(wine.getVintage());
        }

        oldestYear = Collections.min(vintages);
        currentYear = Year.now().getValue();
        ArrayList<String> vintagesNames = new ArrayList<>();
        for (int i = oldestYear; i <= currentYear; i++) {
            vintagesNames.add(Integer.toString(i));
        }

        return vintagesNames;
    }

    public ArrayList<String> getVarieties() {
        ArrayList<String> parameters = new ArrayList<>();
        parameters.add("Variety");
        List<Wine> wines = wineDAO.getWines(parameters);
        ArrayList<String> varieties = new ArrayList<String>();

        for (Wine wine : wines) {
            varieties.add(wine.getVariety());
        }

        return varieties;
    }

    public List<Wine> getBatch(List<String> parameters) {
        return wineDAO.getBatch(parameters);
    }

    public List<Wine> sortBy(String sortByValue) {
        return wineDAO.sortBy(sortByValue);
    }

    public int getOldestYear() {
        return oldestYear;
    }

}
