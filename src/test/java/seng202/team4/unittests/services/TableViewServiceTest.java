package seng202.team4.unittests.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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
    }

    /**
     * Tests validateCountry() method in TableViewService with a valid country.
     * @throws InvalidParameterException if the valid country is not accepted.
     */
    @Test
    public void testValidateCountry_ValidCountry() throws InvalidParameterException {
        ArrayList<String> countries = new ArrayList<>(List.of("New Zealand", "Australia", "USA"));
        //Mock the getCountries method of locationService
        when(mockLocationService.getCountries()).thenReturn(countries);

        Object validCountry = "New Zealand";
        assertEquals(validCountry, tableViewService.validateCountry(validCountry));
    }

    /**
     * Tests validateCountry() method with an invalid country to ensure an InvalidParameterException is thrown.
     */
    @Test
    public void testValidateCountry_InvalidCountry() {
        ArrayList<String> countries = new ArrayList<>(List.of("New Zealand", "Australia", "USA"));
        //Mock the getCountries method of locationService
        when(mockLocationService.getCountries()).thenReturn(countries);

        Object invalidCountry = "Mars";

        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateCountry(invalidCountry));

        assertEquals("Please enter a valid country or select one from the dropdown.", exception.getMessage());
    }

    /**
     * Tests validateCountry() method with a null parameter to ensure no exception is thrown.
     */
    @Test
    public void testValidateCountry_NullCountry() {
        ArrayList<String> countries = new ArrayList<>(List.of("New Zealand", "Australia", "USA"));
        //Mock the getCountries method of locationService
        when(mockLocationService.getCountries()).thenReturn(countries);

        assertNull(tableViewService.validateCountry(null));
    }

    @Test
    public void testValidateCountry_BlankCountry() {
        ArrayList<String> countries = new ArrayList<>(List.of("New Zealand", "Australia", "USA"));
        //Mock the getCountries method of locationService
        when(mockLocationService.getCountries()).thenReturn(countries);

        assertNull(tableViewService.validateCountry(""));
    }

    /**
     * Tests validateRegion() method of TableViewService with a region in the list of existing regions.
     * Asserts the method returns the region it was passed.
     */
    @Test
    public void testValidateRegion_ValidRegion() {
        ArrayList<String> regions = new ArrayList<>((List.of("Auckland", "Wellington", "Canterbury")));
        //Mock the getRegions method of locationService
        when(mockLocationService.getRegions("New Zealand")).thenReturn(regions);

        String validRegion = "Canterbury";
        String country = "New Zealand";
        assertEquals(validRegion, tableViewService.validateRegion(validRegion, country));
    }

    /**
     * Tests validateRegion with an invalid region which is not in the list of regions for New Zealand.
     * Asserts an InvalidParameterException is thrown with the expected error message.
     */
    @Test
    public void testValidateRegion_InvalidRegion() {
        ArrayList<String> regions = new ArrayList<>((List.of("Auckland", "Wellington", "Canterbury")));
        //Mock the getRegions method of locationService
        when(mockLocationService.getRegions("New Zealand")).thenReturn(regions);

        String invalidRegion = "British Columbia";
        String country = "New Zealand";

        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateRegion(invalidRegion, country));

        assertEquals("Please enter a valid region or select one from the dropdown.", exception.getMessage());
    }

    /**
     * Tests that the validateRegion method returns null when given a null or blank region.
     */
    @Test
    public void testValidateRegion_NullRegion() throws InvalidParameterException {
        ArrayList<String> regions = new ArrayList<>((List.of("Auckland", "Wellington", "Canterbury")));
        //Mock the getRegions method of locationService
        when(mockLocationService.getRegions("New Zealand")).thenReturn(regions);

        assertNull(tableViewService.validateRegion(null, "New Zealand"));
    }
    @Test
    public void testValidateRegion_BlankRegion() throws InvalidParameterException {
        ArrayList<String> regions = new ArrayList<>((List.of("Auckland", "Wellington", "Canterbury")));
        //Mock the getRegions method of locationService
        when(mockLocationService.getRegions("New Zealand")).thenReturn(regions);

        assertNull(tableViewService.validateRegion("", "New Zealand"));
    }

    @ParameterizedTest
    @CsvSource({
            "10.0, 20.0",   // Both values are valid
            "5.0, ''",      // One value is empty
            "'', 30.0"      // One value is empty
    })
    public void testValidatePriceRange_ValidPricesReturn2Values(String min, String max) throws InvalidParameterException {
        //Mock getPriceMinMax method of wineService
        ArrayList<Double> minMax = new ArrayList<>((List.of(5.0, 30.0)));
        when(mockWineService.getPriceMinMax()).thenReturn(minMax);

        List<String> validPrices = tableViewService.validatePriceRange(min, max);
        assertEquals(2, validPrices.size(), "Expected two valid prices to be returned");
    }

    /**
     * Tests validatePriceRange method in TableViewService with a valid minimum and maximum price.
     * Asserts that the first string in the returned list equals the min, and the second string is the max.
     */
    @Test
    public void testValidatePriceRange_ValidRange() {
        String min = "10.0";
        String max = "20.0";

        List<String> validPrices = tableViewService.validatePriceRange(min, max);

        assertEquals(min, validPrices.get(0));
        assertEquals(max, validPrices.get(1));
    }

    /**
     * Tests validatePriceRange with an invalid range where the maximum is less than the minimum.
     * Asserts an InvalidParameterException is raised with the expected error message.
     */
    @Test
    public void testValidatePriceRange_MaxLessThanMin() {
        String min = "20.0";
        String max = "10.0";

        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validatePriceRange(min, max));
        assertEquals("Maximum price should be greater than or equal to the minimum price.", exception.getMessage());
    }

    /**
     * Tests validatePriceRange where we are given a minimum and no maximum.
     * Asserts that the first string returned is the minimum, and the second string is the maximum price in database.
     */
    @Test
    public void testValidatePriceRange_OnlyMinPrice() throws InvalidParameterException {
        //Mock getPriceMinMax method of wineService
        ArrayList<Double> minMax = new ArrayList<>((List.of(5.0, 30.0)));
        when(mockWineService.getPriceMinMax()).thenReturn(minMax);

        String min = "10.0";

        List<String> validPrices = tableViewService.validatePriceRange(min, "");
        assertEquals(min, validPrices.getFirst());
    }

    /**
     * Tests validatePriceRange where we are given a maximum and no minimum.
     * Asserts that the first string returned is the minimum in database, and the second string is the maximum.
     */
    @Test
    public void testValidatePriceRange_OnlyMaxPrice() {
        //Mock getPriceMinMax method of wineService
        ArrayList<Double> minMax = new ArrayList<>((List.of(5.0, 30.0)));
        when(mockWineService.getPriceMinMax()).thenReturn(minMax);

        String max = "20.0";

        List<String> validPrices = tableViewService.validatePriceRange("", max);
        assertEquals(max, validPrices.get(1));
    }

    /**
     * Tests validatePriceRange with the min and max both entered as blank strings.
     * Asserts that the returned list, which normally contains a min and max, is empty.
     */
    @Test
    public void testValidatePriceRange_BothPricesBlank() throws InvalidParameterException{
        //Mock getPriceMinMax method of wineService
        ArrayList<Double> minMax = new ArrayList<>((List.of(5.0, 30.0)));
        when(mockWineService.getPriceMinMax()).thenReturn(minMax);

        List<String> validPrices = tableViewService.validatePriceRange("", "");
        assertEquals(0, validPrices.size());
    }


    @ParameterizedTest
    @CsvSource({
            "2005, 2018",   // Both values are valid
            "'', 2018",      // One value is empty
            "2007, ''"      // One value is empty
    })
    public void testValidateYearRange_ValidYearsReturn2Values(String min, String max) throws InvalidParameterException {
        //Mock getOldestYear method of wineService
        int oldestYear = 1999;
        when(mockWineService.getOldestYear()).thenReturn(oldestYear);

        List<String> validYears = tableViewService.validateYearRange(min, max);
        assertEquals(2, validYears.size(), "Expected two valid prices to be returned");
    }

    /**
     * Tests validateYearRange using a valid minimum and maximum year string.
     * Asserts that the first string in the returned list is the minimum, and the second string is the maximum.
     */
    @Test
    public void testValidateYearRange_BothValid() {
        String testMinYear = "2005";
        String testMaxYear = "2018";
        List<String> validYears = tableViewService.validateYearRange(testMinYear, testMaxYear);
        assertEquals(testMinYear, validYears.get(0));
        assertEquals(testMaxYear, validYears.get(1));
    }

    /**
     * Tests validateYearRange, passing in a valid maximum year and an empty string for the minimum year.
     * Asserts the first string in list is the oldest year in the database, and the second string is the maximum year.
     */
    @Test
    public void testValidateYearRange_NoMin() {
        //Mock getOldestYear method of wineService
        int oldestYear = 1999;
        when(mockWineService.getOldestYear()).thenReturn(oldestYear);

        String testMaxYear = "2018";
        List<String> validYearsNoMin = tableViewService.validateYearRange("", testMaxYear);

        assertEquals(testMaxYear, validYearsNoMin.get(1));
    }

    /**
     * Tests validateYearRange, passing in a valid minimum year and an empty string for the maximum year.
     * Asserts the first string in list is the minimum year, and the second string is the current year.
     */
    @Test
    public void testValidateYearRange_NoMax() {
        String testMinYear = "2005";
        List<String> validYearsNoMax = tableViewService.validateYearRange(testMinYear, "");
        assertEquals(testMinYear, validYearsNoMax.get(0));
        assertEquals(Integer.toString(LocalDate.now().getYear()), validYearsNoMax.get(1));
    }

    /**
     * Tests validateYearRange, passing in a range where the given minimum is greater than the current year.
     * Asserts that an InvalidParameterException is thrown with the correct message.
     */
    @Test
    public void testValidateYearRange_MinAfterNow() {
        String invalidMinYear = Integer.toString(LocalDate.now().getYear()+1);
        Throwable exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateYearRange(invalidMinYear, ""));

        int currentYear = LocalDate.now().getYear();
        String exceptionMessage = "Minimum year cannot be greater than the current year: " + currentYear;
        assertTrue(exception.getMessage().contains(exceptionMessage));
    }

    /**
     * Tests validateYearRange, passing in a range where the given minimum is greater than the given maximum.
     * Asserts that an InvalidParameterException is thrown with the correct message.
     */
    @Test
    public void testValidateYearRange_MinAfterMax() {
        String minYear = "2011";
        String maxYear = "2010";
        Throwable exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateYearRange(minYear, maxYear));
        String exceptionMessage = "Maximum year should be greater than or equal to the minimum year.";
        assertTrue(exception.getMessage().contains(exceptionMessage));
    }

    /**
     * Tests validateYearRange, passing blank strings for minimum and maximum year.
     * Asserts that the returned list, which normally contains a min and max, is empty.
     */
    @Test
    public void testValidateYearRange_BothBlank() {
        //Mock getOldestYear method of wineService
        int oldestYear = 1999;
        when(mockWineService.getOldestYear()).thenReturn(oldestYear);

        List<String> validYearsBothBlank = tableViewService.validateYearRange("", "");
        assertEquals(0, validYearsBothBlank.size());
    }

    /**
     * Tests validateVariety with a variety that is in the database.
     * Asserts that the return string is the variety given.
     */
    @Test
    public void testValidateVariety_Valid() {
        //Mock getVarieties method of wineService
        ArrayList<String> varieties = new ArrayList<>(List.of("Pinot Noir", "Riesling", "Chardonnay"));
        when(mockWineService.getVarieties()).thenReturn(varieties);

        String testVariety = "Pinot Noir";
        String returnedResult = tableViewService.validateVariety(testVariety);
        assertEquals(testVariety, returnedResult);
    }

    /**
     * Tests validateVariety with a variety that is not in the database.
     * Asserts that an InvalidParameterException is raised with the expected message.
     */
    @Test
    public void testValidateVariety_Invalid() {
        //Mock getVarieties method of wineService
        ArrayList<String> varieties = new ArrayList<>(List.of("Pinot Noir", "Riesling", "Chardonnay"));
        when(mockWineService.getVarieties()).thenReturn(varieties);

        String invalidVariety = "Sauvignon Blanc";
        Throwable exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateVariety(invalidVariety));
        String exceptionMessage = "Please enter a valid variety or select one from the dropdown.";
        assertTrue(exception.getMessage().contains(exceptionMessage));
    }

}
