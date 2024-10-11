package seng202.team4.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.WineService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class DataSortingStepDefinitions {
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    static WineService wineService = new WineService();
    List<Wine> entries;

    @Given("The user is on the table view page")
    public void userIsSortingData() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
        List<String> parameters = new ArrayList<>(Collections.nCopies(8,null));
        entries = wineService.getBatch(parameters);
    }
    @When("The user sorts by Vintage (Low to High) from no previous sorting") // AT_5
    public void userChoosesFirstSorting() {
        String sortBy = "Vintage (Low to High)";
        entries.sort(Comparator.comparing(Wine::getVintage));
    }
    @Then("The list is sorted") // AT_5
    public void listWithFirstSorting() {
        assertEquals(entries.get(0), wineService.getOne(0));
        assertEquals(entries.getLast(), wineService.getOne(16));
    }
    @When("The user sorts by Vintage (High to Low) after having already been sorted") // AT_6
    public void userChoosesAnotherSortBy() {
        entries.sort(Comparator.comparing(Wine::getVintage, Comparator.reverseOrder()));
    }
    @Then("The list is resorted") // AT_6
    public void listSecondSorting() {
        assertEquals(entries.get(0), wineService.getOne(16));
        assertEquals(entries.getLast(), wineService.getOne(2));
    }
}
