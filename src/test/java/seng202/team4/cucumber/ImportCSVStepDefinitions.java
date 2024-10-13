package seng202.team4.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.gui.CSVColumnMatchController;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.CSVImportService;
import seng202.team4.services.WineService;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ImportCSVStepDefinitions {
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    static WineService wineService = new WineService();
    File file;
    List<String> attrNames = List.of("Name", "Winery", "Variety", "Vintage", "Description", "Country", "Region", "Price", "Score", "Taster");
    private List<Integer> colNumPerDBAttribute = new ArrayList<>(Collections.nCopies(10, null));
    CSVColumnMatchController csvColumnMatchController = new CSVColumnMatchController();
    private List<String> headerFields;
    boolean hasFirstRowImported;

    @Given("The user selects a CSV file named {string}") // AT_7
    public void theUserSelectsACSVFileNamed(String fileName) throws IOException {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");

        ClassLoader classLoader = getClass().getClassLoader();
        URL resource = classLoader.getResource(fileName);

        this.file = new File(resource.getFile());

        WineService wineService = new WineService();
        CSVImportService csvImportService = new CSVImportService(wineService);
        csvColumnMatchController.setCsvImportService(csvImportService);

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String headerLine = reader.readLine();

            if (headerLine != null) {
                this.headerFields = List.of(headerLine.split(","));
            } else {
                throw new IllegalStateException("Header line is null, check the CSV file content.");
            }
        }

        csvColumnMatchController.setHeaderFields(headerFields);
        csvColumnMatchController.setWineService(wineService);
        csvColumnMatchController.setCsvFile(file);
    }

    /**
     * Sets the index of the given attribute name to the column name to be imported into that attribute.
     * @param columnName Name of the selected column from the CSV file
     * @param attrName Name of the database attribute to import the column into
     */
    @When("User selects {string} into {string} dropdown")
    public void userSelectsIntoDropdown(String columnName, String attrName) {
        int index = attrNames.indexOf(attrName);
        colNumPerDBAttribute.set(index, headerFields.indexOf(columnName));
    }

    @When("User confirms the selection")
    public void userConfirmsTheSelection() {
        csvColumnMatchController.getCsvImportService().addToDatabase(colNumPerDBAttribute, file);

        Wine expectedFirstWine = new Wine(50, "Plume Pinot Noir", "Red", 2017, 0, "New Zealand", "Marlborough", "Lake Chalice", "No description", new ArrayList<>(), List.of(86), new ArrayList<>(), "", 0, 0);
        hasFirstRowImported = expectedFirstWine.equals(wineService.getOne(50));
    }

    @Then("The valid rows are imported into the specified columns and the user is notified of the import's success")
    public void validRowsImported() {
        assertTrue(hasFirstRowImported);
    }
}
