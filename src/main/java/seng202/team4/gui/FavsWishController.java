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
    private String windowTitle;

    /**
     * Initialization of GUI elements for either favourites or wishlist, called when this controller is used.
     * @param isFavourites boolean decides to set up controller for favourites or for wishlist.
     */
    @FXML
    private void initialize(Boolean isFavourites) {

        if (isFavourites) {
            windowTitle = "Favourites";
        } else {
            windowTitle = "Wishlist";
        }
        // set up GUI elements
        favsWishLabel.setText(windowTitle);
        windowLabel.setText(windowTitle);
        numFavsWishLabel.setText("-1");  // -1 to indicate number of favourites/wishlist is not implemented
    }
}
