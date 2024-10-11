package seng202.team4.services;

import seng202.team4.models.Winery;
import seng202.team4.repository.WineryDAO;

import java.util.List;

public class WineryService {
    private final WineryDAO wineryDAO;

    /**
     * Constructs a new WineryService object.
     * This initializes the WineryDAO instance which
     * is responsible for interacting with the database.
     */
    public WineryService() {
        wineryDAO = new WineryDAO();
    }

    /**Service implementation of the WineryDAO getBatch method that gets the wineries from a country
     * @param parameters List containing one element the country the wineries are in
     * @return A list of Winery objects
     */
    public List<Winery> getWineries(List<String> parameters){
        return wineryDAO.getBatch(parameters);
    }
    public boolean add(Winery entry){
        return wineryDAO.add(entry);
    }

    public boolean delete(String entry){
        return wineryDAO.delete(entry);
    }

    public Winery getOne(String name){
        return wineryDAO.getOne(name);
    }
}
