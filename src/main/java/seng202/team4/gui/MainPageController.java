package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.models.Wine;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Controller for the main window of VineKeeper
 * Injects fxml files into boarderPane
 */
public class MainPageController {
    private static final Logger log = LogManager.getLogger(MainPageController.class);
    @FXML
    public Button wishlistIconButton;
    @FXML
    public Button favouritesIconButton;
    @FXML
    public Button menuButton;
    @FXML
    public Button vinekeeperButton;
    @FXML
    public ComboBox countryDropdown;
    @FXML
    public ComboBox varietyDropdown;
    @FXML
    public ComboBox yearMinDropdown;
    @FXML
    public ComboBox regionDropdown;
    @FXML
    public TextField priceMinField;
    @FXML
    public TextField priceMaxField;
    @FXML
    public ComboBox yearMaxDropdown;
    @FXML
    public Button uploadSourceButton;
    @FXML
    public ComboBox sorByDropdown;
    @FXML
    public Button addEntryButton;
    @FXML
    public TextField searchField;
    @FXML
    public TableView mainTableView;
    @FXML
    public Button mapButton;
    @FXML
    public Button graphButton;
    @FXML
    public Button wineGuideButton;
    @FXML
    public Button tastingNotesButton;
    @FXML
    public Button favouritesButton;
    @FXML
    public Button wishlistButton;
    @FXML
    public Button closeButton;
    @FXML
    public Button homeButton;
    @FXML
    public GridPane optionsBar;
    @FXML
    public AnchorPane headerBar;
    @FXML
    public BorderPane outerPagePane;
    @FXML
    private BorderPane pagePane;
    private boolean isFavourites;
    private boolean fromIndividual;
    private Node originalCenter;
    private Node originalTop;
    private Wine individualWine;

    /**
     * Initialises the main window to the table view
     * @param stage stage to load
     */
    public void init(Stage stage) {
        setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
        stage.sizeToScene();
        optionsBar.setVisible(false);
    }

    /**
     * Loads and displays content in the center of the {@link BorderPane}.
     * Optionally performs initialization on the controller if needed.
     * @param fxmlPath The path to the FXML file to load.
     * @param controllerClass The class type of the controller associated with the FXML file.
     * @param <T> The type of the controller.
     */
    public <T> void setMainDisplay(String fxmlPath, Class<T> controllerClass) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Pane content = loader.load();
            T controller = loader.getController();

            // some controllers require extra setup
            if (controller instanceof FavsWishController favsWishController) {
                favsWishController.setIsFavourites(this, isFavourites);  // Needs to know to set up for favourites or wishlist
            } else if (controller instanceof TableViewController tableViewController) {
                tableViewController.setMainPageController(this);  // Needs MainPageController to run new entry scene
            } else if (controller instanceof IndividualWineController individualWineController) {
                individualWineController.setMainPageController(this);
            } else if (controller instanceof TastingNotesController tastingNotesController) {
                tastingNotesController.setMainPageController(this, fromIndividual);
            }
            pagePane.setCenter(content);
        } catch (IOException e) {
            log.error("Failed to load FXML file: {}", fxmlPath, e);
            e.printStackTrace();
        } catch (IllegalStateException e) {
            log.error("Failed to initialize controller for FXML file: {}", fxmlPath, e);
            e.printStackTrace();
        } catch (Exception e) {
            log.error("An unexpected error occurred while loading the FXML file: {}", fxmlPath, e);
            e.printStackTrace();
        }
    }

    /**
     * Displays the Add Entry page by loading its FXML and setting its controller.
     * <p>
     * This method hides the original content of the {@link BorderPane} and replaces it with the
     * Add Entry page content. It also stores the current top and center regions of the {@link BorderPane}
     * to restore later.
     * </p>
     *
     * @throws IOException If loading the FXML file fails.
     */
    void launchAddEntryPage(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/add_entry.fxml"));
            Pane addEntryContent = loader.load();
            AddEntryController addEntryController = loader.getController();
            addEntryController.setMainPageController(this);

            originalTop = outerPagePane.getTop();
            originalCenter = outerPagePane.getCenter();
            outerPagePane.getChildren().clear();
            outerPagePane.getChildren().add(addEntryContent);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Resets the main page to its original state by restoring the previously stored layout.
     * <p>
     * This method clears the current content of the {@link BorderPane} and restores the original
     * top and center regions. It also makes the header bar visible again.
     * </p>
     */
    public void resetMainPage() {
        outerPagePane.getChildren().clear();
        outerPagePane.setTop(originalTop);
        outerPagePane.setCenter(originalCenter);
        headerBar.setVisible(true);
    }

    /**
     * Handles the event when the "Wine Guide" button is pressed.
     * Loads wine guide view into {@link BorderPane} with corresponding fxml file path and its controller.
     */
    @FXML
    private void onWineGuidePressed() {
        optionsBar.setVisible(false);
        setMainDisplay("/fxml/wine_guide.fxml", WineGuideController.class);
    }

    @FXML
    private void onVinekeeperPressed() {
        optionsBar.setVisible(false);
        setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
    }

    @FXML
    private void onFavouritesIconPressed() {
        optionsBar.setVisible(false);
        isFavourites = true;
        setMainDisplay("/fxml/favourites_wishlist.fxml", FavsWishController.class);
    }

    @FXML
    private void onWishlistIconPressed() {
        optionsBar.setVisible(false);
        isFavourites = false;
        setMainDisplay("/fxml/favourites_wishlist.fxml", FavsWishController.class);
    }

    @FXML
    private void onHomePressed() {
        optionsBar.setVisible(false);
        setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
    }

    @FXML
    private void onTastingNotesPressed() {
        optionsBar.setVisible(false);
        setMainDisplay("/fxml/tasting_notes.fxml", TastingNotesController.class);
    }

    @FXML
    private void onFavouritesPressed() {
        optionsBar.setVisible(false);
        isFavourites = true;
        setMainDisplay("/fxml/favourites_wishlist.fxml", FavsWishController.class);
    }

    @FXML
    private void onWishlistPressed() {
        optionsBar.setVisible(false);
        isFavourites = false;
        setMainDisplay("/fxml/favourites_wishlist.fxml", FavsWishController.class);
    }

    @FXML
    private void onMenuPressed() {
        optionsBar.setVisible(true);
    }

    @FXML
    private void onCloseButtonPressed() {
        optionsBar.setVisible(false);
    }

    @FXML
    private void onMapPressed() {}

    @FXML
    private void onGraphPressed() {
        optionsBar.setVisible(false);
        setMainDisplay("/fxml/data_visualisation.fxml", DataVisualisationController.class);
    }

    public void setWine(Wine wine) {
        this.individualWine = wine;
    }

    public Wine getWine() {
        return individualWine;
    }

    public void setFromIndividual(boolean fromIndividual) {
        this.fromIndividual = fromIndividual;
    }
}