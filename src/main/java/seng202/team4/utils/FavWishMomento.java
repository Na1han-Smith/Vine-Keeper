package seng202.team4.utils;

public class FavWishMomento<T> implements Memento<T>{
    private final String fxmlPath;
    private final Class<T> controller;
    private final boolean isFavourites;

    public FavWishMomento(boolean isFavourites, String fxmlPath, Class<T> controller) {
        this.fxmlPath = fxmlPath;
        this.controller = controller;
        this.isFavourites = isFavourites;
    }
    @Override
    public String getFxmlPath() {
        return fxmlPath;
    }
    @Override
    public Class<T> getController() {
        return controller;
    }

    public boolean getIsFavourites() {
        return isFavourites;
    }
}
