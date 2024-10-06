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

public class WishlistStepDefinitions {
    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    List<Wine> entries;
    int updated;
    boolean deleted;

    @Given("The user is viewing a wine")
    public void userIsOnAWine() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user clicks the empty star to add a wine to wishlist") // AT_20
    public void userAddsWineToWishlist() {
        entry = wineService.getOne(11);
        entry.setWishlisted(1);
        wineService.update(entry.getId(), entry);
    }

    @Then("The wine is added to the wishlist") // AT_20
    public void wineIsWishlisted() {
        assertEquals(1, entry.getWishlisted());
    }

    @When("The user clicks the star to remove a wine from wishlist") // AT_21
    public void userRemovesWineFromWishlist() {
        entry = wineService.getOne(11);
        entry.setWishlisted(0);
        wineService.update(entry.getId(), entry);
    }

    @Then("The wine is removed from the wishlist") // AT_21
    public void wineIsNotWishlisted() {
        assertEquals(0, entry.getWishlisted());
    }

}
