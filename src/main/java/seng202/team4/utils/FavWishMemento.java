package seng202.team4.utils;

import seng202.team4.gui.FavsWishController;
/**
 * A concrete implementation of the momento interface that includes further info about the state
 * of the page whether it was favourites or wishlist.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 * */
public class FavWishMemento implements Memento{
    private final String fxmlPath;
    private final Class<FavsWishController> controller;
    private final boolean isFavourites;

    /**
     * Constructs a FavWishMemento object with the specified parameters.
     * @param isFavourites A boolean indicating if the state is for favorites.
     * @param fxmlPath The path to the associated FXML file.
     * @param controller The class of the associated controller.
     */
    public FavWishMemento(boolean isFavourites, String fxmlPath, Class<FavsWishController> controller) {
        this.fxmlPath = fxmlPath;
        this.controller = controller;
        this.isFavourites = isFavourites;
    }

    /**
     * Retrieves the FXML path associated with this memento.
     * @return The path as a {@link String}.
     */
    @Override
    public String getFxmlPath() {
        return fxmlPath;
    }

    /**
     * Retrieves the controller class associated with this memento.
     * @return The {@link Class} of the FavsWishController.
     */
    @Override
    public Class<FavsWishController> getController() {
        return controller;
    }

    /**
     * Checks if the current state is for the favorites page.
     * @return {@code true} if the state is for favorites, {@code false} if for wishlist.
     */
    public boolean getIsFavourites() {
        return isFavourites;
    }
}
