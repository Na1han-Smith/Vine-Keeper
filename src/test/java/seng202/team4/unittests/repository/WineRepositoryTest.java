package seng202.team4.unittests.repository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class WineRepositoryTest {
     static WineDAO wineDAO;
     static DatabaseManager databaseManager;
    @BeforeAll
    public static void setup(){
        wineDAO = new WineDAO();
        databaseManager = DatabaseManager.getInstance(true);
    }
    @BeforeEach
    public void setupTest() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }

    @Test
    public void testAdd() {
        List<String> awards = new ArrayList<>();
        awards.add("Nelson Wine Award");
        List<String> tasters = new ArrayList<>();
        tasters.add("Sam Kim");
        List<Integer> scores = new ArrayList<>();
        scores.add(4);
        Wine entry = new Wine(99, "Pinot Noir", "Pinot Noir", 2023, 14.99, "New Zealand", "Nelson", "Seifried", "The palate is smooth, supple and gentle with restrained berry fruits and gentle savoury oak spice notes, leaving a long generous finish on the palate.",awards, scores, tasters, "Good wine", 0, 0);
        Assertions.assertTrue(wineDAO.add(entry));
    }

    @Test
    public void testAddMultipleScores() {
        List<String> awards = new ArrayList<>();
        awards.add("Nelson Wine Award");
        awards.add("People's Choice Award");
        List<String> tasters = new ArrayList<>();
        tasters.add("Sam Kim");
        tasters.add("Jake Wilkinson");
        List<Integer> scores = new ArrayList<>();
        scores.add(87);
        scores.add(94);
        Wine entry = new Wine(99, "Pinot Noir", "Pinot Noir", 2023, 14.99, "New Zealand", "Nelson", "Seifried", "The palate is smooth, supple and gentle with restrained berry fruits and gentle savoury oak spice notes, leaving a long generous finish on the palate.",awards, scores, tasters, "Good wine", 0, 0);
        Assertions.assertTrue(wineDAO.add(entry));
    }

    @Test
    public void testAddNewLocation() {
        List<String> awards = new ArrayList<>();
        awards.add("Nelson Wine Award");
        List<String> tasters = new ArrayList<>();
        tasters.add("Sam Kim");
        List<Integer> scores = new ArrayList<>();
        scores.add(4);
        Wine entry = new Wine(99, "Pinot Noir", "Pinot Noir", 2023, 14.99, "Australia", "Sydney", "Seifried", "The palate is smooth, supple and gentle with restrained berry fruits and gentle savoury oak spice notes, leaving a long generous finish on the palate.",awards, scores, tasters, "Good wine", 0, 0);
        Assertions.assertTrue(wineDAO.add(entry));
    }
    @Test
    public void testGetOne() {
        Wine wine = wineDAO.getOne(0);
        Assertions.assertNotNull(wine);
    }
    @Test
    public void testGetOneInvalidID() {
        Wine wine = wineDAO.getOne(100);
        Assertions.assertNull(wine);
    }
    @Test
    public void testDelete() {
        int id = 15;
        boolean result = wineDAO.delete(id);
        Assertions.assertTrue(result);
    }

    @Test
    public void testUpdate() {

        // Retrieve an existing wine entry
        Wine originalWine = wineDAO.getOne(4);
        assertNotNull(originalWine, "The wine should exist before the update.");

        // Update the wine entry
        originalWine.setName("Updated Name");
        int updateResult = wineDAO.update(4, originalWine);
        assertEquals(0, updateResult, "Update method should return 0 for success.");

        // Retrieve the updated wine entry
        Wine updatedWine = wineDAO.getOne(4);
        assertNotNull(updatedWine, "The updated wine should not be null.");
    }

    /**
     * Tests if the getBatch() method works correctly when given basic search parameters
     */
    @Test
    public void testGetBatch() {
        List<String> parameters = new ArrayList<>(Arrays.asList(
                null, "Giesen Group Sauvignon Blanc", null, null, null, null, null, null, null, null, null));
        Assertions.assertEquals(2, wineDAO.getBatch(parameters).size());
    }

    /**
     * Tests getSearchWords() function using reflection to ensure it parses the search bar string correctly, delimiting by whitespace.
     */
    @Test
    public void testGetSearchWords() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        List<String> parameters = new ArrayList<>(Arrays.asList(
                null, "Giesen Group  Sauvignon Blanc", null, null, null, null, null, null, null, null, null));
        List<String> expected = new ArrayList<>(Arrays.asList("Giesen", "Group", "Sauvignon", "Blanc"));

        Method method = wineDAO.getClass().getDeclaredMethod("getSearchWords", List.class);
        method.setAccessible(true);  // Make the method accessible

        // Invoke the private method and get the result
        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) method.invoke(wineDAO, parameters);

        Assertions.assertEquals(expected, result);
    }

//    /**
//     * Tests getSearchWords() function to ensure it parses the search bar string correctly, delimiting by whitespace.
//     */
//    @Test
//    public void testGetBatchFilters() {
//        List<String> parameters = new ArrayList<>(Arrays.asList(
//                null, "Giesen Group  Sauvignon Blanc", "New Zealand", null, null, "2021", "2021", null, "16", null));
//        List<String> expected = new ArrayList<>(Arrays.asList("Giesen", "Group", "Sauvignon", "Blanc"));
//        List<Wine> expectedWines;
//        Assertions.assertEquals(expected, wineDAO.getSearchWords(parameters));
//        // 4 expected. LocID < 8, Price < 16
//    }

    @Test
    public void testFavourites() {
        List<Wine> favourites = wineDAO.getFaveWish("Favourites");
        assertEquals(9, favourites.size());
    }

    @Test
    public void testWishlist() {
        List<Wine> wishlist = wineDAO.getFaveWish("Wishlist");
        assertEquals(9, wishlist.size());
    }

    @Test
    public void testGetNotes() {
        List<Wine> notedWines = wineDAO.getNotedWines();
        assertEquals(9, notedWines.size());
    }
    @Test
    public void testGetLastID() {
        int lastID = wineDAO.getLastID();
        assertEquals(49, lastID);
    }
}