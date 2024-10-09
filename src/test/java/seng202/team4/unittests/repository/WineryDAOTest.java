package seng202.team4.unittests.repository;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.models.Winery;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineryDAO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WineryDAOTest {
    static WineryDAO wineryDAO;
    static DatabaseManager databaseManager;

    @BeforeAll
    public static void setup(){
        databaseManager = DatabaseManager.getInstance(true);
        wineryDAO = new WineryDAO();
    }
    @BeforeEach
    public void setupTest() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }

    @Test
    public void testGetBatch_ResultInDB() {
        List<Winery> wineries = List.of(
                new Winery("Forrest Estate", "New Zealand", -41.499073, 173.820777),
                new Winery("Loveblock", "New Zealand", -41.510303, 173.959181),
                new Winery("Bladen", "New Zealand", -41.495824, 173.807989),
                new Winery("Tinpot Hut", "New Zealand", -41.528716, 173.946215),
                new Winery("Lawson's Dry Hills", "New Zealand", -41.528122, 173.971037),
                new Winery("Clearview", "New Zealand", -39.629849, 176.970040)
        );
        List<Winery> result = wineryDAO.getBatch(List.of("New Zealand"));
        for (Winery winery : wineries) {
            assertTrue(result.contains(winery));
        }
    }
    @Test
    public void testGetBatch_NoResultsInDB(){
        List<Winery> result = wineryDAO.getBatch(List.of("Australia"));
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetOne_ValidId(){
        Winery expectedResult = new Winery("Clearview", "New Zealand", -39.629849, 176.970040);
        Winery result = wineryDAO.getOne("Clearview");
        assertEquals(result, expectedResult);
    }
    @Test
    public void testGetOne_InvalidId(){
        Winery expectedResult = new Winery("Not Found", "Not Found", 0d, 0d);
        Winery result = wineryDAO.getOne("Grog House");
        assertEquals(result, expectedResult);
    }

    @Test
    public void testAdd(){
        Winery winery = new Winery("New Winery", "New Zealand", -39.629849, 176.970040);
        assertTrue(wineryDAO.add(winery));
    }

    @Test
    public void testAdd_PrimaryKeyError(){
        Winery winery = new Winery("Clearview", "New Zealand", -39.629849, 176.970040);
        assertFalse(wineryDAO.add(winery));
    }

    @Test
    public void testDelete(){
        Winery winery = new Winery("Clearview", "New Zealand", -39.629849, 176.970040);
        assertTrue(wineryDAO.delete(winery.getName()));
    }

    @Test
    public void testDelete_InvalidKey(){
        assertFalse(wineryDAO.delete("27 Hanrahn steet"));
    }
}
