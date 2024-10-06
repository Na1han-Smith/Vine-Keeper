package seng202.team4.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.WineService;

import java.util.List;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RecordRemovalStepDefinitions {
    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    List<Wine> entries;
    int updated;
    boolean deleted;

    @Given("The user is on an existing wine")
    public void userIsOnExistingWine() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user clicks the confirm delete button") // AT_13
    public void userDeletesAWine() {
        deleted = wineService.delete(10);
    }

    @Then("The wine is deleted from the database") // AT_13
    public void wineIsDeleted() {
        assertTrue(deleted);
        assertNull(wineService.getOne(10));
    }
}
