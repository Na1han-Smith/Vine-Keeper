package seng202.team4.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.WineService;
import static org.junit.Assert.assertNull;

public class TastingNotesManipulationStepDefinitions {

    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    static WineService wineService = new WineService();

    Wine entry;

    @Given("The user is on a tasting note")
    public void userIsOnATastingNote() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user attempts to delete a tasting note from a wine") // AT_35
    public void userDeletesATastingNote() {
        entry = wineService.getOne(22);
        entry.setNote(null);
        wineService.update(22, entry);
    }
    @Then("The tasting note is removed from the database") // AT_35
    public void tastingNoteRemoved() {
        assertNull(wineService.getOne(22).getNote());
    }
}
