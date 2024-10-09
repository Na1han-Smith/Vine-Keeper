package seng202.team4.unittests.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import seng202.team4.exceptions.InvalidWIneryException;
import seng202.team4.models.Position;
import seng202.team4.models.Winery;
import seng202.team4.services.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class MappingServiceTest {
    private MappingService mappingService;
    private WineryService mockWineryService;


    @BeforeEach
    public void setUp() {
        // Mock the LocationService
        mockWineryService = Mockito.mock(WineryService.class);
        // Use dependency injection to pass the mock into TableViewService
        mappingService = new MappingService(mockWineryService);
    }

    @Test
    public void testCheckNameNotBlank_NotBlankName() throws InvalidWIneryException{
        Winery winery = new Winery("Winery A", "Country A", 10.0, 20.0);
        assertTrue(mappingService.checkNameNotBlank(winery));
    }

    @Test
    public void testCheckNameNotBlank_BlankName() {
        Winery winery = new Winery("", "Country A", 10.0, 20.0);
        assertThrows(InvalidWIneryException.class,  () -> mappingService.checkNameNotBlank(winery));
    }

    @Test
    public void testCheckNoMatchingCoords_MatchingCoords() {
        Winery winery = new Winery("Winery A", "Country A", 10.0, 20.0);
        Winery possibleMatch = new Winery("Winery B", "Country A", 10.0, 20.0);

        assertThrows(InvalidWIneryException.class, () -> mappingService.checkNoMatchingCoords(winery, possibleMatch));
    }

    @ParameterizedTest
    @CsvSource({
            "'Winery A', 'Country A', 10.0, 30.0, 'Winery B', 'Country A', 10.0, 20.0",
            "'Winery A', 'Country A', 10.0, 20.0, 'Winery B', 'Country A', 10.0, 30.0",
            "'Winery A', 'Country A', 40.0, 20.0, 'Winery B', 'Country A', 10.0, 20.0",
            "'Winery A', 'Country A', 10.0, 20.0, 'Winery B', 'Country A', 40.0, 20.0",


    })
    public void testCheckNoMatchingCoords_noMatchingCoords(String wineryName, String wineryCountry, double wineryLat,
                                                                 double wineryLon, String matchName, String matchCountry,
                                                                 double matchLat, double matchLon) {
        Winery winery = new Winery(wineryName, wineryCountry, wineryLat, wineryLon);
        Winery possibleMatch = new Winery(matchName, matchCountry, matchLat, matchLon);
        assertTrue(mappingService.checkNoMatchingCoords(winery, possibleMatch));
    }



    @ParameterizedTest
    @CsvSource({
            "'Winery A', 'Country A', 0.0, 0.0",
            "'Winery A', 'Country A', 0.0, 30.0",
            "'Winery A', 'Country A', 10.0, 0.0",

    })
    public void testCheckNotNullCoords_ZeroedCoords(String wineryName, String wineryCountry, double wineryLat,
                                                    double wineryLon) {
        Winery winery = new Winery(wineryName, wineryCountry, wineryLat, wineryLon);

        assertThrows(InvalidWIneryException.class, () -> mappingService.checkNotNullCoords(winery));
    }

    @Test
    public void testCheckNotNullCoords_ValidCoords() throws InvalidWIneryException {
        Winery winery = new Winery("Winery A", "Country A", 10.0, 20.0);
        assertTrue(mappingService.checkNotNullCoords(winery));
    }

    @Test
    public void testCheckNoDuplicateName_MatchingNames() {
        Winery winery = new Winery("Winery A", "Country A", 10.0, 20.0);
        Winery possibleMatch = new Winery("Winery A", "Country A", 30.0, 40.0);

        assertThrows(InvalidWIneryException.class, () -> mappingService.checkNoDuplicateName(winery, possibleMatch));

    }

    @Test
    public void testCheckNoDuplicateName_NamesDontMatch() throws InvalidWIneryException {
        Winery winery = new Winery("Winery A", "Country A", 10.0, 20.0);
        Winery possibleMatch = new Winery("Winery B", "Country A", 30.0, 40.0);

        assertTrue(mappingService.checkNoDuplicateName(winery, possibleMatch));
    }

    @Test
    public void testValidateWinery_WineryIsValid() {
        Winery winery = new Winery("Jack Erskine", "New Zealand", 10.0, 20.0);
        ArrayList<Winery> wineries = new ArrayList<>(List.of(
                new Winery("Vineyard A", "New Zealand", -40.9006, 174.8860),
                new Winery("Vineyard B", "New Zealand", -25.2744, 133.7751),
                new Winery("Vineyard C", "New Zealand", 37.0902, -95.7129)
        ));
        //Mock the getCountries method of locationService
        when(mockWineryService.getWineries(List.of("New Zealand"))).thenReturn(wineries);
        assertTrue(mappingService.validateWinery(winery));
    }

    @Test
    public void testQueryAddress() {

    }
}
