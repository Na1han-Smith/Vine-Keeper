package seng202.team4.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;

import java.util.List;

public class IndividualWineController {
    public ImageView starImage;
    public ImageView heartImage;
    public Button editNotesButton;
    @FXML
    private ToggleButton wishlistButton;
    @FXML
    private ToggleButton favouritesButton;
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
    private Button tastingNotesButton;
    @FXML
    private Label wineName;
    private MainPageController mainPageController;

    /**
     * Sets up the mainPageController instance
     * @param mainPageController instance of mainPageController required to inject addEntry and upload into the scene
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        DatabaseManager databaseManager = DatabaseManager.getInstance(false);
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

        List<Integer> score = wine.getScores(); // fix this now that
        String scoreString = String.valueOf(score);
        scoreLabel.setText("Score: "+ scoreString);

        List<String> awards = wine.getAwards();
        StringBuilder awardsText = new StringBuilder();
        for (String award:awards) {
            awardsText.append(award).append("\n");
        }
        awardsLabel.setText(awardsText.toString());

        List<String> tasters = wine.getTasters();
        StringBuilder tastersText = new StringBuilder();
        for (String taster:tasters) {
            tastersText.append(taster).append("\n");
        }
        tastersLabel.setText(tastersText.toString());
    }
    @FXML
    private void onTastingNotesPressed(ActionEvent actionEvent){
        mainPageController.optionsBar.setVisible(false);
        mainPageController.setMainDisplay("/fxml/tasting_notes.fxml", TastingNotesController.class);
    }
    @FXML
    private void onWishlistPressed(ActionEvent actionEvent) {

        if (wishlistButton.isSelected()) {
            starImage.setImage(new Image("/images/star-filled.png"));
        } else {
            starImage.setImage(new Image("/images/star.png"));
        }

    }
    @FXML
    private void onFavouritesPressed(ActionEvent actionEvent) {
        if (favouritesButton.isSelected()) {
            heartImage.setImage(new Image("/images/heart-filled.png"));
        } else {
            heartImage.setImage(new Image("/images/heart.png"));
        }
    }
}
