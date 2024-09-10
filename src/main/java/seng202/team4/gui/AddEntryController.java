package seng202.team4.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.w3c.dom.Text;
import seng202.team4.models.Wine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;



public class AddEntryController {
    @FXML
    private TextField wineryTextField;
    @FXML
    private TextField wineNameTextField;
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
    public List<String> awardsList;
    public List<String> tastersList;
    public List<Integer> scoresList;
    private MainPageController mainPageController;

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
    }
    /**
     * Initializes setup screen
     */
    public void initialize() {
        regionMenuButton.setDisable(true);
        submitResultLabel.setText("");
        countryMenuButton.setOnAction(event -> {
            submitResultLabel.setText("");
            regionMenuButton.setDisable(false);
        });
        scores = List.of(scoreTextField1, scoreTextField2, scoreTextField3, scoreTextField4, scoreTextField5);
        tasters = List.of(taster1TextField, taster2TextField, taster3TextField, taster4TextField, taster5TextField);
        awards = List.of(award1TextField, award2TextField, award3TextField, award4TextField, award5TextField);
        for (int j = 0; j < 4; j++) {
            int finalJ = j;
            awards.get(finalJ).setOnKeyPressed(event -> {
                awards.get(finalJ +1).setDisable(false);
            });
        }
        for (int j = 0; j < 4; j++) {
            int finalJ = j;
            scores.get(finalJ).setOnKeyPressed(event -> {
                if (!scores.get(finalJ).getText().equals("") && !tasters.get(finalJ).getText().equals("")) {
                    scores.get(finalJ + 1).setDisable(false);
                    tasters.get(finalJ + 1).setDisable(false);
                }
            });
            tasters.get(finalJ).setOnKeyPressed(event -> {
                if (!scores.get(finalJ).getText().equals("") && !tasters.get(finalJ).getText().equals("")) {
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
        mainPageController.resetMainPage();
        mainPageController.setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
    }
    @FXML
    private void addEntry(ActionEvent actionEvent) {
        boolean error = false;
        resetErrors();
        for (int i = 0; i < 5; i++) {
            TextField score = scores.get(i);
            TextField taster = tasters.get(i);
            if (score.getText().equals("") != taster.getText().equals("")) {
                score.setStyle("-fx-border-color: #EE4B2B;");
                taster.setStyle("-fx-border-color: #EE4B2B;");
                submitResultLabel.setText("Every score must have a corresponding taster."); // error in taster and score pair
                error = true;
            }
        }
        if (scoreError(scoreTextField1)) {
            submitResultLabel.setText("Please enter a Wine Score between 0 and 100."); // error in score value
            scoreTextField1.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (priceError(priceTextField)) {
            submitResultLabel.setText("Please enter a valid Wine Price."); // no wine price
            priceTextField.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (varietyComboBox.getItems().isEmpty()) {
            submitResultLabel.setText("Please select a Wine Variety."); // no wine variety
            varietyComboBox.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (vintageComboBox.getItems().isEmpty()) {
            submitResultLabel.setText("Please select a Wine Vintage."); // no wine vintage
            vintageComboBox.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (regionMenuButton.isDisabled()) {
            if (regionMenuButton.getValue() == null) {
                submitResultLabel.setText("Please enter a Region."); // no wine region
                regionMenuButton.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
                error = true;
            }
        }
        if (countryMenuButton.getValue() == null) {
            submitResultLabel.setText("Please select a Country."); // no wine country
            countryMenuButton.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (nameError(wineNameTextField)) {
            submitResultLabel.setText("Wine name must be between 3 and 15 letters. Special characters are not allowed."); // error in Wine name
            wineNameTextField.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }
        if (nameError(wineryTextField)) {
            submitResultLabel.setText("Winery name must be between 3 and 15 letters. Special characters are not allowed."); // error in Winery name
            wineryTextField.setStyle("-fx-border-color: #EE4B2B;"); // set text field to red error colour
            error = true;
        }

        if (error == false) {
            for (int i = 0; i < 5; i++) {
                if (!awards.get(i).getText().equals("")) {
                    awardsList.add(awards.get(i).getText());
                } if (!tasters.get(i).getText().equals("")) {
                    tastersList.add(tasters.get(i).getText());
                } if (!scores.get(i).getText().equals("")) {
                    scoresList.add(Integer.parseInt(scores.get(i).getText()));
                }
            }
            Wine newEntry = new Wine(1, wineNameTextField.getText(), // Need to fix id
                    (String) varietyComboBox.getValue(),
                    (Integer) vintageComboBox.getValue(),
                    Double.parseDouble(priceTextField.getText()),
                    (String) countryMenuButton.getValue(),
                    (String) regionMenuButton.getValue(),
                    wineryTextField.getText(),
                    descriptionTextArea.getText(),
                    awardsList,
                    scoresList,
                    tastersList,
                    "",
                    1,
                    1);
            //manager.closeAddEntryScreen();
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
    public static boolean nameError(TextField field) {
        if (field.getText().equals("")) {
            return true;
        } else {
            // Compile a regex pattern that matches any non-letter character
            Pattern p = Pattern.compile("[A-Za-z0-9 ]");
            // Create a matcher from the pattern and the text from the text field
            Matcher m = p.matcher(field.getText());
            // Return true if any non-letter, non-number, or non-space characters are found
            return !m.find() || field.getText().length() < 3 || field.getText().length() > 15;
        }
    }

    public static boolean priceError(TextField field) {
        Pattern p = Pattern.compile("[0-9]*\\.?[0-9]*"); // only decimals or whole numbers, non-negative
        // Create a matcher from the pattern and the text from the text field
        Matcher m = p.matcher(field.getText());
        // Return true if it matches the pattern, so false if there is an error
        return !m.matches();
    }

    public static boolean scoreError(TextField field) {
        if (field.getText().equals("")) {
            return false;
        } else {
            Pattern p = Pattern.compile("[0-9]"); // matches numbers only
            // Create a matcher from the pattern and the text from the stext field
            Matcher m = p.matcher(field.getText());
            boolean error = false;
            if (!m.find() || (Integer.parseInt(field.getText()) > 100) || (Integer.parseInt(field.getText()) < 0)) { // true if any non-letter characters are found
                error = true; // return true if format error or out of bounds (0-100)
            }
            return error;
        }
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
