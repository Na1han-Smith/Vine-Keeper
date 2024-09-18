package seng202.team4.unittests.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.services.LocationService;
import seng202.team4.services.TableViewService;
import seng202.team4.services.WineService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the TableViewService class.
 * Tests methods within TableViewService by using mocks of LocationService and WineService, which are
 * passed in using dependency injection.
 */
public class TableViewServiceTest {
    private TableViewService tableViewService;
    private LocationService mockLocationService;
    private WineService mockWineService;

    /**
     * Provides setup for each unit test.
     * Mocks LocationService and WineServices and passes these into tableViewService via dependency injection.
     * Mocks methods within these services.
     */
    @BeforeEach
    public void setUp() {
        // Mock the LocationService
        mockLocationService = Mockito.mock(LocationService.class);
        mockWineService = Mockito.mock(WineService.class);

        // Use dependency injection to pass the mock into TableViewService
        tableViewService = new TableViewService(mockLocationService, mockWineService);

        ArrayList<String> countries = new ArrayList<>(List.of("New Zealand", "Australia", "USA"));
        //Mock the getCountries method of locationService
        when(mockLocationService.getCountries()).thenReturn(countries);
        ArrayList<String> regions = new ArrayList<>((List.of("Auckland", "Wellington", "Canterbury")));
        //Mock the getRegions method of locationService
        when(mockLocationService.getRegions("New Zealand")).thenReturn(regions);
        //Mock getPriceMinMax method of wineService
        ArrayList<Double> minMax = new ArrayList<>((List.of(5.0, 30.0)));
        when(mockWineService.getPriceMinMax()).thenReturn(minMax);
        //Mock getOldestYear method of wineService
        int oldestYear = 1999;
        when(mockWineService.getOldestYear()).thenReturn(oldestYear);
        //Mock getVarieties method of wineService
        ArrayList<String> varieties = new ArrayList<>(List.of("Pinot Noir", "Riesling", "Chardonnay"));
        when(mockWineService.getVarieties()).thenReturn(varieties);
    }

    /**
     * Tests validateCountry() method in TableViewService with a valid country.
     * @throws InvalidParameterException if the valid country is not accepted.
     */
    @Test
    public void testValidateCountry_ValidCountry() throws InvalidParameterException {
        Object validCountry = "New Zealand";
        assertDoesNotThrow(() -> {
            assertEquals(validCountry, tableViewService.validateCountry(validCountry));
        });
    }

    /**
     * Tests validateCountry() method with an invalid country to ensure an InvalidParameterException is thrown.
     */
    @Test
    public void testValidateCountry_InvalidCountry() {
        Object invalidCountry = "Mars";

        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateCountry(invalidCountry));

