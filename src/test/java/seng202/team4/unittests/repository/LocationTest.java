package seng202.team4.unittests.repository;

import io.cucumber.java.bs.A;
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

    @BeforeAll
    public static void setup(){
        locationDAO = new LocationDAO();
        databaseManager = DatabaseManager.getInstance(true);
    }
    @BeforeEach
    public void setupTest() {
        databaseManager.resetDB();
        databaseManager.populateDB("/sql/populateTests.sql");
    }

    @Test
    public void testGetOne() {
        int id = 0;
        Location location = locationDAO.getOne(id);
        Location target = new Location("New Zealand", "Marlborough");
        Assertions.assertEquals(location, target);
    }
    @Test
    public void testDelete() {
        int id = 5;
        boolean result = locationDAO.delete(id);
        Assertions.assertTrue(result);
    }

    @Test
    public void testAdd() {
        Location location = new Location("Spain", "Notexisitng");
        boolean result = locationDAO.add(location);
        Assertions.assertTrue(result);
        Assertions.assertEquals(location, locationDAO.getOne(15));
    }

    @Test
    public void testUpdateNew() {
        Location location = new Location("Spain", "Notexisitng");
        int newID = locationDAO.update(14, location);
        Assertions.assertEquals(15, newID);
        Assertions.assertEquals(location, locationDAO.getOne(newID));
    }

    @Test
    public void testUpdateNoChange() {
        Location location = new Location("Australia", "Barossa");
        int newID = locationDAO.update(9, location);
        Assertions.assertEquals(9, newID);
        Assertions.assertEquals(location, locationDAO.getOne(newID));
    }

    @Test
    public void testUpdateAlreadyExisting() {
        Location location = new Location("New Zealand", "Nelson");
        int newID = locationDAO.update(9, location);
        Assertions.assertEquals(6, newID);
        Assertions.assertEquals(location, locationDAO.getOne(newID));
    }

    @Test
    public void testGetCountries() {
        ArrayList<String> params = new ArrayList<>();
        params.add("Country");
        ArrayList<Location> countries = new ArrayList<>();
        Location nz = new Location("New Zealand", "Filler");
        Location aus = new Location("Australia", "Filler");
        Location spain = new Location("Spain", "Filler");
        countries.add(nz);
        countries.add(aus);
        countries.add(spain);
        List<Location> result = locationDAO.getBatch(params);
        Assertions.assertEquals(countries, result);
    }

    @Test
    public void testGetRegions() {
        List<String> params = new ArrayList<>();
        params.add("Region");
        params.add("Australia");
        ArrayList<Location> regions = new ArrayList<>();
        Location mag = new Location("Australia", "Margaret River");
        Location bar = new Location("Australia", "Barossa");
        Location con = new Location("Australia", "Coonawara");
        Location yar = new Location("Australia", "Yarra Valley");
        regions.add(mag);
        regions.add(bar);
        regions.add(con);
        regions.add(yar);
        List<Location> result = locationDAO.getBatch(params);
        Assertions.assertEquals(regions, result);
    }
}
