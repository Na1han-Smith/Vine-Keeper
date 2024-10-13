package seng202.team4.unittests.services;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import seng202.team4.services.AddEntryService;

/**
 * Unit tests for the {@code AddEntryService} class.
 * This class contains test cases that verify the behaviour and functionality of the {@code AddEntryService}.
 */
public class AddEntryServiceTest {

    @ParameterizedTest
    @CsvSource({
            "New Zealand",
            "France",
            "Australia"
    })
    public void testValidCountry(String country) {
        Assertions.assertTrue(AddEntryService.validCountry(country));
    }

    @ParameterizedTest
    @CsvSource({
            "Outer Space",
            "Atlantis",
            "@Narnia",
            "' '"
    })
    public void testInvalidCountry(String country) {
        Assertions.assertFalse(AddEntryService.validCountry(country));
    }

    @Test
    public void testInvalidCountry_NullCountry() {
        Assertions.assertFalse(AddEntryService.validCountry(null));
    }


    @ParameterizedTest
    @CsvSource({
            "''",
            "20",
            "120.56"
    })
    public void testValidPrice(String field) {
        Assertions.assertFalse(AddEntryService.priceError(field));
    }

    @ParameterizedTest
    @CsvSource({
            "-9.99",
            ".99",
            "20.",
            ".",
            "9!.05",
            "9.0!5",
            "9.08.05"
    })
    public void testInvalidPrice(String field) {
        Assertions.assertTrue(AddEntryService.priceError(field));
    }

    @ParameterizedTest
    @CsvSource({
            "''",
            "0",
            "100",
            "50"
    })
    public void testValidScore(String field) {
        Assertions.assertFalse(AddEntryService.scoreError(field));
    }

    @Test
    public void testValidScore_NullField() {
        Assertions.assertFalse(AddEntryService.scoreError(null));
    }

    @ParameterizedTest
    @CsvSource({
            "-20",
            "50.3",
            "101",
            "abc",
            "12a",
            "20!",
            "' 20 '",
    })
    public void testInvalidScore(String field) {
        Assertions.assertTrue(AddEntryService.scoreError(field));
    }

}
