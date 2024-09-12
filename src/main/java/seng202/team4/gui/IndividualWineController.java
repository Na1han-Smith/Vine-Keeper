package seng202.team4.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.WineService;

import java.util.List;
import java.util.StringJoiner;

import static java.lang.reflect.Array.get;
import static javafx.geometry.VPos.CENTER;

public class IndividualWineController {
    public ImageView starImage;
    public ImageView heartImage;
    public Button editNotesButton;
    public GridPane scoreTasterGrid;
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
    private Label awardsLabel;
    @FXML
    private Label tastingNotesLabel;
    @FXML
    private Button tastingNotesButton;
    @FXML
    private Label wineName;
    private MainPageController mainPageController;
    private Wine wine;
    private WineService wineService;

    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        wine = mainPageController.getWine();
        setLabels();
        this.wineService = new WineService();
    }

    private void createScoreTasterLabels(String score, String taster, int i) {
        Label scoreLabel = new Label(score);
        Label tasterLabel = new Label(taster);

        scoreLabel.setAlignment(Pos.CENTER_LEFT);
        GridPane.setMargin(scoreLabel, new Insets(0, 0, 0, 35));
        tasterLabel.setAlignment(Pos.CENTER_LEFT);
        GridPane.setMargin(tasterLabel, new Insets(0, 0, 0, 35));

        scoreTasterGrid.add(scoreLabel, 1,i + 2);
        scoreTasterGrid.add(tasterLabel, 0,i + 2);
    }
    /**
     * Sets labels with the details from the selected win
     */
    public void setLabels() {
        wineName.setText(wine.getName());
        int vintage = wine.getVintage();
        String vintageString = String.valueOf(vintage);
        vintageLabel.setText(vintageString);
        locationLabel.setText(wine.getWinery() + " - " + wine.getRegion() + " " + wine.getCountry());
        descriptionText.setText(wine.getDescription());

        double price = wine.getPrice();
        String priceString = String.valueOf(price);
        priceLabel.setText("$" + priceString);

        List<String> awards = wine.getAwards();
        StringJoiner awardsText = new StringJoiner(", ");
        for (String award : awards) {
            awardsText.add(award);
        }
        awardsLabel.setText(awardsText.toString());

        List <Integer> scores =  wine.getScores();
        List<String> tasters = wine.getTasters();
        for (int i = 0; i < scores.size(); i++) {
            createScoreTasterLabels(String.valueOf(scores.get(i)), tasters.get(i), i);
        }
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
    public void onDeletePressed(ActionEvent actionEvent) {
        wineService.delete(wine.getId());
    }

    public void onEditPressed(ActionEvent actionEvent) {
    }
}
