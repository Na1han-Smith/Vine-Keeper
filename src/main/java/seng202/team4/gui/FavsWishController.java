package seng202.team4.gui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import seng202.team4.models.Wine;
import seng202.team4.services.WineService;
import seng202.team4.utils.*;

import java.util.List;

public class FavsWishController implements Originator {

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
    private TableColumn<Wine, String> PriceCol;
    @FXML
    private TableColumn<Wine, String> ScoreCol;
    private MainPageController mainPageController;
    private WineService wineService;
    private boolean isFavourites;


    /**
     * This method updates the window title and the displayed list of wines depending on whether
     * the getIsFavourites parameter is true or false. It retrieves the appropriate
     * list of wines from the WineService and updates the user interface elements such as
     * the window label, number of wines label, and the table columns and rows.
     * @param mainPageController the instance for the main controller
     * @param isFavourites boolean for deciding favourites or wishlist
     */
    @FXML
    public void setIsFavourites(MainPageController mainPageController, Boolean isFavourites) {
        this.mainPageController = mainPageController;
        this.isFavourites = isFavourites;
        this.wineService = new WineService();
        setUpPage();
    }
    private void setUpPage(){
        String windowTitle;
        List<Wine> wines;

        if (isFavourites) {
            windowTitle = "Favourites";
            wines = wineService.getFavourites();
        } else {
            wines = wineService.getWishlist();
            windowTitle = "Wishlist";
        }
        windowLabel.setText(windowTitle);
        setupColumns();
        setupRows(wines);
        numFavsWishLabel.setText(String.valueOf(wines.size()));
    }

    /**
     * Configures the rows of the table view to handle mouse click events and populates the table with the given list of wines.
     * This method sets a custom row factory for the TableView that listens for double-click events on rows.
     * When a row is double-clicked, the method retrieves the corresponding Wine object and updates
     * the main page controller to display detailed information about the selected wine. It also hides the options
     * bar and navigates to the individual wine view.
     */
    private void setupRows(List<Wine> wines) {
        mainTableView.setRowFactory(tv -> {
            TableRow<Wine> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Wine rowData = row.getItem();
                    mainPageController.optionsBar.setVisible(false);
                    mainPageController.setWine(rowData);
                    mainPageController.setMainDisplay("/fxml/individual_wine.fxml", IndividualWineController.class);
                }
            });
            return row;
        });
        ObservableList<Wine> addWines = FXCollections.observableArrayList(wines);
        mainTableView.setItems(addWines);
    }


    /**
     * Configures the columns of the table view to display wine properties.
     * This method sets up the table columns to display various attributes of Wine objects, including
     * name, winery, variety, vintage, country, region, price, and score. Each column is configured to use
     * a specific property from the Wine class, and the columns are made non-resizable and non-reorder-able.
     * The price column displays the price formatted to two decimal places, and the score column displays the highest
     * score from a list of scores or "N/A" if the list is empty or contains only zero.
     */
    private void setupColumns() {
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

        PriceCol.setCellValueFactory(wines ->{
            String price = "N/A";
            if (wines.getValue().getPrice() != 0) {
                price = String.format("%.2f", wines.getValue().getPrice());
            }
            return new SimpleObjectProperty<String>(price);
        });
        PriceCol.setResizable(false);
        PriceCol.setReorderable(false);

        ScoreCol.setCellValueFactory(wines ->{
            List<Integer> scores = wines.getValue().getScores();
            if (scores.getFirst() == 0) {
                return new SimpleStringProperty("N/A");
            }
            Integer score = scores.stream().max(Integer::compareTo).get();
            return new SimpleStringProperty(score.toString());
        });
        ScoreCol.setResizable(false);
        ScoreCol.setReorderable(false);
    }

    @Override
    public void saveState() {
        History.addMemento(new FavWishMomento(isFavourites,"/fxml/favourites_wishlist.fxml", FavsWishController.class));
    }

    @Override
    public void restoreState(Memento memento) {
        FavWishMomento favWishMomento = (FavWishMomento) memento;
        isFavourites = favWishMomento.getIsFavourites();
        setUpPage();
    }
}