        assertEquals("Please enter a valid country or select one from the dropdown.", exception.getMessage());
    }

    /**
     * Tests validateCountry() method with a null parameter to ensure no exception is thrown.
     */
    @Test
    public void testValidateCountry_NullOrBlankCountry() {
        assertDoesNotThrow(() -> {
            assertNull(tableViewService.validateCountry(null));
        });

        assertDoesNotThrow(() -> {
            assertNull(tableViewService.validateCountry(""));
        });
    }

    /**
     * Tests validateRegion() method of TableViewService with a region in the list of existing regions.
     * Asserts the method returns the region it was passed.
     */
    @Test
    public void testValidateRegion_ValidRegion() {
        String validRegion = "Canterbury";
        String country = "New Zealand";
        assertDoesNotThrow(() -> {
            assertEquals(validRegion, tableViewService.validateRegion(validRegion, country));
        });
    }

    @Test
    public void testValidateRegion_InvalidRegion() {
        String invalidRegion = "British Columbia";
        String country = "New Zealand";

        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateRegion(invalidRegion, country));

        assertEquals("Please enter a valid region or select one from the dropdown.", exception.getMessage());
    }

    @Test
    public void testValidateRegion_NullOrBlankRegion() throws InvalidParameterException {
        assertDoesNotThrow(() -> {
            assertNull(tableViewService.validateRegion(null, "New Zealand"));
        });

        assertDoesNotThrow(() -> {
            assertNull(tableViewService.validateRegion("", "New Zealand"));
        });
    }

    @Test
    public void testValidatePriceRange_ValidRange() {
        String min = "10.0";
        String max = "20.0";

        List<String> validPrices = tableViewService.validatePriceRange(min, max);

        assertEquals(2, validPrices.size());
        assertEquals(min, validPrices.get(0));
        assertEquals(max, validPrices.get(1));
    }

    @Test
    public void testValidatePriceRange_MaxLessThanMin() {
        String min = "20.0";
        String max = "10.0";

        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validatePriceRange(min, max));

        assertEquals("Maximum price should be greater than or equal to the minimum price.", exception.getMessage());
    }

    @Test
    public void testValidatePriceRange_OnlyMinPrice() {
        String min = "10.0";

        assertDoesNotThrow(() -> {
            List<String> validPrices = tableViewService.validatePriceRange(min, "");

            assertEquals(2, validPrices.size());
            assertEquals(min, validPrices.get(0));
            assertEquals(mockWineService.getPriceMinMax().getLast().toString(), validPrices.get(1));
        });
    }


    @Test
    public void testValidatePriceRange_OnlyMaxPrice() {
        String max = "20.0";

        assertDoesNotThrow(() -> {
            List<String> validPrices = tableViewService.validatePriceRange("", max);

            assertEquals(2, validPrices.size());
            assertEquals(mockWineService.getPriceMinMax().getFirst().toString(), validPrices.get(0));
            assertEquals(max, validPrices.get(1));
        });
    }


    @Test
    public void testValidatePriceRange_BothPricesBlank() {
        assertDoesNotThrow(() -> {
            List<String> validPrices = tableViewService.validatePriceRange("", "");

            assertEquals(0, validPrices.size());
        });
    }

    @Test
    public void testValidateYearRange_BothValid() {
        String testMinYear = "2005";
        String testMaxYear = "2018";
        assertDoesNotThrow(() -> {
            List<String> validYears = tableViewService.validateYearRange(testMinYear, testMaxYear);
            assertEquals(testMinYear, validYears.get(0));
            assertEquals(testMaxYear, validYears.get(1));
        });
    }

    @Test
    public void testValidateYearRange_NoMin() {
        String testMinYear = "2005";
        String testMaxYear = "2018";
        assertDoesNotThrow(() -> {
            List<String> validYearsNoMin = tableViewService.validateYearRange("", testMaxYear);
            String oldestYear = "1999";
            assertEquals(oldestYear, validYearsNoMin.get(0));
            assertEquals(testMaxYear, validYearsNoMin.get(1));
        });
    }

    @Test
    public void testValidateYearRange_NoMax() {
        String testMinYear = "2005";
        assertDoesNotThrow(() -> {
            List<String> validYearsNoMax = tableViewService.validateYearRange(testMinYear, "");
            assertEquals(testMinYear, validYearsNoMax.get(0));
            assertEquals(Integer.toString(LocalDate.now().getYear()), validYearsNoMax.get(1));
        });
    }

    @Test
    public void testValidateYearRange_MinAfterNow() {
        String invalidMinYear = Integer.toString(LocalDate.now().getYear()+1);
        Throwable exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateYearRange(invalidMinYear, ""));
        Integer currentYear = LocalDate.now().getYear();
        String exceptionMessage = "Minimum year cannot be greater than the current year: " + currentYear;
        assertTrue(exception.getMessage().contains(exceptionMessage));
    }

    @Test
    public void testValidateYearRange_MinAfterMax() {
        String minYear = "2011";
        String maxYear = "2010";
        Throwable exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateYearRange(minYear, maxYear));
        String exceptionMessage = "Maximum year should be greater than or equal to the minimum year.";
        assertTrue(exception.getMessage().contains(exceptionMessage));
    }

    @Test
    public void testValidateYearRange_BothBlank() {
        String testMinYear = "2005";
        String testMaxYear = "2018";
        assertDoesNotThrow(() -> {
            List<String> validYearsBothBlank = tableViewService.validateYearRange("", "");
            assertEquals(0, validYearsBothBlank.size());
        });
    }

    @Test
    public void testValidateVariety_Valid() {
        assertDoesNotThrow(() -> {
            String testVariety = "Pinot Noir";
            String returnedResult = tableViewService.validateVariety(testVariety);
            assertEquals(testVariety, returnedResult);
        });
    }

    @Test
    public void testValidateVariety_Invalid() {
        String invalidVariety = "Sauvignon Blanc";
        Throwable exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateVariety(invalidVariety));
        String exceptionMessage = "Please enter a valid variety or select one from the dropdown.";
        assertTrue(exception.getMessage().contains(exceptionMessage));
    }

}
