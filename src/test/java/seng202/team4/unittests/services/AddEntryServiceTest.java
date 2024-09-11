package seng202.team4.unittests.Services;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import seng202.team4.services.AddEntryService;

/**
 * Unit tests for the AddEntryService class.
 */
public class AddEntryServiceTest {

    /**
     * Tests that a valid name with letters and spaces does not produce an error.
     */
    @Test
    public void testValidNameWithLettersAndSpace() {
        String field = "Tannin Wines"; // Valid name with letters and space
        Assertions.assertFalse(AddEntryService.nameError(field));
    }

    /**
     * Tests that a valid name with only letters does not produce an error.
     */
    @Test
    public void testValidNameWithLettersOnly() {
        String field = "Amisfield"; // Valid name with letters only
        Assertions.assertFalse(AddEntryService.nameError(field));
    }

    /**
     * Tests that an empty name field produces an error.
     */
    @Test
    public void testEmptyNameField() {
        String field = ""; // Empty field
        Assertions.assertTrue(AddEntryService.nameError(field));
    }

    /**
     * Tests that a name that is too short produces an error.
     */
    @Test
    public void testNameTooShort() {
        String field = "A"; // Too short
        Assertions.assertTrue(AddEntryService.nameError(field));
    }

    /**
     * Tests that a name that is too long produces an error.
     */
    @Test
    public void testNameTooLong() {
        String field = "A very long name indeed"; // Too long
        Assertions.assertTrue(AddEntryService.nameError(field));
    }

    /**
     * Tests that a name containing invalid characters produces an error.
     */
    @Test
    public void testNameWithInvalidCharacter() {
        String field = "John Doe!"; // Contains invalid character '!'
        Assertions.assertTrue(AddEntryService.nameError(field));
    }
}
