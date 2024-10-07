package seng202.team4.utils;
/**
 * An interface to provide a standard type for the history list to store and require methods that are consistent across all momentos.
 * The concrete implementations further specify more details about a page to be saved.
 * */
public interface Memento {
     String getFxmlPath();
     Class<? extends Originator> getController();
}
