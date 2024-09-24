package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.apache.logging.log4j.message.ParameterizedMessage;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.WineService;
import seng202.team4.services.AddEntryService;
import seng202.team4.services.LocationService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.ParameterizedMessage;

import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class AddEntryController {
    @FXML
    private TextField wineryTextField;
    @FXML
    private TextField wineNameTextField;
    @FXML
    private Label headerLabel;
    @FXML
    private ComboBox countryMenuButton;
    @FXML
    private ComboBox regionMenuButton;
    @FXML
    private ComboBox vintageComboBox;
    @FXML
    private ComboBox varietyComboBox;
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
    private List<TextField> scores;
    private List<TextField> tasters;
    private List<TextField> awards;
    public List<String> awardsList = new ArrayList<>();
    public List<String> tastersList = new ArrayList<>();
    public List<Integer> scoresList = new ArrayList<>();
    private MainPageController mainPageController;
    private LocationService locationService;
    private WineService wineService;
    private static final Logger log = LogManager.getLogger(WineDAO.class);
    /**
     * Sets up the mainPageController instance.
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
    }

    /**
     * Initializes the setup screen by setting text fields and populating thr table view.
     */
    public void initialize() {
        locationService = new LocationService();
        wineService = new WineService();
        scores = List.of(scoreTextField1, scoreTextField2, scoreTextField3, scoreTextField4, scoreTextField5);
        tasters = List.of(taster1TextField, taster2TextField, taster3TextField, taster4TextField, taster5TextField);
        awards = List.of(award1TextField, award2TextField, award3TextField, award4TextField, award5TextField);
        regionMenuButton.setDisable(true);
        submitResultLabel.setText("");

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
        FilteredList<String> filteredVarieties = new FilteredList<>(varieties);
        varietyComboBox.getEditor().textProperty().addListener(new InputFilterController(varietyComboBox, filteredVarieties));
        varietyComboBox.setItems(filteredVarieties);

        // set on actions for awards and score-tasters, so they can only be edited once the above row is not empty
        for (int j = 0; j < 4; j++) {
            int finalJ = j;
            awards.get(finalJ).setOnKeyPressed(event -> {
                awards.get(finalJ +1).setDisable(false);
            });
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
     * Handles the action event to stop the Add Entry process and return to the main table view.
     * This method resets the main page and then displays the table view.*
     * @param actionEvent The action event that triggered this method.
     */
    @FXML
    private void stopAddEntry(ActionEvent actionEvent) {
        Alert backAlert = new Alert(Alert.AlertType.CONFIRMATION);
        backAlert.setContentText("Are you sure you want to go back? Your current progress will be lost.");
        Optional<ButtonType> result = backAlert.showAndWait();
        if (result.get() == ButtonType.OK) {
            mainPageController.resetMainPage();
            mainPageController.setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
        }

    }

    /**
     * This method validates user input for the wine entry form, checking for errors in fields
     * such as wine name, winery name, price, variety, vintage, region, country, and scores.
     * It applies visual error indicators (red borders) to fields with invalid data and displays
     * corresponding error messages. If no errors are found, the method creates a new
     * Wine object and attempts to add it to the wine service.
     */
    @FXML
    private void addEntry() {
        boolean error = false;
        resetErrors();
        for (int i = 0; i < 5; i++) {
            TextField score = scores.get(i);
            TextField taster = tasters.get(i);
            score.setStyle("");
            taster.setStyle("");
            if (score.isDisabled()) {
                break;
            }
            if ((score.getText().equals("") != taster.getText().equals("")) || AddEntryService.scoreError(score.getText())) {
                score.setStyle("-fx-border-color: #EE4B2B;");
                taster.setStyle("-fx-border-color: #EE4B2B;");
                // Error in taster and score pair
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
        if (AddEntryService.nameError(wineNameTextField.getText())) {
            // Error in Wine name
            submitResultLabel.setText("Wine name must be between 3 and 70 characters. Special characters are not allowed.");
            wineNameTextField.setStyle("-fx-border-color: #EE4B2B;"); // Set text field to red error colour
            error = true;
        }
        if (AddEntryService.nameError(wineryTextField.getText())) {
            // Error in Winery name
            submitResultLabel.setText("Winery name must be between 3 and 70 characters. Special characters are not allowed.");
            wineryTextField.setStyle("-fx-border-color: #EE4B2B;"); // Set text field to red error colour
            error = true;
        }
        if (!error) {
            Wine newEntry = createWine();
            if (wineService.add(newEntry)) {
                mainPageController.setWine(newEntry);
                mainPageController.resetMainPage();
                mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
            }
        }
    }

    /**
     * This method removes any inline styles that may have been applied to the input fields
     * (e.g., text fields, combo boxes, buttons) to indicate validation errors. It also clears
     * the result label's text and iterates over the first five entries in the awards, tasters,
     * and scores lists to reset their styles.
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
     * Creates a new Wine object by collecting and parsing user input from various fields and lists.
     * This method iterates through award, taster, and score inputs, adds valid entries to their
     * respective lists, and then constructs a Wine object using the collected data.
     * @return the created wine object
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

        DatabaseManager manager = DatabaseManager.getInstance(false);
        String getLastID = "SELECT MAX(ID) AS last_id FROM WineTable";
        int lastID = -1;
        try (Connection conn = manager.connect()) {
            try (PreparedStatement storePstmt = conn.prepareStatement(getLastID)) {
                try (ResultSet rs = storePstmt.executeQuery()) {
                    if (rs.next()) {
                        lastID = rs.getInt("last_id");
                    }
                }
            }
        } catch (SQLException e) {
                log.error(new ParameterizedMessage("Error creating wine {} ", wineNameTextField.getText(), e));
        }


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