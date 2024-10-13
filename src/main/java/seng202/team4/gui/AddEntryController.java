package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import seng202.team4.models.Wine;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.WineService;
import seng202.team4.services.AddEntryService;
import seng202.team4.services.LocationService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.utils.History;

import java.util.*;

/**
 * The AddEntryController class is responsible for managing the Add Wine Entry screen in the GUI.
 * This controller communicates with services to retrieve and store wine-related data.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class AddEntryController {
    @FXML
    private Label headerLabel;
    @FXML
    private TextField wineryTextField;
    @FXML
    private TextField wineNameTextField;
    @FXML
    private ComboBox<String> countryMenuButton;
    @FXML
    private ComboBox<String> regionMenuButton;
    @FXML
    private ComboBox<String> vintageComboBox;
    @FXML
    private ComboBox<String> varietyComboBox;
    @FXML
    private TextField priceTextField;
    @FXML
    private TextArea descriptionTextArea;
    @FXML
    private TextField scoreTextField1;
    @FXML
    private TextField scoreTextField2;
    @FXML
    private TextField scoreTextField3;
    @FXML
    private TextField scoreTextField4;
    @FXML
    private TextField scoreTextField5;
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
    private Label submitResultLabel;
    @FXML
    private Button vinekeeperButton;
    @FXML
    private Button backButton;
    private List<TextField> scores;
    private List<TextField> tasters;
    private List<TextField> awards;
    /**
     * A list of awards associated with the wine.
     * This list holds the names of awards that the wine has received.
     */
    public List<String> awardsList = new ArrayList<>();

    /**
     * A list of tasters who have evaluated the wine.
     * This list contains the names of individuals or organisations who have tasted and reviewed the wine.
     */
    public List<String> tastersList = new ArrayList<>();

    /**
     * A list of scores given by tasters for the wine.
     * This list holds the scores assigned to the wine by tasters, on a scale 0-100.
     */
    public List<Integer> scoresList = new ArrayList<>();
    private MainPageController mainPageController;
    private LocationService locationService;
    private WineService wineService;
    private int wineID;
    private Wine wine;
    private static final Logger log = LogManager.getLogger(WineDAO.class);

    /**
     * Default constructor for {@code AddEntryController}.
     * Initializes a new instance of the controller.
     */
    public AddEntryController() {
    }

    /**
     * Sets up the mainPageController instance.
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
    }

    /**
     * Initializes the add entry screen by setting text fields and dropdowns with filtered searchable lists.
     */
    public void initialize() {
        locationService = new LocationService();
        wineService = new WineService();
        scores = List.of(scoreTextField1, scoreTextField2, scoreTextField3, scoreTextField4, scoreTextField5);
        tasters = List.of(taster1TextField, taster2TextField, taster3TextField, taster4TextField, taster5TextField);
        awards = List.of(award1TextField, award2TextField, award3TextField, award4TextField, award5TextField);
        regionMenuButton.setDisable(true);
        submitResultLabel.setText("");

        preventSpaceAutoComplete(countryMenuButton);
        preventSpaceAutoComplete(regionMenuButton);
        preventSpaceAutoComplete(vintageComboBox);
        preventSpaceAutoComplete(varietyComboBox);

        setUpDropdowns();

        // set on actions for awards and score-tasters, so they can only be edited once the above row is not empty
        for (int j = 0; j < 4; j++) {
            int finalJ = j;
            awards.get(finalJ).setOnKeyPressed(event -> awards.get(finalJ +1).setDisable(false));
            scores.get(finalJ).setOnKeyPressed(event -> {
                if (!scores.get(finalJ).getText().isEmpty() && !tasters.get(finalJ).getText().isEmpty()) {
                    scores.get(finalJ).setStyle("");
                    scores.get(finalJ + 1).setDisable(false);
                    tasters.get(finalJ + 1).setDisable(false);
                }
            });
            tasters.get(finalJ).setOnKeyPressed(event -> {
                if (!scores.get(finalJ).getText().isEmpty() && !tasters.get(finalJ).getText().isEmpty()) {
                    tasters.get(finalJ).setStyle("");
                    scores.get(finalJ + 1).setDisable(false);
                    tasters.get(finalJ + 1).setDisable(false);
                }
            });
        }

    }

    /**
     * Sets up and populates dropdowns for countries, regions, vintages, and wine varieties
     * The country dropdown is searchable and filtered. When a valid country is selected,
     * the region dropdown is populated with relevant regions and made searchable.
     * The vintage and variety dropdowns are also searchable and filtered, populated with data
     * from the wine service. Varieties are sorted before being displayed.
     */
    private void setUpDropdowns() {
        // populate countries dropdown combo box, make it searchable and filtered
        ObservableList<String> countries = FXCollections.observableArrayList("Afghanistan", "Albania", "Algeria", "Andorra", "Angola", "Antigua and Barbuda", "Argentina", "Armenia", "Australia", "Austria", "Azerbaijan", "Bahamas", "Bahrain", "Bangladesh", "Barbados", "Belarus", "Belgium", "Belize", "Benin", "Bhutan", "Bolivia", "Bosnia and Herzegovina", "Botswana", "Brazil", "Brunei", "Bulgaria", "Burkina Faso", "Burundi", "Cabo Verde", "Cambodia", "Cameroon", "Canada", "Central African Republic", "Chad", "Chile", "China", "Colombia", "Comoros", "Congo (Congo-Brazzaville)", "Costa Rica", "Croatia", "Cuba", "Cyprus", "Czechia (Czech Republic)", "Denmark", "Djibouti", "Dominica", "Dominican Republic", "Ecuador", "Egypt", "El Salvador", "Equatorial Guinea", "Eritrea", "Estonia", "Eswatini", "Ethiopia", "Fiji", "Finland", "France", "Gabon", "Gambia", "Georgia", "Germany", "Ghana", "Greece", "Grenada", "Guatemala", "Guinea", "Guinea-Bissau", "Guyana", "Haiti", "Honduras", "Hungary", "Iceland", "India", "Indonesia", "Iran", "Iraq", "Ireland", "Israel", "Italy", "Jamaica", "Japan", "Jordan", "Kazakhstan", "Kenya", "Kiribati", "Kuwait", "Kyrgyzstan", "Laos", "Latvia", "Lebanon", "Lesotho", "Liberia", "Libya", "Liechtenstein", "Lithuania", "Luxembourg", "Madagascar", "Malawi", "Malaysia", "Maldives", "Mali", "Malta", "Marshall Islands", "Mauritania", "Mauritius", "Mexico", "Micronesia", "Moldova", "Monaco", "Mongolia", "Montenegro", "Morocco", "Mozambique", "Myanmar (Burma)", "Namibia", "Nauru", "Nepal", "Netherlands", "New Zealand", "Nicaragua", "Niger", "Nigeria", "North Korea", "North Macedonia", "Norway", "Oman", "Pakistan", "Palau", "Palestine State", "Panama", "Papua New Guinea", "Paraguay", "Peru", "Philippines", "Poland", "Portugal", "Qatar", "Romania", "Russia", "Rwanda", "Saint Kitts and Nevis", "Saint Lucia", "Saint Vincent and the Grenadines", "Samoa", "San Marino", "Sao Tome and Principe", "Saudi Arabia", "Senegal", "Serbia", "Seychelles", "Sierra Leone", "Singapore", "Slovakia", "Slovenia", "Solomon Islands", "Somalia", "South Africa", "South Sudan", "Spain", "Sri Lanka", "Sudan", "Suriname", "Sweden", "Switzerland", "Syria", "Taiwan", "Tajikistan", "Tanzania", "Thailand", "Timor-Leste", "Turkey", "Turkmenistan", "Tuvalu", "Uganda", "Ukraine", "United Arab Emirates", "United Kingdom", "US", "Uruguay", "Uzbekistan", "Vanuatu", "Vatican City", "Venezuela", "Vietnam", "Yemen", "Zambia", "Zimbabwe");
        FilteredList<String> filteredCountries = new FilteredList<>(countries);
        countryMenuButton.getEditor().textProperty().addListener(new InputFilterController(countryMenuButton, filteredCountries));
        countryMenuButton.setItems(filteredCountries);

        // set on action for country dropdown, so it populates region dropdown with relevant entries from database
        countryMenuButton.setOnAction(event -> {
            if (AddEntryService.validCountry((String) countryMenuButton.getValue())) {
                regionMenuButton.setDisable(false);
                submitResultLabel.setText("");
                ObservableList<String> regionsInCountry = FXCollections.observableArrayList(locationService.getRegions(((String) countryMenuButton.getValue()).strip())); // will do region DAO for regions in country from database
                FXCollections.sort(regionsInCountry);
                FilteredList<String> filteredRegions = new FilteredList<>(regionsInCountry);
                regionMenuButton.getEditor().textProperty().addListener(new InputFilterController(regionMenuButton, filteredRegions));
                regionMenuButton.setItems(filteredRegions);
            } else {
                regionMenuButton.setDisable(true);
            }

        });

        // populate vintages dropdown combo box, make it searchable and filtered
        ObservableList<String> vintages = FXCollections.observableArrayList(wineService.getVintageRange());
        FilteredList<String> filteredVintages = new FilteredList<>(vintages);
        vintageComboBox.getEditor().textProperty().addListener(new InputFilterController(vintageComboBox, filteredVintages));
        vintageComboBox.setItems(filteredVintages);

        // populate varieties dropdown combo box, make it searchable and filtered
        ObservableList<String> varieties = FXCollections.observableArrayList(wineService.getVarieties()); // will do variety DAO from database
        FXCollections.sort(varieties);
        FilteredList<String> filteredVarieties = new FilteredList<>(varieties);
        varietyComboBox.getEditor().textProperty().addListener(new InputFilterController(varietyComboBox, filteredVarieties));
        varietyComboBox.setItems(filteredVarieties);
    }

    /**
     * Prevents the ComboBox from auto-completing when the space key is pressed.
     * This method applies a custom skin to the ComboBox, which filters out the space key event
     * to avoid triggering auto-complete when the user presses the space key.
     * @param comboBox the ComboBox to apply the space key prevention behavior to.
     */
    private void preventSpaceAutoComplete(ComboBox<String> comboBox) {
        ComboBoxListViewSkin<String> comboBoxListViewSkin = new ComboBoxListViewSkin<>(comboBox);
        comboBoxListViewSkin.getPopupContent().addEventFilter(KeyEvent.ANY, (event) -> {
            if (event.getCode() == KeyCode.SPACE) {
                event.consume();
            }
        });
        comboBox.setSkin(comboBoxListViewSkin);
    }
    /**
     * Sets wine data for editing based on the provided wine ID.
     * @param id the ID of the wine to be edited
     */
    public void setWine(int id) {
        this.wineID = id;
        if (wineID != -1) {
            this.wine = wineService.getOne(wineID);
            populateFields();
        } else {
            this.wine = null;
        }
    }

    /**
     * Populates the input fields with the existing wine data for updating.
     */
    private void populateFields() {
        headerLabel.setText("Update Wine Entry");
        wineryTextField.setText(wine.getWinery());
        wineNameTextField.setText(wine.getName());
        countryMenuButton.setValue(wine.getCountry());
        ObservableList<String> regionsInCountry = FXCollections.observableArrayList(locationService.getRegions(((String) countryMenuButton.getValue()).strip())); // will do region DAO for regions in country from database
        FXCollections.sort(regionsInCountry);
        FilteredList<String> filteredRegions = new FilteredList<>(regionsInCountry);
        regionMenuButton.getEditor().textProperty().addListener(new InputFilterController(regionMenuButton, filteredRegions));
        regionMenuButton.setItems(filteredRegions);
        regionMenuButton.setValue(wine.getRegion());
        regionMenuButton.setDisable(false);
        vintageComboBox.setValue(Integer.toString(wine.getVintage()));
        varietyComboBox.setValue(wine.getVariety());
        double price = wine.getPrice();
        if (price > 0) {
            priceTextField.setText(String.format("%.2f", price));
        }
        if (wine.getDescription() != null) {
            descriptionTextArea.setText(wine.getDescription());
        }
        populateAccolades();
    }

    /**
     * Populates the input fields with the existing wine tasters, scores, and awards for updating.
     */
    private void populateAccolades() {
        List<String> tastersList = wine.getTasters();
        for (int i = 0; i < tastersList.size(); i++) {
            if (tastersList.get(i) != null) {
                tasters.get(i).setText(tastersList.get(i));
                if (i < 4) {
                    tasters.get(i + 1).setDisable(false);
                }
            }
        }
        List<Integer> scoresList = wine.getScores();
        for (int i = 0; i < scoresList.size(); i++) {
            if (scoresList.get(i) != null) {
                scores.get(i).setText(String.valueOf(scoresList.get(i)));
                if (i < 4) {
                    scores.get(i + 1).setDisable(false);
                }
            }
        }
        List<String> wineAwards = wine.getAwards();
        for (int i = 0; i < wineAwards.size(); i++) {
            if (wineAwards.get(i) != null) {
                awards.get(i).setText(wineAwards.get(i));
                if (i < 4) {
                    awards.get(i + 1).setDisable(false);
                }
            }
        }
    }
    /**
     * Handles the action event for clicking on the logo in the header.
     * This method resets the main page and then displays the table view.
     */
    @FXML
    private void onLogoClicked() {
        Alert backAlert = new Alert(Alert.AlertType.CONFIRMATION);
        backAlert.setContentText("Are you sure you want to go back? Your current progress will be lost.");
        Optional<ButtonType> result = backAlert.showAndWait();
        if (result.get() == ButtonType.OK) {
            mainPageController.resetMainPage();
            mainPageController.setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
        }
    }

    /**
     * Handles the action event to of clicking back to return to the last visited page using momento.
     * This method resets the main page and then displays the table view.
     */
    @FXML
    private void onBackClicked() {
        Alert backAlert = new Alert(Alert.AlertType.CONFIRMATION);
        backAlert.setContentText("Are you sure you want to go back? Your current progress will be lost.");
        Optional<ButtonType> result = backAlert.showAndWait();
        if (result.get() == ButtonType.OK) {
            mainPageController.resetMainPage();
            mainPageController.restorePage();
        }
    }

    /**
     * Validates user input for the wine entry form.
     * It also checks that scores and tasters are entered correctly and paired. If validation succeeds,
     * a new or updated wine entry is created and entered into the database, launching individual wine page.
     */
    @FXML
    private void addEntry() {
        boolean error = false;
        resetErrors();
        checkErrors();
        if (!error) {
            processWine();
            ObservableList<Wine> wines = FXCollections.observableArrayList();
            List<String> parameters = new ArrayList<>(Collections.nCopies(8, null));
            wines.setAll((wineService.getBatch(parameters)));
            mainPageController.setWines(wines);
        }
    }

    /**
     * Resets any error styles applied to the form fields and clears any error messages.
     * This is used before revalidating the form to ensure no previous errors persist.
     */
    private void resetErrors() {
        priceTextField.setStyle("");
        varietyComboBox.setStyle("");
        vintageComboBox.setStyle("");
        regionMenuButton.setStyle("");
        countryMenuButton.setStyle("");
        wineNameTextField.setStyle("");
        wineryTextField.setStyle("");
        submitResultLabel.setText("");
        for (int i = 0; i < 5; i++) {
            scores.get(i).setStyle("");
            tasters.get(i).setStyle("");
            awards.get(i).setStyle("");
        }
    }

    /**
     * Creates a new Wine object based on the user input
     * @return the newly created Wine object
     */
    private Wine createWine() {
        for (int i = 0; i < 5; i++) {
            if (!awards.get(i).getText().isEmpty()) {
                awardsList.add(awards.get(i).getText());
            } if (!tasters.get(i).getText().isEmpty()) {
                tastersList.add(tasters.get(i).getText());
            } if (!scores.get(i).getText().isEmpty()) {
                scoresList.add(Integer.parseInt(scores.get(i).getText()));
            }
        }
        int vintageInt = Integer.parseInt(vintageComboBox.getValue().toString());
        double price = 0;
        if (priceTextField.getText() != null && !priceTextField.getText().isEmpty()) {
            price = Double.parseDouble(priceTextField.getText());
        }

        int lastID = wineService.getLastID();

        return new Wine(lastID + 1, wineNameTextField.getText(),
                (String) varietyComboBox.getValue(),
                vintageInt,
                price,
                ((String) countryMenuButton.getValue()).strip(),
                (String) regionMenuButton.getValue(),
                wineryTextField.getText(),
                descriptionTextArea.getText(),
                awardsList,
                scoresList,
                tastersList,
                null,
                0,
                0);
    }
    /**
     * Creates a new Wine object based on a user updating an existing wine
     * @return the newly created Wine object
     */
    private Wine updateWine() {
        for (int i = 0; i < 5; i++) {
            if (!awards.get(i).getText().isEmpty()) {
                awardsList.add(awards.get(i).getText());
            }
            if (!tasters.get(i).getText().isEmpty()) {
                tastersList.add(tasters.get(i).getText());
            }
            if (!scores.get(i).getText().isEmpty()) {
                scoresList.add(Integer.parseInt(scores.get(i).getText()));
            }
        }
        int vintageInt = Integer.parseInt(vintageComboBox.getValue().toString());
        double price = 0;
        if (priceTextField.getText() != null && !priceTextField.getText().isEmpty()) {
            price = Double.parseDouble(priceTextField.getText());
        }
        return new Wine(this.wineID, wineNameTextField.getText(),
                (String) varietyComboBox.getValue(),
                vintageInt,
                price,
                ((String) countryMenuButton.getValue()).strip(),
                (String) regionMenuButton.getValue(),
                wineryTextField.getText(),
                descriptionTextArea.getText(),
                awardsList,
                scoresList,
                tastersList,
                wine.getNote(),
                wine.getWishlisted(),
                wine.getFavourited());
    }

    /**
     * Processes a wine entry, updating it if it exists or creating a new one if it doesn't.
     * This method validates if the wine is a duplicate before adding or updating.
     * If the wine is successfully created or updated, the main page is refreshed and
     * displays the new or updated wine details.
     */
    private void processWine() {
        if (this.wine != null) {
            Wine updatedEntry = updateWine();
            if (!wineService.isDuplicate(updatedEntry) || updatedEntry.equals(this.wine)) {
                if (wineService.update(this.wineID, updatedEntry) == 0) {
                    log.info("entry successfully updated");
                    History.getLastMemento();
                    mainPageController.setWine(updatedEntry);
                    mainPageController.resetMainPage();
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                }
            } else {
                submitResultLabel.setText("A wine entry with the same name, variety, vintage, winery and country exists. Please enter a unique wine.");
            }
        } else {
            Wine newEntry = createWine();
            if (!wineService.isDuplicate(newEntry)) {
                if (wineService.add(newEntry)) {
                    log.info("entry successfully created");
                    History.getLastMemento();
                    mainPageController.setWine(newEntry);
                    mainPageController.resetMainPage();
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                }
            } else {
                submitResultLabel.setText("A wine entry with the same name, variety, vintage, winery and country exists. Please enter a unique wine.");
            }
        }
    }

    /**
     * Validates the user inputs and checks for any errors in the form fields before submission.
     * Highlights erroneous fields in red and displays appropriate error messages.
     * @return true if any errors are found, false otherwise.
     */
    private boolean checkErrors() {
        boolean error = false;
        for (int i = 0; i < 5; i++) {
            TextField score = scores.get(i);
            TextField taster = tasters.get(i);
            score.setStyle("");
            taster.setStyle("");
            if (score.isDisabled()) {
                break;
            }
            if ((score.getText().isEmpty() != taster.getText().isEmpty()) || AddEntryService.scoreError(score.getText())) {
                score.setStyle("-fx-border-color: #EE4B2B;");
                taster.setStyle("-fx-border-color: #EE4B2B;"); // Error in taster and score pair
                submitResultLabel.setText("Every score must be between 0-100 and have a corresponding taster.");
                error = true;
            }
        }
        if (AddEntryService.priceError(priceTextField.getText())) {
            submitResultLabel.setText("Please enter a valid Wine Price."); // No wine price
            priceTextField.setStyle("-fx-border-color: #EE4B2B;"); // Set text field to red error colour
            error = true;
        }
        if (varietyComboBox.getValue() == null) {
            submitResultLabel.setText("Please select a Wine Variety."); // No wine variety
            varietyComboBox.setStyle("-fx-border-color: #EE4B2B;"); // Set text field to red error colour
            error = true;
        }
        if (vintageComboBox.getValue() == null) {
            submitResultLabel.setText("Please select a Wine Vintage."); // No wine vintage
            vintageComboBox.setStyle("-fx-border-color: #EE4B2B;"); // Set text field to red error colour
            error = true;
        }
        if (regionMenuButton.isDisabled() || regionMenuButton.getValue() == null || regionMenuButton.getValue().equals("")) {
            submitResultLabel.setText("Please enter a Region."); // No wine region
            regionMenuButton.setStyle("-fx-border-color: #EE4B2B;"); // Set text field to red error colour
            error = true;
        }
        if (countryMenuButton.getValue() == null) {
            submitResultLabel.setText("Please select a Country from the dropdown."); // No wine country
            countryMenuButton.setStyle("-fx-border-color: #EE4B2B;"); // Set text field to red error colour
            error = true;
        }
        if (wineNameTextField.getText().isBlank() || wineNameTextField.getText().length() < 1 || wineNameTextField.getText().length() > 150) {
            // Error in Wine name
            submitResultLabel.setText("Wine name must be between 3 and 150 characters. Special characters are not allowed.");
            wineNameTextField.setStyle("-fx-border-color: #EE4B2B;"); // Set text field to red error colour
            error = true;
        }
        if (wineryTextField.getText().isBlank() || wineryTextField.getText().length() < 1 || wineryTextField.getText().length() > 150) {
            // Error in Winery name
            submitResultLabel.setText("Winery name must be between 3 and 150 characters. Special characters are not allowed.");
            wineryTextField.setStyle("-fx-border-color: #EE4B2B;"); // Set text field to red error colour
            error = true;
        }
        return error;
    }

    // Reset text fields to empty strings.
    @FXML
    private void wineryClicked() {
        wineryTextField.setStyle("");
    }
    @FXML
    private void wineNameClicked() {
        wineNameTextField.setStyle("");
    }
    @FXML
    private void vintageClicked() {
        vintageComboBox.setStyle("");
    }
    @FXML
    private void varietyClicked() {
        varietyComboBox.setStyle("");
    }
    @FXML
    private void priceClicked() {
        priceTextField.setStyle("");
    }
    @FXML
    private void descriptionClicked() {
        descriptionTextArea.setStyle("");
    }
    @FXML
    private void scoreClicked1() {
        scoreTextField1.setStyle("");
    }
    @FXML
    private void countryClicked() {
        countryMenuButton.setStyle("");
    }
    @FXML
    private void regionClicked() {
        regionMenuButton.setStyle("");
    }

}