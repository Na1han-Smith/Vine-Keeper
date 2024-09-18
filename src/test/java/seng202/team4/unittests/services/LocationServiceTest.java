package seng202.team4.unittests.services;

import io.cucumber.java.bs.A;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import seng202.team4.services.LocationService;

import java.util.ArrayList;


public class LocationServiceTest {

    private LocationService locationService;

    @BeforeEach void setUp() {
        this.locationService = new LocationService();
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

    @Test void testGetRegions() {
        ArrayList<String> regions = new ArrayList<>();
        regions.add("Margaret River");
        regions.add("Barossa");
        regions.add("Coonawara");
        regions.add("Yarra Valley");
        ArrayList<String> result = locationService.getRegions("Australia");
        Assertions.assertEquals(regions, result);
    }
}
