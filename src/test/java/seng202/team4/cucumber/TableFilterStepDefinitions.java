package seng202.team4.cucumber;

import io.cucumber.java.en.*;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.WineService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class TableFilterStepDefinitions {

    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    static WineService wineService = new WineService();
    List<Wine> entries;


    @Given("The user is on the main page")
    public void userIsOnMainPage() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }

    @When("The user searches with some text in the search bar") // AT_2
    public void userSearchesForWines() {
        //[searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = Arrays.asList("Awesome Wines", null, null, null, null, null, null, null);
        entries = wineService.getBatch(parameters);
    }

    @Then("A list of relevant wines is returned and displayed in the table, or empty if no results") // AT_2
    public void searchResultsGiven() {
        assertNotNull(entries);
    }

    @When("The user chooses another filter") // AT_3
    public void userChoosesExtraFilter() {
        //[ searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = Arrays.asList(null, "US", "California", null, null, null, null, null);
        entries = wineService.getBatch(parameters);
    }

    @Then("A batch of wines with multiple filters is shown") // AT_3
    public void batchGivenWithMultipleFilters() {
        assertNotNull(entries);
    }

    @And("Search performed with at least one filter and content in the search bar") // AT_4
    public void performFilteredSearch(){
        List<String> parameters = Arrays.asList("Seasonal", "New Zealand", null, null, null, null, null, null);
        entries = wineService.getBatch(parameters);
    }

    @When("The reset button is clicked")
    public void resetClicked(){
        List<String> parameters = Arrays.asList("Seasonal", null, null, null, null, null, null, null);
        entries = wineService.getBatch(parameters);
    }

    @Then("Then the table is in the same state as when the home button is pressed") // AT_4
    public void tableIsReset(){
        List<String> parameters = Arrays.asList("Seasonal", null, null, null, null, null, null, null);
        List<Wine> search = wineService.getBatch(parameters);
        assertEquals(entries, search);
    }
}