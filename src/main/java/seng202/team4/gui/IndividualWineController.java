package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import seng202.team4.models.Wine;
import seng202.team4.services.WineService;
import seng202.team4.utils.*;

import java.util.*;

/**
 * The IndividualWineController class manages the UI interactions for viewing detailed information
 * about a specific Wine, providing controls for adding or removing the wine from the user's wishlist
 * and favourites, editing tasting notes, and displaying attributes like scores, tasters, and awards.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class IndividualWineController implements Originator {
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
    private Label varietyLabel;
    @FXML
    private Button tastingNotesButton;
    @FXML
    private Label wineName;
    @FXML
    private MainPageController mainPageController;
    @FXML
    private Arc scorePie1;
    @FXML
    private Arc scorePie2;
    @FXML
    private Arc scorePie3;
    @FXML
    private Arc scorePie4;
    @FXML
    private Arc scorePie5;
    @FXML
    private Arc pieBack1;
    @FXML
    private Arc pieBack2;
    @FXML
    private Arc pieBack3;
    @FXML
    private Arc pieBack4;
    @FXML
    private Arc pieBack5;
    private Wine wine;
    private WineService wineService;

    /**
     * Sets the main page controller and initializes related components. Assigns the
     * provided MainPageController to the current instance, retrieves the current Wine
     * object from the main page controller, and initializes labels and the WineService.
     * @param mainPageController The MainPageController instance to be used for managing the main page's state and data.
     */
    public void setMainPageController(MainPageController mainPageController) {
        this.mainPageController = mainPageController;
        wine = mainPageController.getWine();
        setLabels();
        this.wineService = new WineService();
    }

    /**
     * Creates and adds labels for score and taster to the grid pane at a specified row.
     * @param score The text to be displayed in the score label.
     * @param taster The text to be displayed in the taster label.
     * @param i The row index in the GridPane where the labels should be added, starting from 0.
     */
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
     * Updates the UI components with the details of the currently selected Wine.
     * It updates labels for the wine's name, vintage, location, description, price, awards, scores, and tasting notes.
     */
    private void setLabels() {
        wineName.setText(wine.getName());
        int vintage = wine.getVintage();
        String vintageString = String.valueOf(vintage);
        vintageLabel.setText(vintageString);
        varietyLabel.setText(wine.getVariety());
        locationLabel.setText(wine.getWinery() + " - " + wine.getRegion() + " (" + wine.getCountry() + ")");
        if (wine.getDescription() != null && !wine.getDescription().isBlank()) {
            descriptionText.setText(wine.getDescription());
        } else {
            descriptionText.setText("No description");
            descriptionText.setAlignment(Pos.TOP_LEFT);
        }
        if (wine.getPrice() == 0) {
            priceLabel.setText("N/A");
        } else {
            priceLabel.setText("$" + String.format("%.2f", wine.getPrice()));
        }

        List<String> awards = wine.getAwards();
        StringJoiner awardsText = new StringJoiner(", ");
        for (String award : awards) {
            awardsText.add(award);
        }
        awardsLabel.setText(awardsText.toString());

        setScoreTasterLabels();
        configureButtonStates();
    }

    /**
     * Sets the labels for the score, taster and their score percentage graphic
     */
    private void setScoreTasterLabels(){
        List <Integer> scores =  wine.getScores();
        List<String> tasters = wine.getTasters();
        List<Arc> scorePies = new ArrayList<>(List.of(scorePie1, scorePie2, scorePie3, scorePie4, scorePie5));
        List<Arc> pieBacks = new ArrayList<>(List.of(pieBack1, pieBack2, pieBack3, pieBack4, pieBack5));
        for (int i = 0; i < scores.size(); i++) {
            createScoreTasterLabels(String.valueOf(scores.get(i)), tasters.get(i), i);
            scorePies.get(i).setLength(360.0f * ((double) scores.get(i) /100));
            scorePies.get(i).setType(ArcType.ROUND);
            scorePies.get(i).setVisible(true);
            pieBacks.get(i).setVisible(true);
        }
    }

    /**
     * Configures the states of the fav and wish icons and the button relating to tasting notes
     */
    private void configureButtonStates(){
        tastingNotesLabel.setText(wine.getNote());

        if (tastingNotesLabel.getText() == null) {
            editNotesButton.setText("Add Note");
        } else {
            editNotesButton.setText("Edit Note");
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

    /**
     * Handles the action event when the "Tasting Notes" button is pressed.
     * Navigates to the "Tasting Notes" view by loading the corresponding FXML file and controller.
     */
    @FXML
    private void onTastingNotesPressed(){
        mainPageController.optionsBar.setVisible(false);
        mainPageController.setFromIndividual(true);
        saveState();
        mainPageController.setMainDisplay("/fxml/tasting_notes.fxml", TastingNotesController.class);
    }

    /**
     * Handles the action event when the "Wishlist" button is pressed.
     * Updates the wishlist status of the currently selected Wine.
     */
    @FXML
    private void onWishlistPressed() {
        if (wishlistButton.isSelected()) {
            wine.setWishlisted(1);
            starImage.setImage(new Image("/images/star-filled.png"));
        } else {
            wine.setWishlisted(0);
            starImage.setImage(new Image("/images/star.png"));
        }
        wineService.update(wine.getId(), wine);
    }

    /**
     * Handles the action event when the "Favourites" button is pressed.
     * Updates the favourites status of the currently selected Wine.
     */
    @FXML
    private void onFavouritesPressed() {
        if (favouritesButton.isSelected()) {
            wine.setFavourited(1);
            heartImage.setImage(new Image("/images/heart-filled.png"));
        } else {
            wine.setFavourited(0);
            heartImage.setImage(new Image("/images/heart.png"));
        }
        wineService.update(wine.getId(), wine);
    }

    /**
     * Handles the action event when the "Delete" button is pressed.
     * Asks the user to confirm deletion of the wine and proceeds to delete if confirmed.
     */
    public void onDeletePressed() {
        Alert deleteAlert = new Alert(Alert.AlertType.CONFIRMATION);
        deleteAlert.setContentText("Are you sure you would like to delete this wine? This operation is permanent and cannot be undone.");
        Optional<ButtonType> result = deleteAlert.showAndWait();
        if (result.get() == ButtonType.OK) {
            if (!wineService.delete(wine.getId())) {
                deleteAlert.setAlertType(Alert.AlertType.ERROR);
                deleteAlert.setContentText("An error occurred trying to delete this item.");
                deleteAlert.show();
            } else {
                ObservableList<Wine> wines = FXCollections.observableArrayList();
                List<String> parameters = new ArrayList<>(Collections.nCopies(8, null));
                wines.setAll((wineService.getBatch(parameters)));
                mainPageController.setWines(wines);
                mainPageController.restorePage();
            }
        }
    }

    /**
     * Handles the action event when the "Edit" button is pressed.
     * Launches the add entry page, loaded with the wine data, to edit the wine details.
     */
    public void onEditPressed() {
        saveState();
        mainPageController.launchAddEntryPage(wine.getId());
    }

    /**
     * Stores the current wine and page details as a memento in the {@link History} class,
     * allowing this state to be restored later.
     */
    @Override
    public void saveState() {
        History.addMemento(new WinePageMemento(wine, "/fxml/individual_wine.fxml", IndividualWineController.class));
    }

    /**
     * Restores the state of the controller from a given Memento object.
     * @param memento the memento to restore from
     */
    @Override
    public void restoreState(Memento memento) {
        WinePageMemento winePageMemento = (WinePageMemento) memento;
        wine = winePageMemento.getWine();
        setLabels();
    }
}
