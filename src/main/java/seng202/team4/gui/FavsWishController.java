package seng202.team4.gui;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import seng202.team4.models.Wine;


public class FavsWishController {

    @FXML
    private Text numFavsWishLabel;
    @FXML
    private Text windowLabel;
    @FXML
    private TableView mainTableView;
    @FXML
    private TableColumn<Wine, String> NameCol;
    @FXML
    private TableColumn<Wine, String> WineryCol;
    @FXML
    private TableColumn<Wine, String> VarietyCol;
    @FXML
    private TableColumn<Wine, Integer> VintageCol;
    @FXML
    private TableColumn<Wine, String> CountryCol;
    @FXML
    private TableColumn<Wine, String> RegionCol;
    @FXML
    private TableColumn<Wine, Double> PriceCol;
    @FXML
    private TableColumn<Wine, Integer> ScoreCol;

        @FXML
    public void setIsFavourites(Boolean isFavourites) {
        String windowTitle;
        if (isFavourites) {
            windowTitle = "Favourites";
        } else {
            windowTitle = "Wishlist";
        }
        // Update the UI elements
        windowLabel.setText(windowTitle);
        setupColumns();
        numFavsWishLabel.setText("-1");  // Default value, shows that real number is not yet implemented
    }

    public void setupColumns() {
        NameCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("name"));
        NameCol.setResizable(false);
        NameCol.setReorderable(false);

        WineryCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("winery"));
        WineryCol.setResizable(false);
        WineryCol.setReorderable(false);

        VarietyCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("variety"));
        VarietyCol.setResizable(false);
        VarietyCol.setReorderable(false);

        VintageCol.setCellValueFactory(new PropertyValueFactory<Wine, Integer>("vintage"));
        VintageCol.setResizable(false);
        VintageCol.setReorderable(false);

        CountryCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("country"));
        CountryCol.setResizable(false);
        CountryCol.setReorderable(false);

        RegionCol.setCellValueFactory(new PropertyValueFactory<Wine, String>("region"));
        RegionCol.setResizable(false);
        RegionCol.setReorderable(false);

        PriceCol.setCellValueFactory(new PropertyValueFactory<Wine, Double>("price"));
        PriceCol.setResizable(false);
        PriceCol.setReorderable(false);

        ScoreCol.setCellValueFactory(new PropertyValueFactory<Wine, Integer>("score"));
        ScoreCol.setResizable(false);
        ScoreCol.setReorderable(false);
    }
}
