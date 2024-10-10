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
    private int currentYear;


    @BeforeEach
    public void setUp() {
        // Mock the LocationService
        mockLocationService = Mockito.mock(LocationService.class);
        mockWineService = Mockito.mock(WineService.class);

        // Use dependency injection to pass the mock into TableViewService
        tableViewService = new TableViewService(mockLocationService, mockWineService);

        currentYear = LocalDate.now().getYear();
    }


    @Test
    public void testValidateCountry_ValidCountry() throws InvalidParameterException {
        ArrayList<String> countries = new ArrayList<>(List.of("New Zealand", "Australia", "USA"));
        //Mock the getCountries method of locationService
        when(mockLocationService.getCountries()).thenReturn(countries);

        Object validCountry = "New Zealand";
        assertEquals(validCountry, tableViewService.validateCountry(validCountry));
    }


    @Test
    public void testValidateCountry_InvalidCountry() {
        ArrayList<String> countries = new ArrayList<>(List.of("New Zealand", "Australia", "USA"));
        //Mock the getCountries method of locationService
        when(mockLocationService.getCountries()).thenReturn(countries);

        Object invalidCountry = "Mars";

        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateCountry(invalidCountry));

        assertEquals("Please enter a valid country or select one from the dropdown.", exception.getMessage());
    }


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


    @Test
    public void testValidateRegion_ValidRegion() {
        ArrayList<String> regions = new ArrayList<>((List.of("Auckland", "Wellington", "Canterbury")));
        //Mock the getRegions method of locationService
        when(mockLocationService.getRegions("New Zealand")).thenReturn(regions);

        String validRegion = "Canterbury";
        String country = "New Zealand";
        assertEquals(validRegion, tableViewService.validateRegion(validRegion, country));
    }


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


    @Test
    public void testValidatePriceRange_ValidRange() {
        String min = "10.0";
        String max = "20.0";

        List<String> validPrices = tableViewService.validatePriceRange(min, max);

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
    public void testValidatePriceRange_OnlyMinPrice() throws InvalidParameterException {
        //Mock getPriceMinMax method of wineService
        ArrayList<Double> minMax = new ArrayList<>((List.of(5.0, 30.0)));
        when(mockWineService.getPriceMinMax()).thenReturn(minMax);

        String min = "10.0";

        List<String> validPrices = tableViewService.validatePriceRange(min, "");
        assertEquals(min, validPrices.getFirst());
    }


    @Test
    public void testValidatePriceRange_OnlyMaxPrice() {
        //Mock getPriceMinMax method of wineService
        ArrayList<Double> minMax = new ArrayList<>((List.of(5.0, 30.0)));
        when(mockWineService.getPriceMinMax()).thenReturn(minMax);

        String max = "20.0";

        List<String> validPrices = tableViewService.validatePriceRange("", max);
        assertEquals(max, validPrices.get(1));
    }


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
            "'', 2018",      // Min value is empty
            "2007, ''"      // Max value is empty
    })
    public void testValidateYearRange_ValidYearsReturn2Values(String min, String max) throws InvalidParameterException {
        //Mock getOldestYear method of wineService
        int oldestYear = 1999;
        when(mockWineService.getOldestYear()).thenReturn(oldestYear);

        List<String> validYears = tableViewService.validateYearRange(min, max);
        assertEquals(2, validYears.size(), "Expected two valid prices to be returned");
    }


    @Test
    public void testValidateYearRange_BothValid() {
        String testMinYear = "2005";
        String testMaxYear = "2018";
        List<String> validYears = tableViewService.validateYearRange(testMinYear, testMaxYear);
        assertEquals(testMinYear, validYears.get(0));
        assertEquals(testMaxYear, validYears.get(1));
    }

    @Test
    public void testValidateYearRange_MinGreaterThanCurrent() {
        String testMinYear = "2023";
        String testMaxYear = "2030";
        Throwable exception = assertThrows(InvalidParameterException.class, () ->
                tableViewService.validateYearRange(testMinYear, testMaxYear));

        String exceptionMessage = "Years cannot be greater than the current year: " + currentYear;
        assertTrue(exception.getMessage().contains(exceptionMessage));
    }

    @Test
    public void testValidateYearRange_MaxAndMinGreaterThanCurrent() {
        String testMinYear = "2025";
        String testMaxYear = "2030";
        Throwable exception = assertThrows(InvalidParameterException.class, () ->
                tableViewService.validateYearRange(testMinYear, testMaxYear));

        String exceptionMessage = "Years cannot be greater than the current year: " + currentYear;
        assertTrue(exception.getMessage().contains(exceptionMessage));
    }


    @Test
    public void testValidateYearRange_BlankMinValidMax() {
        //Mock getOldestYear method of wineService
        when(mockWineService.getOldestYear()).thenReturn(1999);

        String testMaxYear = "2018";
        List<String> validYearsNoMin = tableViewService.validateYearRange("", testMaxYear);

        assertEquals(testMaxYear, validYearsNoMin.get(1));
    }

    @Test
    public void testValidateYearRange_NullMinValidMax() {
        //Mock getOldestYear method of wineService
        when(mockWineService.getOldestYear()).thenReturn(1999);

        String testMaxYear = "2018";
        List<String> validYearsNoMin = tableViewService.validateYearRange(null, testMaxYear);

        assertEquals(testMaxYear, validYearsNoMin.get(1));
    }

    @Test
    public void testValidateYearRange_NoMinInvalidMax() {
        //Mock getOldestYear method of wineService
        when(mockWineService.getOldestYear()).thenReturn(1999);

        String testMaxYear = "2030";
        Throwable exception = assertThrows(InvalidParameterException.class, () ->
                tableViewService.validateYearRange("", testMaxYear));

        String exceptionMessage = "Maximum year cannot be greater than the current year: " + currentYear;
        assertTrue(exception.getMessage().contains(exceptionMessage));
    }


    @Test
    public void testValidateYearRange_BlankMax() {
        String testMinYear = "2005";
        List<String> validYearsNoMax = tableViewService.validateYearRange(testMinYear, "");
        assertEquals(testMinYear, validYearsNoMax.get(0));
        assertEquals(Integer.toString(LocalDate.now().getYear()), validYearsNoMax.get(1));
    }

    @Test
    public void testValidateYearRange_NullMax() {
        String testMinYear = "2005";
        List<String> validYearsNoMax = tableViewService.validateYearRange(testMinYear, null);
        assertEquals(testMinYear, validYearsNoMax.get(0));
        assertEquals(Integer.toString(LocalDate.now().getYear()), validYearsNoMax.get(1));
    }


    @Test
    public void testValidateYearRange_MinAfterNow() {
        String invalidMinYear = Integer.toString(LocalDate.now().getYear()+1);
        Throwable exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateYearRange(invalidMinYear, ""));

        int currentYear = LocalDate.now().getYear();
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
        //Mock getOldestYear method of wineService
        int oldestYear = 1999;
        when(mockWineService.getOldestYear()).thenReturn(oldestYear);

        List<String> validYearsBothBlank = tableViewService.validateYearRange("", "");
        assertEquals(0, validYearsBothBlank.size());
    }


    @Test
    public void testValidateVariety_Valid() {
        //Mock getVarieties method of wineService
        ArrayList<String> varieties = new ArrayList<>(List.of("Pinot Noir", "Riesling", "Chardonnay"));
        when(mockWineService.getVarieties()).thenReturn(varieties);

        String testVariety = "Pinot Noir";
        String returnedResult = tableViewService.validateVariety(testVariety);
        assertEquals(testVariety, returnedResult);
    }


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
