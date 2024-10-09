package seng202.team4.gui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.geometry.Side;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;
import seng202.team4.models.Wine;
import seng202.team4.services.WineService;
import seng202.team4.utils.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Controller class for managing the favorites and wishlist interface in the GUI.
 * Handles the user interface components such as tables and buttons for
 * displaying a user's favorite or wishlist wines, along with statistical data.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class FavsWishController implements Originator {
    @FXML
    public Spinner<String> dataSelector;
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
    @FXML
    private PieChart varietyChart;
    private MainPageController mainPageController;
    private List<Wine> wines;
    private HashMap<String, Integer> varieties;
    private HashMap<String, Integer> countries;
    private HashMap<String, Integer> vintage;
    private WineService wineService;
    private boolean isFavourites;

    /**
     * Updates window title and displayed list of wines depending on getIsFavourites parameter.
     * Retrieves appropriate list of wines and updates interface elements.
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

    /**
     * Sets up the window for either favourites or wishlist and sets up columns for tableView
     */
    private void setUpPage() {
        String windowTitle;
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
        initializeGraphing();
    }

    /**
     * Populates spinner selector with the wine attributes
     * Sets the attributes to graph by calling getStatistics()
     * Runs createPieCharts() if a spinner input is detected
     */
    public void initializeGraphing() {
        // Setup spinner
        ObservableList<String> items = FXCollections.observableArrayList("Variety", "Country", "Vintage");
        SpinnerValueFactory<String> valueFactory = new SpinnerValueFactory.ListSpinnerValueFactory<>(items);
        dataSelector.setValueFactory(valueFactory);
        dataSelector.getValueFactory().setValue(items.getFirst());

        // Setup data to graph
        varieties = getStatistics(Wine::getVariety);
        countries = getStatistics(Wine::getCountry);
        vintage = getStatistics(wine -> String.valueOf(wine.getVintage()));
        createPieCharts(varieties);  // Initialize graph to varieties

        // Create spinner listener
        dataSelector.valueProperty().addListener((observable, oldValue, newValue) -> {
            switch (newValue) {
                case "Variety":
                    createPieCharts(varieties);
                    break;
                case "Country":
                    createPieCharts(countries);
                    break;
                case "Vintage":
                    createPieCharts(vintage);
                    break;
            }
        });
    }

    /**
     * Extracts the fields in favourite/wishlist wines and counts the frequency of each field.
     * @param attributeExtractor the attribute/wine field to get the frequencies of
     * @return HashMap of the wine attribute with a count of each attributes frequency appearing in favs/wish
     */
    public HashMap<String, Integer> getStatistics(Function<Wine, String> attributeExtractor) {
        HashMap<String, Integer> varieties = new HashMap<>();
        for (Wine wine : wines) {
            String attribute = attributeExtractor.apply(wine);
            if (varieties.containsKey(attribute)) {
                varieties.put(attribute, varieties.get(attribute) + 1);
            } else {
                varieties.put(attribute, 1);
            }
        }
        return varieties;
    }

    /**
     * Plots a pie chart of attributes from Wine for wines in favourites/wishlist
     * @param data HashMap containing the attribute names to plot along with its frequencies
     */
    public void createPieCharts(HashMap<String, Integer> data) {
        varietyChart.getData().clear();
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            // Add each variety and its count to the PieChart data
            pieChartData.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        // Setup pie chart legends and data
        varietyChart.setLabelsVisible(false);
        varietyChart.setLabelLineLength(0);
        varietyChart.setLegendVisible(true);
        varietyChart.setLegendSide(Side.TOP);
        varietyChart.getData().addAll(pieChartData);
    }

    /**
     * Configures and populates the rows of the TableView to listen for mouse clicks, and
     * opens the wine details view on double-click.
     * @param wines the list of wines to display in the TableView
     */
    private void setupRows(List<Wine> wines) {
        mainTableView.setRowFactory(tv -> {
            TableRow<Wine> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Wine rowData = row.getItem();
                    mainPageController.optionsBar.setVisible(false);
                    mainPageController.setWine(rowData);
                    saveState();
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
     * Each column is configured to use a specific property from the Wine class.
     */
    private void setupColumns() {
        NameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        NameCol.setResizable(false);
        NameCol.setReorderable(false);

        WineryCol.setCellValueFactory(new PropertyValueFactory<>("winery"));
        WineryCol.setResizable(false);
        WineryCol.setReorderable(false);

        VarietyCol.setCellValueFactory(new PropertyValueFactory<>("variety"));
        VarietyCol.setResizable(false);
        VarietyCol.setReorderable(false);

        VintageCol.setCellValueFactory(new PropertyValueFactory<>("vintage"));
        VintageCol.setResizable(false);
        VintageCol.setReorderable(false);

        CountryCol.setCellValueFactory(new PropertyValueFactory<>("country"));
        CountryCol.setResizable(false);
        CountryCol.setReorderable(false);

        RegionCol.setCellValueFactory(new PropertyValueFactory<>("region"));
        RegionCol.setResizable(false);
        RegionCol.setReorderable(false);

        PriceCol.setCellValueFactory(wines ->{
            String price = "N/A";
            if (wines.getValue().getPrice() != 0) {
                price = String.format("%.2f", wines.getValue().getPrice());
            }
            return new SimpleObjectProperty<>(price);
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

    /**
     * Saves the current state of the controller, preserving the favorites or wishlist selection.
     */
    @Override
    public void saveState() {
        History.addMemento(new FavWishMomento(isFavourites,"/fxml/favourites_wishlist.fxml", FavsWishController.class));
    }

    /**
     * Restores the state of the controller from a given Memento object.
     * @param memento the memento to restore from
     */
    @Override
    public void restoreState(Memento memento) {
        FavWishMomento favWishMomento = (FavWishMomento) memento;
        isFavourites = favWishMomento.getIsFavourites();
        setUpPage();
    }
}