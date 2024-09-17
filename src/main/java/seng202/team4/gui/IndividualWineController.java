package seng202.team4.gui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import seng202.team4.models.Wine;
import seng202.team4.services.WineService;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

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
        if (wine.getDescription() != null && !wine.getDescription().isBlank()) {
            descriptionText.setText(wine.getDescription());
        } else {
            descriptionText.setText("No description");
            descriptionText.setAlignment(Pos.TOP_LEFT);
        }
        priceLabel.setText("$" + String.format("%.2f", wine.getPrice()));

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

        tastingNotesLabel.setText(wine.getNote());

        if (tastingNotesLabel.getText().isEmpty()) {
            editNotesButton.setText("Add Notes");
        } else {
            editNotesButton.setText("Edit Notes");
        }

        if (wine.getWishlisted() == 1) {
            starImage.setImage(new Image("/images/star-filled.png"));
            wishlistButton.setSelected(true);
        }

        if (wine.getFavourited() == 1) {
            heartImage.setImage(new Image("/images/heart-filled.png"));
            favouritesButton.setSelected(true);
        }
    }
    @FXML
    private void onTastingNotesPressed(ActionEvent actionEvent){
        mainPageController.optionsBar.setVisible(false);
        mainPageController.setFromIndividual(true);
        mainPageController.setMainDisplay("/fxml/tasting_notes.fxml", TastingNotesController.class);
    }
    @FXML
    private void onWishlistPressed(ActionEvent actionEvent) {

        if (wishlistButton.isSelected()) {
            wine.setWishlisted(1);
            starImage.setImage(new Image("/images/star-filled.png"));
        } else {
            wine.setWishlisted(0);
            starImage.setImage(new Image("/images/star.png"));
        }
        wineService.update(wine.getId(), wine);

    }
    @FXML
    private void onFavouritesPressed(ActionEvent actionEvent) {
        if (favouritesButton.isSelected()) {
            wine.setFavourited(1);
            heartImage.setImage(new Image("/images/heart-filled.png"));
        } else {
            wine.setFavourited(0);
            heartImage.setImage(new Image("/images/heart.png"));
        }
        wineService.update(wine.getId(), wine);
    }
    public void onDeletePressed(ActionEvent actionEvent) {
        Alert deleteAlert = new Alert(Alert.AlertType.CONFIRMATION);
        deleteAlert.setContentText("Are you sure you would like to delete this wine? This operation is permanent and cannot be undone.");
        Optional<ButtonType> result = deleteAlert.showAndWait();
        if (result.get() == ButtonType.OK) {
            if (!wineService.delete(wine.getId())) {
                deleteAlert.setAlertType(Alert.AlertType.ERROR);
                deleteAlert.setContentText("An error occurred trying to delete this item.");
                deleteAlert.show();
            } else {
                mainPageController.setMainDisplay("/fxml/table_view.fxml", TableViewController.class);
            }
        }
    }

    public void onEditPressed(ActionEvent actionEvent) {
    }
}
