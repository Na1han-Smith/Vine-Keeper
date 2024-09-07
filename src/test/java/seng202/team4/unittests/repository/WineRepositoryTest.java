package seng202.team4.unittests.repository;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineDAO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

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

//    @Test
//    public void testAdd() {
//        List<String> awards = new ArrayList<>();
//        awards.add("Nelson Wine Award");
//        List<String> taster = new ArrayList<>();
//        taster.add("Sam Kim");
//        Wine entry = new Wine("Seifried Pinot Noir", "Pinot Noir", 2023, 14.99, "New Zealand", "Nelson", "Seifried", "The palate is smooth, supple and gentle with restrained berry fruits and gentle savoury oak spice notes, leaving a long generous finish on the palate.",awards, List.of(94), taster, null);
//        assertTrue(wineDAO.add(entry));
//    }
    @Test
    public void testGetOne() {
        Wine wine = wineDAO.getOne(0);
        assertTrue(wine != null);
    }
    @Test
    public void testGetOneInvalidID() {
        Wine wine = wineDAO.getOne(100);
        assertNull(wine);
    }
    @Test
    public void testDelete() {
        int id = 15;
        boolean result = wineDAO.delete(id);
        assertTrue(result);
    }
}
