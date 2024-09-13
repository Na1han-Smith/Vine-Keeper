package seng202.team4.gui;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.w3c.dom.Text;
import seng202.team4.models.Wine;
import seng202.team4.services.AddEntryService;
import seng202.team4.services.InputFilterService;
import seng202.team4.services.LocationService;
import seng202.team4.services.WineService;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;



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
    private Button submitEntryButton;
    @FXML
    private Button exitEntryButton;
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


    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        locationService = new LocationService();
        wineService = new WineService();
    }

    /**
     * Initializes setup screen
     */
    public void initialize() {
        scores = List.of(scoreTextField1, scoreTextField2, scoreTextField3, scoreTextField4, scoreTextField5);
        tasters = List.of(taster1TextField, taster2TextField, taster3TextField, taster4TextField, taster5TextField);
        awards = List.of(award1TextField, award2TextField, award3TextField, award4TextField, award5TextField);
//        if (mainPageController.getWine() != null) {
//            Wine wine = mainPageController.getWine();
//            setupEditableWineScreen(wine);
//        }
        regionMenuButton.setDisable(true);
        submitResultLabel.setText("");

        // populate countries dropdown combo box, make it searchable and filtered
        ObservableList<String> countries = FXCollections.observableArrayList("Afghanistan", "Albania", "Algeria", "Andorra", "Angola", "Antigua and Barbuda", "Argentina", "Armenia", "Australia", "Austria", "Azerbaijan", "Bahamas", "Bahrain", "Bangladesh", "Barbados", "Belarus", "Belgium", "Belize", "Benin", "Bhutan", "Bolivia", "Bosnia and Herzegovina", "Botswana", "Brazil", "Brunei", "Bulgaria", "Burkina Faso", "Burundi", "Cabo Verde", "Cambodia", "Cameroon", "Canada", "Central African Republic", "Chad", "Chile", "China", "Colombia", "Comoros", "Congo (Congo-Brazzaville)", "Costa Rica", "Croatia", "Cuba", "Cyprus", "Czechia (Czech Republic)", "Denmark", "Djibouti", "Dominica", "Dominican Republic", "Ecuador", "Egypt", "El Salvador", "Equatorial Guinea", "Eritrea", "Estonia", "Eswatini", "Ethiopia", "Fiji", "Finland", "France", "Gabon", "Gambia", "Georgia", "Germany", "Ghana", "Greece", "Grenada", "Guatemala", "Guinea", "Guinea-Bissau", "Guyana", "Haiti", "Honduras", "Hungary", "Iceland", "India", "Indonesia", "Iran", "Iraq", "Ireland", "Israel", "Italy", "Jamaica", "Japan", "Jordan", "Kazakhstan", "Kenya", "Kiribati", "Kuwait", "Kyrgyzstan", "Laos", "Latvia", "Lebanon", "Lesotho", "Liberia", "Libya", "Liechtenstein", "Lithuania", "Luxembourg", "Madagascar", "Malawi", "Malaysia", "Maldives", "Mali", "Malta", "Marshall Islands", "Mauritania", "Mauritius", "Mexico", "Micronesia", "Moldova", "Monaco", "Mongolia", "Montenegro", "Morocco", "Mozambique", "Myanmar (Burma)", "Namibia", "Nauru", "Nepal", "Netherlands", "New Zealand", "Nicaragua", "Niger", "Nigeria", "North Korea", "North Macedonia", "Norway", "Oman", "Pakistan", "Palau", "Palestine State", "Panama", "Papua New Guinea", "Paraguay", "Peru", "Philippines", "Poland", "Portugal", "Qatar", "Romania", "Russia", "Rwanda", "Saint Kitts and Nevis", "Saint Lucia", "Saint Vincent and the Grenadines", "Samoa", "San Marino", "Sao Tome and Principe", "Saudi Arabia", "Senegal", "Serbia", "Seychelles", "Sierra Leone", "Singapore", "Slovakia", "Slovenia", "Solomon Islands", "Somalia", "South Africa", "South Sudan", "Spain", "Sri Lanka", "Sudan", "Suriname", "Sweden", "Switzerland", "Syria", "Taiwan", "Tajikistan", "Tanzania", "Thailand", "Timor-Leste", "Turkey", "Turkmenistan", "Tuvalu", "Uganda", "Ukraine", "United Arab Emirates", "United Kingdom", "United States", "Uruguay", "Uzbekistan", "Vanuatu", "Vatican City", "Venezuela", "Vietnam", "Yemen", "Zambia", "Zimbabwe");
        FilteredList<String> filteredCountries = new FilteredList<String>(countries);
        countryMenuButton.getEditor().textProperty().addListener(new InputFilterService(countryMenuButton, filteredCountries));
        countryMenuButton.setItems(filteredCountries);

        // set on action for country dropdown so it populates region dropdown with relevant entries from database
        countryMenuButton.setOnAction(event -> {
            submitResultLabel.setText("");
            regionMenuButton.setDisable(false);
            ObservableList<String> regionsInCountry = FXCollections.observableArrayList(locationService.getRegions((String) countryMenuButton.getValue())); // will do region DAO for regions in country from database
            FilteredList<String> filteredRegions = new FilteredList<String>(regionsInCountry);
            regionMenuButton.getEditor().textProperty().addListener(new InputFilterService(regionMenuButton, filteredRegions));
            regionMenuButton.setItems(filteredRegions);
        });

        // populate vintages dropdown combo box, make it searchable and filtered
        ObservableList<String> vintages = FXCollections.observableArrayList("1990", "2000"); // will do year DAO for years database
        FilteredList<String> filteredVintages = new FilteredList<String>(vintages);
        vintageComboBox.getEditor().textProperty().addListener(new InputFilterService(vintageComboBox, filteredVintages));
        vintageComboBox.setItems(filteredVintages);

        // populate varieties dropdown combo box, make it searchable and filtered
        ObservableList<String> varieties = FXCollections.observableArrayList("Rosé", "Pinot Gris"); // will do variety DAO from database
        FilteredList<String> filteredVarieties = new FilteredList<String>(varieties);
        varietyComboBox.getEditor().textProperty().addListener(new InputFilterService(varietyComboBox, filteredVarieties));
        varietyComboBox.setItems(filteredVarieties);

        // set on actions for awards and score-tasters so they can only be edited once the above row is not empty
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
     * <p>
     * This method resets the main page and then displays the table view.
     * </p>
     *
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
    @FXML
    private void addEntry(ActionEvent actionEvent) {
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
            if ((score.getText().equals("") != taster.getText().equals("")) || AddEntryService.scoreError(score)) {
                score.setStyle("-fx-border-color: #EE4B2B;");
                taster.setStyle("-fx-border-color: #EE4B2B;");
                submitResultLabel.setText("Every score must be between 0-100 and have a corresponding taster."); // error in taster and score pair
                error = true;
            }
        }
        if (AddEntryService.priceError(priceTextField.getText())) {
            submitResultLabel.setText("Please enter a valid Wine Price."); // no wine price
            priceTextField.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (varietyComboBox.getValue() == null) {
            submitResultLabel.setText("Please select a Wine Variety."); // no wine variety
            varietyComboBox.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (vintageComboBox.getValue() == null) {
            submitResultLabel.setText("Please select a Wine Vintage."); // no wine vintage
            vintageComboBox.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (regionMenuButton.isDisabled() || regionMenuButton.getValue() == null || regionMenuButton.getValue().equals("")) {
            submitResultLabel.setText("Please enter a Region."); // no wine region
            regionMenuButton.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (countryMenuButton.getValue() == null) {
            submitResultLabel.setText("Please select a Country from the dropdown."); // no wine country
            countryMenuButton.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (AddEntryService.nameError(wineNameTextField.getText())) {
            submitResultLabel.setText("Wine name must be between 3 and 15 letters. Special characters are not allowed."); // error in Wine name
            wineNameTextField.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (AddEntryService.nameError(wineryTextField.getText())) {
            submitResultLabel.setText("Winery name must be between 3 and 15 letters. Special characters are not allowed."); // error in Winery name
            wineryTextField.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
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

    public void resetErrors() {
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

    public void setupEditableWineScreen(Wine wine) {
        headerLabel.setText("Edit Wine entry: " + wine.getName());
        wineryTextField.setText(wine.getName());
        wineNameTextField.setText(wine.getName());
        countryMenuButton.setValue(wine.getCountry());
        regionMenuButton.setValue(wine.getRegion());
        vintageComboBox.setValue(wine.getVintage());
        varietyComboBox.setValue(wine.getVariety());
        if (wine.getPrice() != 0) {
            priceTextField.setText(String.valueOf(wine.getPrice()));
        }
        if (wine.getDescription() != null || !wine.getDescription().equals("")) {
            descriptionTextArea.setText(wine.getDescription());
        }
        if (wine.getScores().size() != 0) {
            for (int i = 0; i < wine.getScores().size(); i++) {
                scores.get(i).setText(String.valueOf(wine.getScores().get(i)));
                tasters.get(i).setText(String.valueOf(wine.getTasters().get(i)));
            }
        }
        if (wine.getAwards().size() != 0) {
            for (int i = 0; i < wine.getAwards().size(); i++) {
                awards.get(i).setText(String.valueOf(wine.getAwards().get(i)));
            }
        }
    }

    public Wine createWine() {
        for (int i = 0; i < 5; i++) {
            if (!awards.get(i).getText().equals("")) {
                awardsList.add(awards.get(i).getText());
            } if (!tasters.get(i).getText().equals("")) {
                tastersList.add(tasters.get(i).getText());
            } if (!scores.get(i).getText().equals("")) {
                scoresList.add(Integer.parseInt(scores.get(i).getText()));
            }
        }
        int vintageInt = Integer.parseInt(vintageComboBox.getValue().toString());
        double price = 0;
        if (priceTextField.getText() != null && !priceTextField.getText().equals("")) {
            price = Double.parseDouble(priceTextField.getText());
        }
        Wine newEntry = new Wine(0, wineNameTextField.getText(),
                (String) varietyComboBox.getValue(),
                vintageInt,
                price,
                (String) countryMenuButton.getValue(),
                (String) regionMenuButton.getValue(),
                wineryTextField.getText(),
                descriptionTextArea.getText(),
                awardsList,
                scoresList,
                tastersList,
                "",
                0,
                0);
        return newEntry;
    }

    @FXML
    private void wineryClicked() {
        wineryTextField.setStyle("");
    }
    @FXML
    private void wineNameClicked() {
        wineNameTextField.setStyle("");
    }
    @FXML
    private void countryClicked() {
        countryMenuButton.setStyle("");
    }
    @FXML
    private void regionClicked() {
        regionMenuButton.setStyle("");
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





















}
