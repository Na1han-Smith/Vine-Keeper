package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import seng202.team4.services.LocationService;
import seng202.team4.services.TableViewService;
import seng202.team4.services.WineService;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public class CSVColumnMatchController {
    @FXML
    private ComboBox<String> nameColDropdown;
    @FXML
    private ComboBox<String> wineryColDropdown;
    @FXML
    private ComboBox<String> varietyColDropdown;
    @FXML
    private ComboBox<String> vintageColDropdown;
    @FXML
    private ComboBox<String> descriptionColDropdown;
    @FXML
    private ComboBox<String> countryColDropdown;
    @FXML
    private ComboBox<String> regionColDropdown;
    @FXML
    private ComboBox<String> priceColDropdown;
    @FXML
    private ComboBox<String> scoreColDropdown;
    @FXML
    private ComboBox<String> tasterColDropdown;
    private String[] headerFields;
    private List<ComboBox<String>> dropdowns;
    private static final Logger logger = Logger.getLogger(CSVColumnMatchController.class.getName());

    public CSVColumnMatchController() {

    }

    /**
     * Called by TableViewController after a CSV file has been selected for import.
     * Sets up the stage of the popup and loads the scene.
     * @param popupStage Stage of the popup window
     * @throws IOException
     */
    public void start(Stage popupStage, String[] headerFields) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/csv_column_select.fxml"));
        AnchorPane root = loader.load();

        Scene scene = new Scene(root);
        popupStage.setScene(scene);
        popupStage.setResizable(false);
        popupStage.setTitle("Vinekeeper - Import CSV");
        Image icon = new Image(getClass().getResourceAsStream("/images/vk-icon.png"));
        popupStage.getIcons().add(icon);
        popupStage.show();

        this.headerFields = headerFields;
        System.out.println("Header fields received: ");
        for (String header : headerFields) {
            System.out.println(header);
        }
        setColumnNameDropdowns();
        System.out.println("Header fields received");
    }

    /**
     * Loops through each Combobox, setting their list of dropdown items to the imported column header names.
     */
    public void setColumnNameDropdowns() {
        this.dropdowns = List.of(nameColDropdown, wineryColDropdown, varietyColDropdown, vintageColDropdown,
                descriptionColDropdown, countryColDropdown, regionColDropdown, priceColDropdown,
                scoreColDropdown, tasterColDropdown);
        ObservableList<String> headers = FXCollections.observableArrayList(headerFields);
        if (headerFields != null) {
            for (ComboBox<String> dropdown : dropdowns) {
                dropdown.setItems(headers);
                System.out.println("Yayyy");

            }
        } else {
            System.out.println("Noooo");
            logger.severe("No header fields found to set items for.");
        }

    }

    public void setHeaderFields(String[] headerFields) {
        this.headerFields = headerFields;
        System.out.println(headerFields);
    }
}
