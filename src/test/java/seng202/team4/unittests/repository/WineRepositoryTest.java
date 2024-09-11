package seng202.team4.unittests.repository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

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
        databaseManager.populateDB();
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

//    @Test
//    public void testUpdate() {
//        // Create a new Wine entry and add it to the database
//        List<String> awards = new ArrayList<>();
//        List<String> taster = new ArrayList<>();
//        awards.add("Nelson Wine Award");
//        taster.add("Sam Kim");
//        Wine entry = new Wine(3, "Seifried Pinot Noir", "Pinot Noir", 2023, 14.99, "New Zealand", "Nelson", "Seifried",
//                "The palate is smooth, supple and gentle with restrained berry fruits and gentle savoury oak spice notes, leaving a long generous finish on the palate.",
//                awards, List.of(94), taster, "Great wine", 1, 1);
//        assertTrue(wineDAO.add(entry));
//
//        // Update some fields of the wine entry
//        Wine updatedEntry = new Wine(3, "Seifried Pinot Noir Updated", "Pinot Noir", 2024, 15.99, "New Zealand", "Nelson", "Seifried",
//                "Updated description for the wine.",
//                awards, List.of(95), taster, "Updated note", 1, 1);
//        assertTrue(wineDAO.update(0, updatedEntry));
//
//        // Retrieve the updated entry and verify the changes
//        Wine retrievedWine = wineDAO.getOne(0);
//        assertTrue(retrievedWine != null);
//        assertTrue(retrievedWine.getName().equals("Seifried Pinot Noir Updated"));
//        assertTrue(retrievedWine.getVintage() == 2024);
//        assertTrue(retrievedWine.getPrice() == 15.99);
//        assertTrue(retrievedWine.getDescription().equals("Updated description for the wine."));
//    }
}