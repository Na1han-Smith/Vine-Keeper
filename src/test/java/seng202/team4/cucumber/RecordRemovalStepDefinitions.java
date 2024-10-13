package seng202.team4.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.WineService;


import static org.junit.jupiter.api.Assertions.assertTrue;

public class RecordRemovalStepDefinitions {
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    static WineService wineService = new WineService();
    boolean deleted;

    @Given("The user is on an existing wine")
    public void userIsOnExistingWine() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user clicks the confirm delete button") // AT_15
    public void userDeletesAWine() {
        deleted = wineService.delete(10);
    }

    @Then("The wine is deleted from the database") // AT_15
    public void wineIsDeleted() {
        assertTrue(deleted);
    }
}
