package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.scene.text.Text;


public class FavsWishController {

    @FXML
    public Text favsWishLabel;
    @FXML
    public Text numFavsWishLabel;
    @FXML
    public Text windowLabel;


    /**
     * Initialization of GUI elements for either favourites or wishlist, called from MainPaigeController.
     */
    public void setIsFavourites(Boolean isFavourites) {
        String windowTitle;
        if (isFavourites) {
            windowTitle = "Favourites";
        } else {
            windowTitle = "Wishlist";
        }
        // Update the UI elements
        favsWishLabel.setText(windowTitle);
        windowLabel.setText(windowTitle);
        numFavsWishLabel.setText("-1");  // Default value, shows that real number is not yet implemented
    }
}
