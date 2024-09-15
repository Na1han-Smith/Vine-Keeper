package seng202.team4.gui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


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
    private TableColumn<Wine, String> PriceCol;
    @FXML
    private TableColumn<Wine, String> ScoreCol;
    private MainPageController mainPageController;
    private WineService wineService;

    @FXML
    public void setIsFavourites(Boolean isFavourites) {
        mainPageController = new MainPageController();
        String windowTitle;
        List<Wine> wines = new ArrayList<>();
        this.wineService = new WineService();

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

    public void setupRows(List<Wine> wines) {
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

        List<Wine> nonNullWines = wines.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        ObservableList<Wine> addWines = FXCollections.observableArrayList(nonNullWines);
        mainTableView.setItems(addWines);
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

        PriceCol.setCellValueFactory(wines ->{
            String price = "N/A";
            if (wines.getValue() != null) {
                if (wines.getValue().getPrice() != 0) {
                    price = String.format("%.2f", wines.getValue().getPrice());
                }
            }
            return (ObservableValue<String>) new SimpleObjectProperty<String>(price);
        });
        PriceCol.setResizable(false);
        PriceCol.setReorderable(false);

        ScoreCol.setCellValueFactory(wines ->{
            List<Integer> scores = wines.getValue().getScores();
            if (scores.isEmpty()) {
                return new SimpleStringProperty("N/A");
            }
            Integer score = scores.stream().max(Integer::compareTo).get();
            return new SimpleStringProperty(score.toString());
        });
        ScoreCol.setResizable(false);
        ScoreCol.setReorderable(false);
    }
}
