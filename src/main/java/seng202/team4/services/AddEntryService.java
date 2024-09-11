package seng202.team4.services;

import javafx.scene.control.TextField;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A service class that provides validation methods for user input fields.
 * All of these methods return true if there is an error
 */
public class AddEntryService {

    /**
     * Checks if there is an error in the name field input.
     *
     * @param field The input string from the name field.
     * @return {@code true} if the field is empty, contains invalid characters,
     *         or is not within the length range of 3 to 15 characters; {@code false} otherwise.
     */
    public static boolean nameError(String field) {
        if (field.equals("")) {
            return true;
        } else {
            // Compile a regex pattern that matches any non-letter character
            Pattern p = Pattern.compile("^[A-Za-z0-9 ]+$");
            // Create a matcher from the pattern and the text from the text field
            Matcher m = p.matcher(field);
            System.out.println(m.matches());
            // Return true if any non-letter, non-number, or non-space characters are found
            return !m.matches() || field.length() < 3 || field.length() > 15;
        }
    }

    /**
     * Checks if there is an error in the price field input.
     *
     * @param field The input string from the price field.
     * @return {@code true} if the field does not match the pattern for decimal or whole numbers; {@code false} otherwise.
     */
    public static boolean priceError(String field) {
        Pattern p = Pattern.compile("[0-9]*\\.?[0-9]*"); // only decimals or whole numbers, non-negative
        // Create a matcher from the pattern and the text from the text field
        Matcher m = p.matcher(field);
        // Return true if it matches the pattern, so false if there is an error
        return !m.matches();
    }

    /**
     * Checks if there is an error in the score field input.
     *
     * @param field The input string from the score field.
     * @return {@code true} if the field is not a number, is out of the 0-100 range,
     *         or contains invalid characters; {@code false} otherwise.
     */
    public static boolean scoreError(String field) {
        if (field.equals("")) {
            return false;
        } else {
            Pattern p = Pattern.compile("[0-9]"); // matches numbers only
            // Create a matcher from the pattern and the text from the text field
            Matcher m = p.matcher(field);
            boolean error = false;
            if (!m.find() || (Integer.parseInt(field) > 100) || (Integer.parseInt(field) < 0)) { // true if any non-letter characters are found
                error = true; // return true if format error or out of bounds (0-100)
            }
            return error;
        }
    }
}
