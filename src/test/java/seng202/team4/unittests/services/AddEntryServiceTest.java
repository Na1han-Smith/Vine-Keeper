package seng202.team4.unittests.services;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import seng202.team4.services.AddEntryService;
public class AddEntryServiceTest {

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
        String field = "A very long name indeed";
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

}
