package seng202.team4.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.WineService;


import static org.junit.jupiter.api.Assertions.assertEquals;

public class FavouritesStepDefinitions {

    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    static WineService wineService = new WineService();
    Wine entry;

    @Given("The user is on viewing a wine to favourite")
    public void userIsOnIndividualWine() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }

    @When("The user clicks the empty heart to add a wine to favourites") // AT_28
    public void userAddsWineToFavourites() {
        entry = wineService.getOne(11);
        entry.setFavourited(1);
        wineService.update(entry.getId(), entry);
    }

    @Then("The wine is added to the favourites") // AT_28
    public void wineIsFavourited() {
        assertEquals(1, entry.getFavourited());
    }

    @When("The user clicks the heart to remove a wine from favourites") // AT_29
    public void userRemovesWineFromFavourites() {
        entry = wineService.getOne(11);
        entry.setFavourited(0);
        wineService.update(entry.getId(), entry);
    }
    @Then("The wine is removed from the favourites") // AT_29
    public void wineIsNotFavourited() {
        assertEquals(0, entry.getFavourited());
    }
}
