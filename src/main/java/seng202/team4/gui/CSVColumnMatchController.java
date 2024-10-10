package seng202.team4.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.WineService;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller class for the popup window which allows users to select the column names from the CSV they wish to import.
 * Used by processCSV() in TableViewController.java.
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */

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
    @FXML
    private Button cancelButton;
    @FXML
    private Button confirmButton;
    private List<String> headerFields;
    private List<ComboBox<String>> dropdowns = new ArrayList<>();
    private static final Logger logger = Logger.getLogger(CSVColumnMatchController.class.getName());
    private int nameCol = -1;
    private int wineryCol = -1;
    private int varietyCol = -1;
    private int vintageCol = -1;
    private int descriptionCol = -1;
    private int countryCol = -1;
    private int regionCol = -1;
    private int priceCol = -1;
    private int scoreCol = -1;
    private int tasterCol = -1;
    private String name = "Unknown";
    private String winery = "Unknown";
    private String variety = "Unknown";
    private int vintage = 0000;
    private double price = 0;
    private String country = "Unknown";
    private String region = "Unknown";
    private String description = "No description";
    private List<String> awards = new ArrayList<>();
    private int score;
    private String taster = "Unknown";
    private List<Integer> colNumPerDBAttribute = new ArrayList<>();
    private List<String> colNamePerDBAttribute = new ArrayList<>();
    List<String> attrNames = List.of("name", "winery", "variety", "vintage", "description", "country", "region", "price", "score", "taster");
    private File csvFile;
    private WineService wineService;
    DatabaseManager manager = DatabaseManager.getInstance(false);

    /**
     * Initialises the dropdown lists containing column names from the imported CSV file.
     * @param headerFields List of CSV column names
     */
    public void init(List<String> headerFields, File file, WineService wineService) {
        this.headerFields = headerFields;
        this.csvFile = file;
        this.wineService = wineService;
        setColumnNameDropdowns();
    }

    /**
     * Loops through each Combobox, setting their list of dropdown items to the imported column header names.
     */
    public void setColumnNameDropdowns() {
        this.dropdowns = List.of(nameColDropdown, wineryColDropdown, varietyColDropdown, vintageColDropdown,
                descriptionColDropdown, countryColDropdown, regionColDropdown, priceColDropdown,
                scoreColDropdown, tasterColDropdown);

        if (dropdowns.isEmpty()) {
            logger.severe("No ComboBox elements were initialized");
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
            logger.severe("No header fields found to set items for.");
        }
    }

    /**
     * Initialises each database attribute's corresponding column number in the CSV.
     */
    private void matchColsWithAttributes() {
        if (colNumPerDBAttribute.get(0) != null) {
            nameCol = colNumPerDBAttribute.get(0);
        }
        if (colNumPerDBAttribute.get(1) != null) {
            wineryCol = colNumPerDBAttribute.get(1);
        }
        if (colNumPerDBAttribute.get(2) != null) {
            varietyCol = colNumPerDBAttribute.get(2);
        }
        if (colNumPerDBAttribute.get(3) != null) {
            vintageCol = colNumPerDBAttribute.get(3);
        }
        if (colNumPerDBAttribute.get(4) != null) {
            descriptionCol = colNumPerDBAttribute.get(4);
        }
        if (colNumPerDBAttribute.get(5) != null) {
            countryCol = colNumPerDBAttribute.get(5);
        }
        if (colNumPerDBAttribute.get(6) != null) {
            regionCol = colNumPerDBAttribute.get(6);
        }
        if (colNumPerDBAttribute.get(7) != null) {
            priceCol = colNumPerDBAttribute.get(7);
        }
        if (colNumPerDBAttribute.get(8) != null) {
            scoreCol = colNumPerDBAttribute.get(8);
        }
        if (colNumPerDBAttribute.get(9) != null) {
            tasterCol = colNumPerDBAttribute.get(9);
        }
    }

    /**
     * Reads each line in the CSV file and places the selected columns into their matched database attributes.
     * A wine entry is created for each line in the CSV, with placeholder information inserted when no columns are specified
     * for an attribute.
     * @return List of Wine entries to be added to the database.
     */
    public List<Wine> createWineEntries() {
        List<Wine> wines = new ArrayList<>();
        try (Connection conn = manager.connect()) {
            BufferedReader reader = new BufferedReader(new FileReader(csvFile));
            String currentLine;
            reader.readLine();
            while ((currentLine = reader.readLine()) != null) {
                List<String> dataList = List.of(currentLine.split(","));
                if (nameCol != -1) {
                    name = dataList.get(nameCol);
                }
                if (wineryCol != -1) {
                    winery = dataList.get(wineryCol);
                }
                if (varietyCol != -1) {
                    variety = dataList.get(varietyCol);
                }
                if (vintageCol != -1) {
                    try {
                        vintage = Integer.parseInt(dataList.get(vintageCol));
                    } catch (NumberFormatException e) {
                        vintage = 0000;
                        logger.info("Non-integer record detected for vintage - replaced with default value 0000");
                    }
                }
                if (descriptionCol != -1) {
                    description = dataList.get(descriptionCol);
                }
                if (countryCol != -1) {
                    country = dataList.get(countryCol);
                }
                if (regionCol != -1) {
                    region = dataList.get(regionCol);
                }
                if (priceCol != -1) {
                    price = Double.parseDouble(dataList.get(priceCol));
                }
                if (scoreCol != -1) {
                    score = Integer.valueOf(dataList.get(scoreCol));
                }
                if (tasterCol != -1) {
                    taster = dataList.get(tasterCol);
                }
                int id = wineService.getLastID() + 1;
                Wine wine = new Wine(id,
                            name,
                            variety,
                            vintage,
                            price,
                            country,
                            region,
                            winery,
                            description,
                            awards,
                            List.of(score),
                            List.of(taster),
                            "",
                            0,
                            0);
                wines.add(wine);
            }
        } catch (IOException | SQLException ex) {
            Logger.getLogger(TableViewController.class.getName()).log(Level.SEVERE, "Error extracting wines from CSV file", ex);
        }
        return wines;
    }

    /**
     * When the Confirm button is pressed, this method records the column numbers of the CSV file in a list
     * indexed by database attribute. Column information is recorded for logging.
     * Requests user confirmation before adding data to database.
     */
    public void onConfirmPressed() {
        getDropdownSelections();
        Alert confirmImport = new Alert(Alert.AlertType.CONFIRMATION, "Import " + colNumPerDBAttribute.size() + " columns into application from " + dropdowns.size() + " columns in CSV?");

        Optional<ButtonType> result = confirmImport.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            addToDatabase();
            Alert winesAddedAlert = new Alert(Alert.AlertType.INFORMATION, "Wines successfully extracted from CSV file.");
            winesAddedAlert.show();
        }
    }

    /**
     * Retrieves the user's selections from the dropdowns and records the selected column names and their indices.
     */
    private void getDropdownSelections() {
        int i = 0;
        for (ComboBox<String> dropdown: dropdowns) {
            String selection = dropdown.getSelectionModel().getSelectedItem();
            if (selection == null) {
                colNamePerDBAttribute.add("");
                colNumPerDBAttribute.add(null);
            } else {
                colNamePerDBAttribute.add(selection);
                colNumPerDBAttribute.add(headerFields.indexOf(selection));
            }
            if (colNumPerDBAttribute.get(i) != null) {
                logger.info("Column " + colNamePerDBAttribute.get(i) + " (col# " + colNumPerDBAttribute.get(i) + ") pending insertion into db attribute " + attrNames.get(i));
            }
            i++;
        }
    }

    /**
     * Matches the columns selected by the user with database attributes and adds the corresponding {@code Wine} entries to the database.
     */
    public void addToDatabase() {
        matchColsWithAttributes();
        List<Wine> wines = createWineEntries();
        for (Wine wine: wines) {
            wineService.add(wine);
        }
    }

    public void setColNumPerDBAttribute(List<Integer> colNumPerDBAttribute) {
        this.colNumPerDBAttribute = colNumPerDBAttribute;
    }

    public void onCancelPressed() {
        //not yet implemented
    }

    public List<String> getHeaderFields() {
        return headerFields;
    }

    public void setHeaderFields(List<String> headerFields) {
        this.headerFields = headerFields;
    }

    public File getCsvFile() {
        return csvFile;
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
}
