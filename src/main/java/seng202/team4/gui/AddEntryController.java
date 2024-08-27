package seng202.team4.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;


public class AddEntryController {
    @FXML
    private TextField wineryTextField;
    @FXML
    private TextField wineNameTextField;
    @FXML
    private MenuButton countryMenuButton;
    @FXML
    private MenuButton regionMenuButton;
    @FXML
    private ComboBox vintageComboBox;
    @FXML
    private ComboBox varietyComboBox;
    @FXML
    private TextField priceTextField;
    @FXML
    private TextArea descriptionTextArea;
    @FXML
    private TextField scoreTextField;
    @FXML
    private TextField award1TextField;
    @FXML
    private TextField award2TextField;
    @FXML
    private TextField award3TextField;
    @FXML
    private TextField award4TextField;
    @FXML
    private TextField award5TextField;
    @FXML
    private TextField taster1TextField;
    @FXML
    private TextField taster2TextField;
    @FXML
    private TextField taster3TextField;
    @FXML
    private TextField taster4TextField;
    @FXML
    private TextField taster5TextField;
    @FXML
    private Button submitEntryButton;
    @FXML
    private Button exitEntryButton;
    @FXML
    private Label submitResultLabel;
    private MainPageController mainPageController;

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
    }
    /**
     * Handles the action event to stop the Add Entry process and return to the main table view.
     * <p>
     * This method resets the main page and then displays the table view.
     * </p>
     *
     * @param actionEvent The action event that triggered this method.
     */
    @FXML
    private void stopAddEntry(ActionEvent actionEvent) {
        mainPageController.resetMainPage();
        mainPageController.setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
    }
    @FXML
    private void addEntry(ActionEvent actionEvent) {
    }


















}
