package seng202.team4.unittests.repository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.models.Location;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.LocationDAO;
import seng202.team4.services.LocationService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class LocationTest {

    static LocationDAO locationDAO;
    static DatabaseManager databaseManager;
    static LocationService locationService;

    @BeforeAll
    public static void setup(){
        locationDAO = new LocationDAO();
        databaseManager = DatabaseManager.getInstance(true);
        locationService = new LocationService();
    }
    @BeforeEach
    public void setupTest() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }
    @Test
    public void testDelete() {
        int id = 5;
        boolean result = locationDAO.delete(id);
        assertTrue(result);
    }

    @Test
    public void testAdd() {
        Location location = new Location("Spain", "Notexisitng");
        boolean result = locationService.add(location);
        Assertions.assertTrue(result);
    }

    @Test
    public void testUpdateNew() {
        Location location = new Location("Spain", "Notexisitng");
        int newID = locationService.update(14, location);
        Assertions.assertEquals(15, newID);
    }

    @Test
    public void testUpdateNoChange() {
        Location location = new Location("Australia", "Barossa");
        int newID = locationService.update(9, location);
        Assertions.assertEquals(9, newID);
    }

    @Test
    public void testUpdateAlreadyExisting() {
        Location location = new Location("New Zealand", "Nelson");
        int newID = locationService.update(9, location);
        Assertions.assertEquals(6, newID);
    }

    @Test
    public void testGetOne() {
        int id = 1;
        Location location = locationService.getOne(id);
        Assertions.assertTrue(location != null);
    }
    @Test
    public void testGetCountries() {
        ArrayList<String> countries = new ArrayList<>();
        countries.add("New Zealand");
        countries.add("Australia");
        countries.add("Spain");
        ArrayList<String> result = locationService.getCountries();
        Assertions.assertEquals(countries, result);
    }

    @Test
    public void testGetRegions() {
        ArrayList<String> regions = new ArrayList<>();
        regions.add("Margaret River");
        regions.add("Barossa");
        regions.add("Coonawara");
        regions.add("Yarra Valley");
        ArrayList<String> result = locationService.getRegions("Australia");
        Assertions.assertEquals(regions, result);
    }
}
