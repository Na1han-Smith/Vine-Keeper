package seng202.team4.cucumber;

import io.cucumber.java.en.*;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.WineService;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DatabaseStepDefinitions {

    static WineDAO wineDAO = new WineDAO();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    Wine entry2;
    int updated;

    @Given("The user is on the add new wine entry page and have entered the attributes for a wine")
    public void userIsOnAddEntryPage() {
        databaseManager.resetDB();
        databaseManager.populateDB();
    }

    @When("The user clicks the submit button")
    public void userClicksTheAddEntryButton() {
        List<String> awards = new ArrayList<>();
        awards.add("Great Award");
        List<String> tasters = new ArrayList<>();
        tasters.add("Skilled Taster");
        List<Integer> scores = new ArrayList<>();
        scores.add(95);
        entry = new Wine(99, "Pinot Noir", "Pinot Noir", 2023, 15, "New Zealand", "Nelson", "Seifried", "The palate is smooth, supple and gentle with restrained berry fruits and gentle savoury oak spice notes, leaving a long generous finish on the palate.",awards, scores, tasters, "Good wine", 0, 0);
        wineDAO.add(entry);
    }

    @Then("The new wine is added to the database")
    public void newWineIsAdded() {
        boolean match = false;
        match = entry.equals(wineDAO.getOne(50));
        assertTrue(match);
    }

//    Scenario: The user attempts to update an existing wine, the database is updated and individual wine page is launched
//    Given The user is on the add new wine entry page and have entered the attributes for a wine
//    When The user clicks the submit button
//    Then The wine is updated in the database

//    @When("The user clicks the update button")
//    public void userClicksTheUpdateEntryButton() {
//        entry2 = wineDAO.getOne(33);
//        entry2.setName("Updated Name");
//        entry2.setWinery("Updated Winery");
//        entry2.setPrice(35);
//        updated = wineDAO.update(33, entry2);
//    }
//
//    @Then("The wine is updated in the database")
//    public void wineIsUpdated() {
//        boolean match2 = false;
//        match2 = entry2.equals(wineDAO.getOne(33));
//        assertEquals(0, updated);
//        assertTrue(match2);
//    }
}