package seng202.team4.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.WineService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ViewTastingNotesStepDefinitions {
    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    List<Wine> entries;
    int updated;
    boolean deleted;

    @Given("The user is on tasting notes page")
    public void userIsOnTastingNotesPage() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user clicks once on a wine in the tasting notes page") // AT_27
    public void userClicksOnTastingNote() {
        entry = wineService.getOne(25);
        entry.setNote("Success");
        wineService.update(25, entry);
    }
    @Then("The tasting note is displayed for that wine") // AT_27
    public void tastingNoteDisplayed() {
        assertEquals("Success", wineService.getOne(25).getNote());
    }
}
