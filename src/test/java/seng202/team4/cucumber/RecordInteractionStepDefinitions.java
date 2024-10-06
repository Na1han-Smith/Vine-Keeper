package seng202.team4.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.WineService;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RecordInteractionStepDefinitions {
    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    List<Wine> entries;
    int updated;
    boolean deleted;

    @Given("The user is interacting with a record")
    public void userIsOnMainPage() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user clicks the submit button") // AT_9
    public void userClicksTheAddEntryButton() {
        List<String> awards = new ArrayList<>();
        awards.add("Great Award");
        List<String> tasters = new ArrayList<>();
        tasters.add("Skilled Taster");
        List<Integer> scores = new ArrayList<>();
        scores.add(95);
        entry = new Wine(99, "Pinot Noir", "Pinot Noir", 2023, 15, "New Zealand", "Nelson", "Seifried", "The palate is smooth, supple and gentle with restrained berry fruits and gentle savoury oak spice notes, leaving a long generous finish on the palate.", awards, scores, tasters, "Good wine", 0, 0);
        wineService.add(entry);
    }

    @Then("The new wine is added to the database") // AT_9
    public void newWineIsAdded() {
        boolean match = false;
        match = entry.equals(wineService.getOne(50));
        assertTrue(match);
    }
    @When("The user clicks the update button") // AT_12
    public void userClicksTheUpdateEntryButton() {
        entry = wineDAO.getOne(33);
        entry.setName("Updated Name");
        entry.setWinery("Updated Winery");
        entry.setPrice(35);
        updated = wineService.update(33, entry);
    }

    @Then("The wine is updated in the database") // AT_12
    public void wineIsUpdated() {
        assertNotNull(wineService.getOne(33));
        assertEquals(0, updated);
    }

}
