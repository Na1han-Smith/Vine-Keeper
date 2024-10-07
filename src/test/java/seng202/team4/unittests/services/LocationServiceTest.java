package seng202.team4.unittests.services;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.repository.DatabaseManager;
import seng202.team4.services.LocationService;

import java.util.ArrayList;
import java.util.List;


public class LocationServiceTest {

    private LocationService locationService;

    @BeforeEach void setUp() {
        DatabaseManager databaseManager =  DatabaseManager.getInstance(true);
        this.locationService = new LocationService();
    }

    @Test
    public void testGetCountries() {
        ArrayList<String> countries = new ArrayList<>(List.of("New Zealand", "Australia", "Spain"));
        ArrayList<String> result = locationService.getCountries();
        Assertions.assertEquals(countries, result);
    }

    @Test void testGetRegions() {
        ArrayList<String> regions = new ArrayList<>(List.of("Margaret River", "Barossa", "Coonawara", "Yarra Valley"));
        ArrayList<String> result = locationService.getRegions("Australia");
        Assertions.assertEquals(regions, result);
    }
}
