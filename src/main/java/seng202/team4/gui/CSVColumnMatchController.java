package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import seng202.team4.models.Wine;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.services.CSVImportService;
import seng202.team4.services.WineService;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Controller class for the popup window which allows users to select the column names from the CSV they wish to import.
 * Used by processCSV() in TableViewController.java.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */

public class CSVColumnMatchController {
    public AnchorPane loadingPane;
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
    @FXML
    private Button cancelButton;
    @FXML
    private Button confirmButton;
    @FXML
    private Label errorLabel;
    private List<String> headerFields;
    private List<ComboBox<String>> dropdowns;
    private List<ComboBox<String>> dropdownsReq = new ArrayList<>();
    private static final Logger logger = LogManager.getLogger(CSVColumnMatchController.class);
    private List<Integer> colNumPerDBAttribute = new ArrayList<>();
    private List<String> colNamePerDBAttribute = new ArrayList<>();
    List<String> attrNames = List.of("name", "winery", "variety", "vintage", "description", "country", "region", "price", "score", "taster");
    List<String> attrNamesOpt = List.of("description", "price", "score", "taster");
    List<String> attrNamesReq = List.of("name", "winery", "variety", "vintage", "country", "region");
    private File csvFile;
    private WineService wineService;
    CSVImportService csvImportService;
    Stage stage;
    private MainPageController mainPageController;

    /**
     * Initialises the dropdown lists containing column names from the imported CSV file.
     * @param headerFields List of CSV column names
     */
    public void init(List<String> headerFields, File file, WineService wineService, Stage stage, MainPageController mainPageController) {
        this.headerFields = headerFields;
        this.csvFile = file;
        this.wineService = wineService;
        this.csvImportService = new CSVImportService(wineService);
        this.stage = stage;
        setColumnNameDropdowns();
        this.mainPageController = mainPageController;
    }

    /**
     * Loops through each Combobox, setting their list of dropdown items to the imported column header names.
     */
    public void setColumnNameDropdowns() {
        this.dropdowns = List.of(nameColDropdown, wineryColDropdown, varietyColDropdown, vintageColDropdown,
                descriptionColDropdown, countryColDropdown, regionColDropdown, priceColDropdown,
                scoreColDropdown, tasterColDropdown);
        this.dropdownsReq = List.of(nameColDropdown, wineryColDropdown, varietyColDropdown, vintageColDropdown,
                countryColDropdown, regionColDropdown);

        if (dropdowns.isEmpty()) {
            logger.warn("No ComboBox elements were initialized");
            return;
        }
        ObservableList<String> headers = FXCollections.observableArrayList();
        headers.add("");
        headers.addAll(headerFields);

        if (headerFields != null) {
            for (ComboBox<String> dropdown : dropdowns) {
                dropdown.setItems(headers);
            }
        } else {
            logger.warn("No header fields found to set items for.");
        }
    }

    /**
     * When the Confirm button is pressed, this method records the column numbers of the CSV file in a list
     * indexed by database attribute. Column information is recorded for logging.
     * Requests user confirmation before adding data to database.
     */
    public void onConfirmPressed() {
        errorLabel.setText("");
        ExecutorService executorService = Executors.newSingleThreadExecutor();

        if (getDropdownSelections()) {
            Alert confirmImport = new Alert(Alert.AlertType.CONFIRMATION, "Import " + colNumPerDBAttribute.size() + " columns into application from " + (dropdowns.size()) + " columns in CSV?");
            confirmImport.setTitle("Confirm Import");
            confirmImport.setHeaderText(null);
            Optional<ButtonType> result = confirmImport.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.OK) {
                loadingPane.setVisible(true);

                Future<?> future = executorService.submit(() -> {
                    csvImportService.addToDatabase(colNumPerDBAttribute, csvFile);
                });

                // Wait for the task to complete
                executorService.submit(() -> {
                    try {
                        future.get();
                        javafx.application.Platform.runLater(() -> {
                            Alert winesAddedAlert = new Alert(Alert.AlertType.INFORMATION, "Wines successfully extracted from CSV file.");
                            winesAddedAlert.show();
                            loadingPane.setVisible(false);
                            ObservableList<Wine> wines = FXCollections.observableArrayList();
                            List<String> parameters = new ArrayList<>(Collections.nCopies(8, null));
                            wines.setAll((wineService.getBatch(parameters)));
                            mainPageController.setWines(wines);
                            mainPageController.checkTableView();
                            stage.close();
                            logger.info("Finished uploading");
                        });
                    } catch (Exception e) {
                        javafx.application.Platform.runLater(() -> {
                            Alert errorAlert = new Alert(Alert.AlertType.ERROR, "Error occurred during CSV import.");
                            errorAlert.show();
                            loadingPane.setVisible(false);
                        });
                        logger.error("Error while waiting for task to complete", e);
                    } finally {
                        executorService.shutdown();
                    }
                });
            }
        } else {
            errorLabel.setText("Please select a unique column for all required * attributes");
        }
        colNumPerDBAttribute = new ArrayList<>();
    }

    /**
     * Retrieves the user's selections from the dropdowns and records the selected column names and their indices.
     * @return boolean true if successful, or false if an error occurred (not all required columns selected)
     */
    private boolean getDropdownSelections() {
        List<String> chosenAttributes = new ArrayList<>();
        int i = 0;
        for (ComboBox<String> dropdown: dropdowns) {
            String selection = dropdown.getSelectionModel().getSelectedItem();
            if (dropdownsReq.contains(dropdown)) {
                if (!csvImportService.validSelection(selection, chosenAttributes, headerFields)) {
                    return false;
                } else {
                    chosenAttributes.add(selection);
                    colNamePerDBAttribute.add(selection);
                    colNumPerDBAttribute.add(headerFields.indexOf(selection));
                }
            } else {
                if (selection == null || selection.isEmpty()) {
                    colNamePerDBAttribute.add("");
                    colNumPerDBAttribute.add(null);
                } else if (csvImportService.validSelection(selection, chosenAttributes, headerFields)) {
                    chosenAttributes.add(selection);
                    colNamePerDBAttribute.add(selection);
                    colNumPerDBAttribute.add(headerFields.indexOf(selection));
                } else {
                    return false;
                }
            }
            if (colNumPerDBAttribute.get(i) != null) {
                logger.info("Column " + colNamePerDBAttribute.get(i) + " (col# " + colNumPerDBAttribute.get(i) + ") pending insertion into db attribute " + attrNames.get(i));
            }
            i++;
        }
        return true;
    }

    public void onCancelPressed() {
        stage.close();
    }

    public List<String> getHeaderFields() {
        return headerFields;
    }

    public void setHeaderFields(List<String> headerFields) {
        this.headerFields = headerFields;
    }

    public void setCsvFile(File csvFile) {
        this.csvFile = csvFile;
    }

    public WineService getWineService() {
        return wineService;
    }

    public void setWineService(WineService wineService) {
        this.wineService = wineService;
    }

    /**
     * Gets the {@code CSVImportService} instance associated with this controller.
     * @return The {@code CSVImportService} used for importing CSV files.
     */
    public CSVImportService getCsvImportService() {
        return csvImportService;
    }

    public void setCsvImportService(CSVImportService csvImportService) {
        this.csvImportService = csvImportService;
    }
}
