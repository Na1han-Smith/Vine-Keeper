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
        databaseManager = DatabaseManager.getInstance(true);
        wineDAO = new WineDAO();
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
        int id = 14;
        boolean result = wineDAO.delete(id);
        int id2 = 45;
        boolean result2 = wineDAO.delete(id2);
        Assertions.assertTrue(result && result2);
    }

    @Test
    public void testUpdate() {

        // Retrieve an existing wine entry
        Wine originalWine = wineDAO.getOne(0);

        // Update the wine entry name and note
        originalWine.setName("Updated Name");
        originalWine.setNote("Updated Note");
        int updateResult = wineDAO.update(0, originalWine);

        // Retrieve the updated wine entry
        Wine updatedWine = wineDAO.getOne(0);
        assertEquals(originalWine, updatedWine);
    }

    @Test
    public void testUpdateToRemoveTastingNote() {
        Wine originalWine = wineDAO.getOne(0);

        // Update the wine entry name and note
        originalWine.setNote(null);
        int updateResult = wineDAO.update(0, originalWine);

        // Retrieve the updated wine entry
        Wine updatedWine = wineDAO.getOne(0);
        assertEquals(originalWine, updatedWine);
    }

    @Test
    public void testGetBatchNoFilters() {
        List<String> parameters = new ArrayList<>(Arrays.asList(
                null, null, null, null, null, null, null, null));
        Assertions.assertEquals(50, wineDAO.getBatch(parameters).size());
    }

    @Test
    public void testGetBatchAllFilters() {
        List<String> parameters = new ArrayList<>(Arrays.asList(
                "Giesen Group Sauvignon Blanc", "New Zealand", "Marlborough", "Sauvignon Blanc", "2021", "2021", "24", "24"));
        Assertions.assertEquals(1, wineDAO.getBatch(parameters).size());
    }

    @Test
    public void testGetSearchWords() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        List<String> parameters = new ArrayList<>(Arrays.asList(
                "Giesen Group  Sauvignon Blanc", null, null, null, null, null, null, null, null));
        List<String> expected = new ArrayList<>(Arrays.asList("Giesen", "Group", "Sauvignon", "Blanc"));

        Method method = wineDAO.getClass().getDeclaredMethod("getSearchWords", List.class);
        method.setAccessible(true);  // Make the method accessible

        // Invoke the private method and get the result
        @SuppressWarnings("unchecked")
        List<String> result = (List<String>) method.invoke(wineDAO, parameters);

        Assertions.assertEquals(expected, result);
    }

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


    @Test
    public void testNumWinesFromRegion() {
        String region = "Wairarapa";
        int wineries = wineDAO.getNumWinesFromRegion(region);
        assertEquals(5, wineries);
    }

    @Test
    public void testGetGraphBatchNoFilters() {
        List<String> axisFields = Arrays.asList("Country", "Score");
        List<String> parameters = new ArrayList<>(Arrays.asList(
                null, null, null, null, null, null, null, null));
        Assertions.assertEquals(3, wineDAO.getGraphBatch(parameters, axisFields).size());
    }

    @Test
    public void testGetBatchAvgAllFilters() {
        List<String> axisFields = Arrays.asList("Country", "Score");
        List<String> parameters = new ArrayList<>(Arrays.asList(
                "Giesen Group Sauvignon Blanc", "New Zealand", "Marlborough", "Sauvignon Blanc", "2021", "2021", "24", "24"));
        Assertions.assertEquals(1, wineDAO.getGraphBatch(parameters, axisFields).size());
    }

    @Test
    public void testGetVarietyAttributes() {
        List<String> varieties = wineDAO.getUniqueAttributes("Variety");
        Assertions.assertEquals(7, varieties.size());
    }

    @Test
    public void testGetPriceAttributes() {
        List<String> varieties = wineDAO.getUniqueAttributes("Price");
        Assertions.assertEquals(15, varieties.size());
    }
}