package seng202.team4;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javafx.application.Application;

/**
 * Basic wrapper class for running the FXML application.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class App {
    private static final Logger log = LogManager.getLogger(App.class);

    /**
     * Method to run the application
     * @param args command line arguments
     */
    public static void main(String[] args) {
        log.info("Running application...");
        Application.launch(MainWindow.class, args);
    }
}