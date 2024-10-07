package seng202.team4.unittests.services;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import seng202.team4.services.AddEntryService;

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
            "@Narnia"
    })
    public void testInvalidCountry(String country) {
        Assertions.assertFalse(AddEntryService.validCountry(country));
    }

    @ParameterizedTest
    @CsvSource({
            "Tannin Wines",
            "Amisfield",
            "Cabernet Sauvignon"
    })
    public void testValidName(String field) {
        Assertions.assertFalse(AddEntryService.nameError(field));
    }

    @ParameterizedTest
    @CsvSource({
            "''",
            "A",
            "'This is a very long string about wine and i need more characters for the test to fail'",
            "John Doe!"
    })
    public void testInvalidName(String field) {
        Assertions.assertTrue(AddEntryService.nameError(field));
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

    @ParameterizedTest
    @CsvSource({
            "-20",
            "50.3",
            "101",
            "abc",
            "12a",
            "20!",
            "' 20 '"
    })
    public void testInvalidScore(String field) {
        Assertions.assertTrue(AddEntryService.scoreError(field));
    }
}
