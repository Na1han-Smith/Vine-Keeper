package seng202.team4.services;

import seng202.team4.models.Wine;
import seng202.team4.repository.WineDAO;

import java.util.List;

public class WineService {
    private final WineDAO wineDAO;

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
    public boolean delete(int id) {return wineDAO.delete(id); }

    public List<Wine> getFavourites() {return wineDAO.getFaveWish("Favourites"); }

    public List<Wine> getWishlist() {return wineDAO.getFaveWish("Wishlist"); }

    public List<Wine> getNotedWines() {return wineDAO.getNotedWines(); }

}
