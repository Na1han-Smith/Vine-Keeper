package seng202.team4.utils;

import seng202.team4.gui.FavsWishController;
/**
 * A concrete implementation of the momento interface that includes further info about the state
 * of the page whether it was favourites or wishlist.
 * */
public class FavWishMomento implements Memento{
    private final String fxmlPath;
    private final Class<FavsWishController> controller;
    private final boolean isFavourites;

    public FavWishMomento(boolean isFavourites, String fxmlPath, Class<FavsWishController> controller) {
        this.fxmlPath = fxmlPath;
        this.controller = controller;
        this.isFavourites = isFavourites;
    }
    @Override
    public String getFxmlPath() {
        return fxmlPath;
    }
    @Override
    public Class<FavsWishController> getController() {
        return controller;
    }

    public boolean getIsFavourites() {
        return isFavourites;
    }
}
