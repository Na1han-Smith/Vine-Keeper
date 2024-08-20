package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import seng202.team4.models.Wine;

import java.util.List;

public class IndividualWineController {
    @FXML
    private Label vintageLabel;
    @FXML
    private Label locationLabel;
    @FXML
    private Label descriptionText;
    @FXML
    private Label priceLabel;
    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Label scoreLabel;
    @FXML
    private Label tastersLabel;
    @FXML
    private Label awardsLabel;
    @FXML
    private Label tastingNotesLabel;
    @FXML
    private Button editNotesButton;
    @FXML
    private Label wineName;
    private MainPageController mainPageController;

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
    }

    /**
     * Sets labels with the details from the selected win
     * @param wine wine object which was double-clicked on in a table
     */
    public void setLabels(Wine wine) {
        wineName.setText(wine.getName());
        int vintage = wine.getVintage();
        String vintageString = String.valueOf(vintage);
        vintageLabel.setText(vintageString);
        locationLabel.setText(wine.getWinery() + " - " + wine.getRegion() + " " + wine.getCountry());
        descriptionText.setText(wine.getDescription());
        double price = wine.getPrice();
        String priceString = String.valueOf(price);
        priceLabel.setText("$" + priceString);
        int score = wine.getScore();
        String scoreString = String.valueOf(score);
        scoreLabel.setText(scoreString);
        List<String> awards = wine.getAwards();
        String awardsText = "";
        for (String award:awards) {
            awardsText += award + "\n";
        }
        awardsLabel.setText(awardsText);
        List<String> tasters = wine.getTaster();
        String tastersText = "";
        for (String taster:tasters) {
            tastersText += taster + "\n";
        }
        tastersLabel.setText(tastersText);
    }
}
