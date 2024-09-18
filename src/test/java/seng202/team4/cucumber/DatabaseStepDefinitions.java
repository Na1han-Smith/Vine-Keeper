package seng202.team4.cucumber;

import io.cucumber.java.en.*;
import javafx.collections.FXCollections;
import seng202.team4.gui.TableViewController;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;
import seng202.team4.services.WineService;

import java.util.ArrayList;
import java.util.List;

import static java.util.Collections.copy;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DatabaseStepDefinitions {

    static WineDAO wineDAO = new WineDAO();
    static WineService wineService = new WineService();
    static DatabaseManager databaseManager = DatabaseManager.getInstance(true);
    Wine entry;
    List<Wine> entries;
    int updated;
    boolean deleted;

    @Given("The user is on the app with a database")
    public void userIsOnAddEntryPage() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @When("The user opens the table view screen")
    public void userOpensTableView() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "null", "null", "null", "null", "null", "null", "null", "null");
        entries = wineService.getBatch(parameters);
    }
    @Then("A batch of wines is shown")
    public void batchGiven() {
        assertNotNull(entries);
    }

    @When("The user searches with some text in the search bar")
    public void userSearchesForWines() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "Awesome Wines", "null", "null", "null", "null", "null", "null", "null", "null");
        entries = wineService.getBatch(parameters);
    }
    @Then("A list of relevant wines is returned and displayed in the table, or empty if no results")
    public void searchResultsGiven() {
        assertNotNull(entries);
    }
    @When("The user chooses another filter")
    public void userChoosesExtraFilter() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "US", "California", "null", "null", "null", "null", "null", "null");
        entries = wineService.getBatch(parameters);
    }
    @Then("A batch of wines with multiple filters is shown")
    public void batchGivenWithMultipleFilters() {
        assertNotNull(entries);
    }
    @When("The user chooses one filter")
    public void userChoosesFirstFilter() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "US", "null", "null", "null", "null", "null", "null", "null");
        entries = wineService.getBatch(parameters);
    }
    @Then("A batch of wines with one filter is shown")
    public void batchGivenWithOneFilter() {
        assertNotNull(entries);
    }
    @When("The user sorts by from no previous sorting")
    public void userChoosesFirstSorting() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "null", "null", "null", "null", "null", "null", "null", "Variety");
        entries = wineService.getBatch(parameters);
    }
    @Then("The batch is sorted")
    public void batchGivenWithFirstSorting() {
        assertNotNull(entries);
    }
    @When("The user sorts by after having already sorted")
    public void userChoosesAnotherSortBy() {
        //[batchNo, searchBar, country, region, variety, yearMin, yearMax, priceMin, priceMax, sortBy]
        List<String> parameters = List.of("0", "null", "null", "null", "null", "null", "null", "null", "null", "Variety");
        entries = wineService.getBatch(parameters);
        List<String> parameters2 = List.of("0", "null", "null", "null", "null", "null", "null", "null", "null", "Countries");
        entries = wineService.getBatch(parameters2);
    }
    @Then("The batch is resorted")
    public void batchGivenResorted() {
        assertNotNull(entries);
    }

    @When("The user clicks the submit button")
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

    @Then("The new wine is added to the database")
    public void newWineIsAdded() {
        boolean match = false;
        match = entry.equals(wineService.getOne(50));
        assertTrue(match);
    }

    @When("The user clicks the update button")
    public void userClicksTheUpdateEntryButton() {
        entry = wineDAO.getOne(33);
        entry.setName("Updated Name");
        entry.setWinery("Updated Winery");
        entry.setPrice(35);
        updated = wineService.update(33, entry);
    }

    @Then("The wine is updated in the database")
    public void wineIsUpdated() {
        assertNotNull(wineService.getOne(33));
        assertEquals(0, updated);
    }

    @When("The user clicks the confirm delete button")
    public void userDeletesAWine() {
        deleted = wineService.delete(10);
    }

    @Then("The wine is deleted from the database")
    public void wineIsDeleted() {
        assertTrue(deleted);
        assertNull(wineService.getOne(10));
    }

    @When("The user clicks the empty star to add a wine to wishlist")
    public void userAddsWineToWishlist() {
        entry = wineService.getOne(11);
        entry.setWishlisted(1);
        wineService.update(entry.getId(), entry);
    }

    @Then("The wine is added to the wishlist")
    public void wineIsWishlisted() {
        assertEquals(1, entry.getWishlisted());
    }

    @When("The user clicks the empty heart to add a wine to favourites")
    public void userAddsWineToFavourites() {
        entry = wineService.getOne(11);
        entry.setFavourited(1);
        wineService.update(entry.getId(), entry);
    }

    @Then("The wine is added to the favourites")
    public void wineIsFavourited() {
        assertEquals(1, entry.getFavourited());
    }

    @When("The user clicks the star to remove a wine from wishlist")
    public void userRemovesWineFromWishlist() {
        entry = wineService.getOne(11);
        entry.setWishlisted(0);
        wineService.update(entry.getId(), entry);
    }

    @Then("The wine is removed from the wishlist")
    public void wineIsNotWishlisted() {
        assertEquals(0, entry.getWishlisted());
    }

    @When("The user clicks the heart to remove a wine from favourites")
    public void userRemovesWineFromFavourites() {
        entry = wineService.getOne(11);
        entry.setFavourited(0);
        wineService.update(entry.getId(), entry);
    }

    @Then("The wine is removed from the favourites")
    public void wineIsNotFavourited() {
        assertEquals(0, entry.getFavourited());
    }

    @When("The user clicks once on a wine in the tasting notes page")
    public void userClicksOnTastingNote() {
        entry = wineService.getOne(25);
        entry.setNote("Success");
        wineService.update(25, entry);
    }
    @Then("The tasting note is displayed for that wine")
    public void tastingNoteDisplayed() {
        assertEquals("Success", wineService.getOne(25).getNote());
    }

    @When("The user attempts to delete a tasting note from a wine")
    public void userDeletesATastingNote() {
        entry = wineService.getOne(22);
        entry.setNote(null);
        wineService.update(22, entry);
    }
    @Then("The tasting note is removed from the database")
    public void tastingNoteRemoved() {
        assertNull(wineService.getOne(22).getNote());
    }

}