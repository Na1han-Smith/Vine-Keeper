package seng202.team4.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.WineService;

import java.util.List;

import static org.junit.Assert.assertNotNull;

public class DataSortingStepDefinitions {
    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    List<Wine> entries;
    int updated;
    boolean deleted;

    @Given("The user is on the table view page")
    public void userIsSortingData() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user sorts by from no previous sorting") // AT_5
    public void userChoosesFirstSorting() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "null", "null", "null", "null", "null", "null", "null", "Variety");
        entries = wineService.getBatch(parameters);
    }
    @Then("The batch is sorted") // AT_5
    public void batchGivenWithFirstSorting() {
        assertNotNull(entries);
    }
    @When("The user sorts by after having already sorted") // AT_6
    public void userChoosesAnotherSortBy() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "null", "null", "null", "null", "null", "null", "null", "Variety");
        entries = wineService.getBatch(parameters);
        List<String> parameters2 = List.of("0", "null", "null", "null", "null", "null", "null", "null", "null", "Countries");
        entries = wineService.getBatch(parameters2);
    }
    @Then("The batch is resorted") // AT_6
    public void batchGivenResorted() {
        assertNotNull(entries);
    }
}
