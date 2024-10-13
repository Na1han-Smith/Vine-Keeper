package seng202.team4.unittests.services;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.WineryDAO;
import seng202.team4.services.WineService;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for the wine service class.
 */
public class WineServiceTest {
    static WineService wineService;
    static WineryDAO wineryDAO;
    static DatabaseManager databaseManager;

    @BeforeAll
    public static void setup(){
        databaseManager = DatabaseManager.getInstance(true);
        wineryDAO = new WineryDAO();
        wineService = new WineService();
    }

    @BeforeEach
    public void setupTest() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }

    @Test
    public void testGetVintageRange() {
        List<String> target = List.of("2024", "2023", "2022", "2021", "2020", "2019", "2018", "2017");
        List<String> vintageNames = wineService.getVintageRange();
        Assertions.assertEquals(target, vintageNames);
    }

    @Test
    public void testIsDuplicate_NoMatches() {
        Wine newWine = new Wine(100, "Not Real", "Pinot Noir", 2021, 10, "New Zealand",
                "Canterbury", "Tannins", "Tannin sux", null, null, null, null, 0, 0);
        Assertions.assertFalse(wineService.isDuplicate(newWine));
    }

    @Test
    public void testIsDuplicate_IsDuplicate() {
        Wine newWine = new Wine(0, "Plume Pinot Noir", "Pinot Noir", 2017, 16.0, "New Zealand",
                "Marlborough", "Lake Chalice", "Amazing", null, null, null, null, 0, 1);
        Assertions.assertTrue(wineService.isDuplicate(newWine));
    }

    @Test
    public void testIsDuplicate_MatchesNotDuplicate() {
        Wine newWine = new Wine(0, "Plume Pinot", "Pinot Noir", 2017, 16.0, "New Zealand",
                "Marlborough", "Lake Chalice", "Amazing", null, null, null, null, 0, 1);
        Assertions.assertFalse(wineService.isDuplicate(newWine));
    }
}
