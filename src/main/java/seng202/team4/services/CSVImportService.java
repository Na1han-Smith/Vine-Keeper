package seng202.team4.services;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import seng202.team4.gui.MappingController;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for handling logic database operations for the CSV import process.
 * Used by CSVColumnMatchController.java
 *
 * @author amc525, bir17, for21, hgr82, nsm96, the82
 */
public class CSVImportService {

    private final WineService wineService;
    DatabaseManager manager = DatabaseManager.getInstance(false);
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
    private File csvFile;
    private static final Logger logger = LogManager.getLogger(MappingController.class);
    /**
     * Constructs a new CSVImportService with the specified WineService and Logger.
     * @param wineService The WineService used for adding Wines to the database
     */
    public CSVImportService(WineService wineService) {
        this.wineService = wineService;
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
                        null,
                        0,
                        0);
                wines.add(wine);
            }
        } catch (IOException | SQLException ex) {
            logger.warn("Error extracting wines from CSV file", ex);
        }
        return wines;
    }

    /**
     * Matches the columns selected by the user with database attributes and adds the corresponding {@code Wine} entries to the database.
     */
    public void addToDatabase(List<Integer> colNumPerDBAttribute, File csvFile) {
        this.colNumPerDBAttribute = colNumPerDBAttribute;
        this.csvFile = csvFile;
        matchColsWithAttributes();
        List<Wine> wines = createWineEntries();
        for (Wine wine: wines) {
            wineService.add(wine);
        }
    }

    /**
     * Validates the dropdowns to ensure they are not null, are part of the column options, and are not double ups
     * @param selection dropdown contents
     * @return true if valid selection
     */
    public boolean validSelection(Object selection, List<String> chosenAttributes, List<String> headerFields) {
        if (selection == null) { // field cannot be null
            return false;
        } else {
            String selectionString = (String) selection;
            // check that chosen column is not already selected and is a valid option from the columns in csv
            if (!chosenAttributes.contains(selectionString) && headerFields.contains(selectionString)) {
                return true;
            } else {
                return false;
            }
        }
    }
}
