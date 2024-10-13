package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.models.Wine;
import seng202.team4.utils.History;
import seng202.team4.utils.Memento;
import seng202.team4.utils.Originator;

import java.io.IOException;
import java.util.List;

/**
 * Controller for the main window of VineKeeper
 * Injects fxml files into boarderPane
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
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
    public Button backButton;
    @FXML
    private BorderPane pagePane;
    private boolean isFavourites;
    private boolean fromIndividual;
    private Node originalCenter;
    private Node originalTop;
    private Wine individualWine;
    private Originator currentController;
    private ObservableList<Wine> wines = FXCollections.observableArrayList();
    private Stage stage;
    private ObservableList<Wine> currentWines;
    private List<String> parameters;

    /**
     * Initialises the main window to the table view
     * @param stage stage to load
     */
    public void init(Stage stage) {
        this.stage = stage;
        setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
        stage.sizeToScene();
        stage.setTitle("VineKeeper - Home");
        backButton.setDisable(true);
        optionsBar.setVisible(false);
    }

    public ObservableList<Wine> getWines() {
        return wines;
    }

    public void setWines(ObservableList<Wine> wines) {
        System.out.println("setting wines");
        this.wines.setAll(wines);
    }

    public void setCurrentWines(ObservableList<Wine> currentWines) {
        this.currentWines = currentWines;
    }

    public ObservableList<Wine> getCurrentWinesWines() {
        return currentWines;
    }

    public void setParameters(List<String> parameters) {
        this.parameters = parameters;
    }

    public List<String> getParameters() {
        return parameters;
    }

    /**
     * Loads and displays content in the center of the {@link BorderPane}.
     * Optionally performs initialisation on the controller if needed.
     * @param fxmlPath The path to the FXML file to load.
     * @param controllerClass The class type of the controller associated with the FXML file.
     * @param <T> The type of the controller.
     */
    public <T extends Originator> void setMainDisplay(String fxmlPath, Class<T> controllerClass) {
        if (History.getLength() > 0){
            backButton.setDisable(false);
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Pane content = loader.load();
            T controller = loader.getController();
            this.currentController = controller;

            // some controllers require extra setup
            if (controller instanceof FavsWishController favsWishController) {
                favsWishController.setIsFavourites(this, isFavourites);  // Needs to know to set up for favourites or wishlist
            } else if (controller instanceof TableViewController tableViewController) {
                tableViewController.setMainPageController(this);  // Needs MainPageController to run new entry scene
            } else if (controller instanceof IndividualWineController individualWineController) {
                individualWineController.setMainPageController(this);
            } else if (controller instanceof TastingNotesController tastingNotesController) {
                tastingNotesController.setupTastingNotesPage(this, fromIndividual);
            } else if (controller instanceof DataVisualisationController dataVisualisationController) {
                dataVisualisationController.setMainPageController(this);
            }
            pagePane.setCenter(content);
        } catch (IOException e) {
            log.error("Failed to load FXML file: {}", fxmlPath, e);
        } catch (IllegalStateException e) {
            log.error("Failed to initialize controller for FXML file: {}", fxmlPath, e);
        } catch (Exception e) {
            log.error("An unexpected error occurred while loading the FXML file: {}", fxmlPath, e);
        }
    }

    /**
     * Restores the state of the controller from a given Memento object.
     */
    public void restorePage(){
        Memento memento = History.getLastMemento();
        if (memento != null) {
            String fxmlPath = memento.getFxmlPath();
            Class<? extends Originator> controllerClass = memento.getController();

            setMainDisplay(fxmlPath, controllerClass);
            currentController.restoreState(memento);
        }
        if (History.getLength() == 0){
            backButton.setDisable(true);
        }
    }

    /**
     * Stores the current page state, allowing it to be restored later.
     */
    public void savePage(){
        currentController.saveState();
    }

    /**
     * Displays the Add Entry page by loading its FXML and setting its controller.
     * This method hides the original content of the {@link BorderPane} and replaces it with the
     * Add Entry page content. It also stores the current top and center regions of the {@link BorderPane}
     * to restore later.
     */
    public void launchAddEntryPage(int id){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/add_entry.fxml"));
            Pane addEntryContent = loader.load();
            AddEntryController addEntryController = loader.getController();
            addEntryController.setMainPageController(this);

            addEntryController.setWine(id);

            originalTop = outerPagePane.getTop();
            originalCenter = outerPagePane.getCenter();
            outerPagePane.getChildren().clear();
            outerPagePane.getChildren().add(addEntryContent);

        } catch (IOException e) {
            log.error("Error loading the add entry page", e);
        }
    }

    /**
     * Resets the main page to its original state by restoring the previously stored layout.
     * This method clears the current content of the {@link BorderPane} and restores the original
     * top and center regions. It also makes the header bar visible again.
     */
    public void resetMainPage() {
        outerPagePane.getChildren().clear();
        outerPagePane.setTop(originalTop);
        outerPagePane.setCenter(originalCenter);
        headerBar.setVisible(true);
    }

    /**
     * Handles the event when the "Favourites" is pressed in the menubar.
     * Loads the Favourites page into the {@link BorderPane}.
     */
    public void launchFavourites() {
        optionsBar.setVisible(false);
        isFavourites = true;
        savePage();
        stage.setTitle("VineKeeper - Your Favourites");
        setMainDisplay("/fxml/favourites_wishlist.fxml", FavsWishController.class);
    }

    /**
     * Handles the event when the "Wishlist" is pressed in the menubar.
     * Loads the Wishlist page into the {@link BorderPane}.
     */
    public void launchWishlist() {
        optionsBar.setVisible(false);
        isFavourites = false;
        savePage();
        stage.setTitle("VineKeeper - Your Wishlist");
        setMainDisplay("/fxml/favourites_wishlist.fxml", FavsWishController.class);
    }

    /**
     * Handles the event when the "VineKeeper" logo is pressed in the header, or "Home" in the sidebar.
     * Loads the main table view into the {@link BorderPane}.
     */
    public void launchTableView() {
        optionsBar.setVisible(false);
        if (currentController instanceof TableViewController) {
            ((TableViewController) currentController).refreshPage();
        } else {
            savePage();
            setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
        }
        stage.setTitle("VineKeeper - Home");
    }

    public void checkTableView() {
        if (currentController instanceof TableViewController) {
            ((TableViewController) currentController).setRefreshPageTrue();
            ((TableViewController) currentController).refreshPage();
            ((TableViewController) currentController).setRefreshPageFalse();
        }
    }

    @FXML
    private void onFavouritesIconPressed() {
        launchFavourites();
    }

    @FXML
    private void onFavouritesPressed() {
        launchFavourites();
    }

    @FXML
    private void onWishlistIconPressed() {
        launchWishlist();
    }

    @FXML
    private void onWishlistPressed() {
        launchWishlist();
    }

    @FXML
    private void onHomePressed() {
        launchTableView();
    }

    @FXML
    private void onTastingNotesPressed() {
        optionsBar.setVisible(false);
        savePage();
        stage.setTitle("VineKeeper - Tasting Notes");
        setMainDisplay("/fxml/tasting_notes.fxml", TastingNotesController.class);
    }

    @FXML
    private void onBackButtonPressed() {
        restorePage();
    }

    /**
     * Handles the event when the "Wine Guide" button is pressed.
     * Loads wine guide view into {@link BorderPane} with corresponding fxml file path and its controller.
     */
    @FXML
    private void onWineGuidePressed() {
        optionsBar.setVisible(false);
        savePage();
        stage.setTitle("VineKeeper - Wine Guide");
        setMainDisplay("/fxml/wine_guide.fxml", WineGuideController.class);
    }

    @FXML
    private void onVinekeeperPressed() {
        launchTableView();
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
    private void onMapPressed() {
        savePage();
        optionsBar.setVisible(false);
        setMainDisplay("/fxml/mapping.fxml", MappingController.class);
    }

    @FXML
    private void onGraphPressed() {
        optionsBar.setVisible(false);
        savePage();
        stage.setTitle("VineKeeper - Graph View");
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

    public Stage getStage() {
        return stage;
    }
}