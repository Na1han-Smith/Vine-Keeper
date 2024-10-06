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

public class TableFilterStepDefinitions {

    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    List<Wine> entries;
    int updated;
    boolean deleted;

    @Given("The user is on the main page")
    public void userIsOnMainPage() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }

    @When("The user searches with some text in the search bar") // AT_2
    public void userSearchesForWines() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "Awesome Wines", "null", "null", "null", "null", "null", "null", "null", "null");
        entries = wineService.getBatch(parameters);
    }

    @Then("A list of relevant wines is returned and displayed in the table, or empty if no results") // AT_2
    public void searchResultsGiven() {
        assertNotNull(entries);
    }

    @When("The user chooses another filter") // AT_3
    public void userChoosesExtraFilter() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "US", "California", "null", "null", "null", "null", "null", "null");
        entries = wineService.getBatch(parameters);
    }

    @Then("A batch of wines with multiple filters is shown") // AT_3
    public void batchGivenWithMultipleFilters() {
        assertNotNull(entries);
    }
}