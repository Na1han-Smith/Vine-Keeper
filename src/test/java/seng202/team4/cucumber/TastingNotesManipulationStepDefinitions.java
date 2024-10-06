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

public class TastingNotesManipulationStepDefinitions {

    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    List<Wine> entries;
    int updated;
    boolean deleted;

    @Given("The user is on a tasting note")
    public void userIsOnATastingNote() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user attempts to delete a tasting note from a wine") // AT_28
    public void userDeletesATastingNote() {
        entry = wineService.getOne(22);
        entry.setNote(null);
        wineService.update(22, entry);
    }
    @Then("The tasting note is removed from the database") // AT_28
    public void tastingNoteRemoved() {
        assertNull(wineService.getOne(22).getNote());
    }
}
