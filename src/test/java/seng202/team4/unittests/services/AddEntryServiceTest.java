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
}
