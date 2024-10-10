package seng202.team4.cucumber;

import io.cucumber.java.en.*;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.WineService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertNotNull;

public class DatabaseStepDefinitions {
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    static WineService wineService = new WineService();
    List<Wine> entries;


    @Given("The user is on the app with a database")
    public void userIsOnAddEntryPage() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user opens the table view screen") // AT_1
    public void userOpensTableView() {
        //[searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        //List<String> parameters = List.of("null", "null", "null", "null", "null", "null", "null", "null", "null", "null", "null");
        //List<String> parameters = List.of(null, null, null, null, null, null, null, null, null, null, null);
        List<String> parameters = new ArrayList<>(Collections.nCopies(8,null));
        entries = wineService.getBatch(parameters);
    }
    @Then("A batch of wines is shown") // AT_1
    public void batchGiven() {
        assertNotNull(entries);
    }

}