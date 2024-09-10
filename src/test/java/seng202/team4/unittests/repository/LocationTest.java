package seng202.team4.unittests.repository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.models.Wine;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.repository.LocationDAO;
import seng202.team4.repository.WineDAO;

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
        databaseManager.populateDB();
    }
    @Test
    public void testDelete() {
        int id = 5;
        boolean result = locationDAO.delete(id);
        assertTrue(result);
    }

    @Test
    public void testGetCountries() {
        ArrayList<String> countries = new ArrayList<>();
        countries.add("New Zealand");
        countries.add("Australia");
        countries.add("Spain");
        ArrayList<String> result = locationDAO.getCountries();
        Assertions.assertEquals(countries, result);
    }
}
