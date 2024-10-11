package seng202.team4.cucumber;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.models.Position;
import seng202.team4.models.Winery;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.WineryService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WineryManagingStepDefinitions {

    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    static WineryService wineryService = new WineryService();
    Winery winery;
    boolean operationSuccess;
    Position clickedPosition;

    @Given("The user is on mapping page")
    public void userIsOnMappingPage() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @And("a winery is selected") // AT_19
    public void winerySelected(){
        winery = new Winery("Loveblock", "New Zealand", -41.510303, 173.959181);
    }
    @When("The user clicks delete") // AT_19
    public void userClicksDelete() {
       operationSuccess = wineryService.delete(winery.getName());
    }
    @Then("The winery is deleted") // AT_19
    public void wineryIsDeleted() {
        assertTrue(operationSuccess);
    }

    @When("The user clicks on the map") //AT_20
    public void userClicksMap(){
        clickedPosition = new Position(20.0, 40.0);
    }

    @And("clicks submit")   //AT_20
    public void clickSubmit(){
        winery = new Winery("Morgans Mansion", "Africa", -31.35354, 60.34634);
        wineryService.add(winery);
    }

    @Then("The winery is added to the map") //AT_20
    public void wineryAdded(){
        assertEquals(winery, wineryService.getOne("Morgans Mansion"));
    }


}
