package seng202.team4.unittests.services;

import javafx.scene.control.TextField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import seng202.team4.services.AddEntryService;

public class AddEntryServiceTest {

    @Test
    public void testValidCountry() {
        String country = "New Zealand";
        Assertions.assertTrue(AddEntryService.validCountry(country));
    }

    @Test
    public void testInvalidCountry() {
        String country = "Outer Space";
        Assertions.assertFalse(AddEntryService.validCountry(country));
    }

    @Test
    public void testValidNameWithLettersAndSpace() {
        String field = "Tannin Wines";
        Assertions.assertFalse(AddEntryService.nameError(field));
    }

    @Test
    public void testValidNameWithLettersOnly() {
        String field = "Amisfield";
        Assertions.assertFalse(AddEntryService.nameError(field));
    }

    @Test
    public void testInvalidEmptyNameField() {
        String field = "";
        Assertions.assertTrue(AddEntryService.nameError(field));
    }

    @Test
    public void testInvalidStringTooShort() {
        String field = "A";
        Assertions.assertTrue(AddEntryService.nameError(field));
    }

    @Test
    public void testInvalidStringTooLong() {
        String field = "This is a very long string about wine and i need more characters for the test to fail";
        Assertions.assertTrue(AddEntryService.nameError(field));
    }

    @Test
    public void testNameWithInvalidCharacter() {
        String field = "John Doe!";
        Assertions.assertTrue(AddEntryService.nameError(field));
    }

    @Test
    public void testPriceEmpty() {
        String field = "";
        Assertions.assertFalse(AddEntryService.priceError(field));
    }
    @Test
    public void testPriceValidNoCents() {
        String field = "20";
        Assertions.assertFalse(AddEntryService.priceError(field));
    }

    @Test
    public void testPriceValidWCents() {
        String field = "120.56";
        Assertions.assertFalse(AddEntryService.priceError(field));
    }

    @Test
    public void testPriceNegative() {
        String field = "-9.99";
        Assertions.assertTrue(AddEntryService.priceError(field));
    }

    @Test
    public void testPriceOnlyCents() {
        String field = ".99";
        Assertions.assertTrue(AddEntryService.priceError(field));
    }

    @Test
    public void testPriceDecimalNoCents() {
        String field = "20.";
        Assertions.assertTrue(AddEntryService.priceError(field));
    }

    @Test
    public void testPriceOnlyDecimal() {
        String field = ".";
        Assertions.assertTrue(AddEntryService.priceError(field));
    }

    @Test
    public void testPriceContainsInvalidCharacterDollars() {
        String field = "9!.05";
        Assertions.assertTrue(AddEntryService.priceError(field));
    }

    @Test
    public void testPriceContainsInvalidCharacterCents() {
        String field = "9.0!5";
        Assertions.assertTrue(AddEntryService.priceError(field));
    }
    @Test
    public void testPriceMultipleDecimals() {
        String field = "9.08.05";
        Assertions.assertTrue(AddEntryService.priceError(field));
    }

    @Test
    public void testEmptyScore() {
        String field = "";
        Assertions.assertFalse(AddEntryService.scoreError(field));
    }

    @Test
    public void testZeroScore() {
        String field = "0";
        Assertions.assertFalse(AddEntryService.scoreError(field));
    }

    @Test
    public void testHundredScore() {
        String field = "100";
        Assertions.assertFalse(AddEntryService.scoreError(field));
    }

    @Test
    public void testFiftyScore() {
        String field = "50";
        Assertions.assertFalse(AddEntryService.scoreError(field));
    }

    @Test
    public void testInvalidNegativeScore() {
        String field = "-20";
        Assertions.assertTrue(AddEntryService.scoreError(field));
    }

    @Test
    public void testInvalidDecimalScore() {
        String field = "50.3";
        Assertions.assertTrue(AddEntryService.scoreError(field));
    }

    @Test
    public void testInvalidOutOfRangeScore() {
        String field = "101";
        Assertions.assertTrue(AddEntryService.scoreError(field));
    }

    @Test
    public void testInvalidNonNumericScore() {
        String field = "abc";
        Assertions.assertTrue(AddEntryService.scoreError(field));
    }

    @Test
    public void testInvalidNumbersAndLettersScore() {
        String field = "12a";
        Assertions.assertTrue(AddEntryService.scoreError(field));
    }

    @Test
    public void testInvalidSpecialCharactersScore() {
        String field = "20!";
        Assertions.assertTrue(AddEntryService.scoreError(field));
    }

    @Test
    public void testInvalidSpacesInScore() {
        String field = " 20 ";
        Assertions.assertTrue(AddEntryService.scoreError(field));
    }
}
