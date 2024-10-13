package seng202.team4.utils;
/**
 * An interface to provide a standard type for the history list to store and require methods that are consistent across all mementos.
 * The concrete implementations further specify more details about a page to be saved.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public interface Memento {

     /**
      * Returns the path of the FXML file associated with the memento.
      * @return String of the FXML path.
      */
     String getFxmlPath();

     /**
      * Returns the controller class associated with the memento.
      * @return The controller responsible for managing state.
      */
     Class<? extends Originator> getController();
}
