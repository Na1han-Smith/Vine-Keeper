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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RecordInteractionStepDefinitions {
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();

    Wine entry;
    Wine wineToAdd;
    int updated;

    @Given("The user is on the add entry page with the compulsory fields filled") // AT_11
    public void userOnAddEntryWithFilledFields() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");

    }

    @When("The user clicks the add entry button button") // AT_11
    public void submitClicked(){
        wineToAdd = new Wine(99, "Envoy Outpost Pinot Noir", "Pinot Noir", 2017, 15, "New Zealand", "Nelson", "Spy Valley", " ", null, null, null, "Good wine", 0, 0);
    }

    @Then("The wine is added to the database") // AT_11
    public void checkDuplicate(){
        assertTrue(wineService.isDuplicate(wineToAdd));
    }

    @Given("The user is interacting with a record") // AT_12, AT_13
    public void userIsOnMainPage() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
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
        assertEquals(0, updated);
    }

    @When("The user clicks the submit button") // AT_13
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

    @Then("The new wine is added to the database") // AT_13
    public void newWineIsAdded() {
        boolean match;
        match = entry.equals(wineService.getOne(50));
        assertTrue(match);
    }

}
