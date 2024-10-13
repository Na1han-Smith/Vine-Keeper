package seng202.team4.unittests.services;
import org.junit.jupiter.api.Test;

import seng202.team4.services.CSVImportService;
import seng202.team4.services.WineService;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CSVImportServiceTest {

    private WineService wineService = new WineService();
    private CSVImportService csvImportService = new CSVImportService(wineService);

    @Test
    public void testValidSelection() {
        String selection = "Name";
        List<String> chosenAttributes = List.of("Vintage", "Winery", "Description");
        List<String> headerFields = List.of("Name", "Variety", "Vintage", "Winery", "Description", "Score");
        assertTrue(csvImportService.validSelection(selection, chosenAttributes, headerFields));
    }

    @Test
    public void testFailDuplicateColumn() {
        String selection = "Name";
        List<String> chosenAttributes = List.of("Name", "Winery", "Description");
        List<String> headerFields = List.of("Name", "Variety", "Vintage", "Winery", "Description", "Score");
        assertFalse(csvImportService.validSelection(selection, chosenAttributes, headerFields));
    }

    @Test
    public void testFailNotColumnOption() {
        String selection = "Name";
        List<String> chosenAttributes = List.of("Winery", "Description");
        List<String> headerFields = List.of("Variety", "Vintage", "Winery", "Description", "Score");
        assertFalse(csvImportService.validSelection(selection, chosenAttributes, headerFields));
    }

    @Test
    public void testFailNullSelection() {
        String selection = null;
        List<String> chosenAttributes = List.of("Name", "Winery", "Description");
        List<String> headerFields = List.of("Name", "Variety", "Vintage", "Winery", "Description", "Score");
        assertFalse(csvImportService.validSelection(selection, chosenAttributes, headerFields));
    }

}

