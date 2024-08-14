package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the main window of VineKeeper
 * Injects fxml files into boarderPane
 */
public class MainPageController {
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
    private BorderPane pagePane;
    private Stage stage;

    /**
     * Initialises the main window to the table view
     * @param stage stage to load
     */
    public void init(Stage stage) {
        this.stage = stage;
        setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
        stage.sizeToScene();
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

            // Optionally, initialize the controller here if needed
            if (controllerClass.isInstance(controller)) {
                // Perform any additional setup with the controller here
            }
            pagePane.setCenter(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the event when the "Wine Guide" button is pressed.
     * Loads wine guide view into {@link BorderPane} with corresponding fxml file path and its controller
     */
    @FXML
    private void onWineGuidePressed() {
        setMainDisplay("/fxml/wine_guide.fxml", WineGuideController.class);
    }

    // Placeholder methods for other button events, which should be implemented as needed.
    @FXML
    private void onVinekeeperPressed() { setMainDisplay("/fxml/table_view.fxml", TableViewController.class); }
    @FXML
    private void onMenuPressed() {}
    @FXML
    private void onFavouritesIconPressed() {}
    @FXML
    private void onWishlistIconPressed() {}
    @FXML
    private void onHomePressed() { setMainDisplay("/fxml/table_view.fxml", TableViewController.class); }
    @FXML
    private void onMapPressed() {}
    @FXML
    private void onGraphPressed() {}
    @FXML
    private void onTastingNotesPressed() {}
    @FXML
    private void onFavouritesPressed() {}
    @FXML
    private void onWishlistPressed() {}
    @FXML
    private void onCloseButtonPressed() {}
    @FXML
    private void onUploadSourcePressed() {}
    @FXML
    private void onAddEntryPressed() {}
}