package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.StrokeType;
import seng202.team4.models.Wine;
import seng202.team4.services.WineService;
import seng202.team4.utils.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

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
     * Sets the main page controller and initializes related components.
     * This method assigns the provided MainPageController to the current instance, retrieves the
     * current Wine object from the main page controller, and initializes labels and the
     * WineService. It is used to establish a connection between the current component and
     * the main page controller, ensuring that the current wine data and service are properly set up.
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
     * This method creates two Label objects, one for the score and one for the taster, and configures
     * their alignment and margins. The labels are then added to the GridPane at the specified row index.
     * The score label is placed in the second column (index 1) and the taster label is placed in the first column
     * (index 0) of the grid pane.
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
     * This method sets the text and images of various UI elements to reflect the properties of the wine object.
     * It updates labels for the wine's name, vintage, location, description, price, awards, scores, and tasting notes.
     * It also updates the state of the wishlist and favourites indicators based on the wine's attributes.
     * If the wine has a description, it is displayed; otherwise, a default message is shown. The method also sets
     * the button text for editing notes based on the presence of tasting notes.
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

        tastingNotesLabel.setText(wine.getNote());

        if (tastingNotesLabel.getText() == null) {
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

    /**
     * Handles the action event when the "Tasting Notes" button is pressed.
     * This method hides the options bar on the main page and updates the main page controller to indicate
     * that the navigation is coming from the individual wine view. It then sets the main display to show
     * the "Tasting Notes" view by loading the corresponding FXML file and controller.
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
     * This method updates the wishlist status of the currently selected Wine based on the state
     * of the wishlist button. If the button is selected, the wine is marked as wishlisted, and a filled star
     * image is displayed. If the button is not selected, the wine is removed from the wishlist, and an empty
     * star image is displayed. The updated wine information is saved using the WineService.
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
     * This method updates the favourites status of the currently selected Wine based on the state
     * of the favourites button. If the button is selected, the wine is marked as favourited, and a filled heart
     * image is displayed. If the button is not selected, the wine is removed from the favourites, and an empty
     * heart image is displayed. The updated wine information is saved using the WineService.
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
     * This method displays a confirmation alert asking the user to confirm the deletion of the currently
     * selected Wine. If the user confirms the deletion by clicking "OK," it attempts to delete the wine
     * using the WineService. If the deletion fails, an error alert is shown. If the deletion is successful,
     * the main display is updated to show the table view by loading the corresponding FXML file and controller.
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
                mainPageController.restorePage();
            }
        }
    }

    public void onEditPressed() {
        saveState();
        mainPageController.launchAddEntryPage(wine.getId());
    }

    @Override
    public void saveState() {
        History.addMemento(new WinePageMemento(wine, "/fxml/individual_wine.fxml", IndividualWineController.class));
    }

    @Override
    public void restoreState(Memento memento) {
        WinePageMemento winePageMemento = (WinePageMemento) memento;
        wine = winePageMemento.getWine();
        setLabels();
    }
}
