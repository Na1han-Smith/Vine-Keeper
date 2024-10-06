package seng202.team4.cucumber;

import io.cucumber.java.en.*;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.WineService;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DatabaseStepDefinitions {

    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    List<Wine> entries;
    int updated;
    boolean deleted;

    @Given("The user is on the app with a database")
    public void userIsOnAddEntryPage() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user opens the table view screen")
    public void userOpensTableView() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "null", "null", "null", "null", "null", "null", "null", "null");
        entries = wineService.getBatch(parameters);
    }
    @Then("A batch of wines is shown")
    public void batchGiven() {
        assertNotNull(entries);
    }

    @When("The user chooses one filter")
    public void userChoosesFirstFilter() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "US", "null", "null", "null", "null", "null", "null", "null");
        entries = wineService.getBatch(parameters);
    }
    @Then("A batch of wines with one filter is shown")
    public void batchGivenWithOneFilter() {
        assertNotNull(entries);
    }


}