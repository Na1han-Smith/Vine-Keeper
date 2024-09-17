package seng202.team4.unittests.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import seng202.team4.exceptions.InvalidParameterException;
import seng202.team4.services.LocationService;
import seng202.team4.services.TableViewService;
import seng202.team4.services.WineService;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class TableViewServiceTest {
    private TableViewService tableViewService;
    private LocationService mockLocationService;
    private WineService mockWineService;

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
    }

    @Test
    public void testValidateCountry_ValidCountry() throws InvalidParameterException {
        Object validCountry = "New Zealand";
        assertDoesNotThrow(() -> {
            assertEquals(validCountry, tableViewService.validateCountry(validCountry));
        });
    }

    @Test
    public void testValidateCountry_InvalidCountry() {
        Object invalidCountry = "Mars";

        InvalidParameterException exception = assertThrows(InvalidParameterException.class, () -> tableViewService.validateCountry(invalidCountry));

        assertEquals("Please enter a valid country or select one from the dropdown.", exception.getMessage());
    }

    @Test
    public void testValidateCountry_NullOrBlankCountry() {
        assertDoesNotThrow(() -> {
            assertNull(tableViewService.validateCountry(null));
        });

        assertDoesNotThrow(() -> {
            assertNull(tableViewService.validateCountry(""));
        });
    }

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

}
