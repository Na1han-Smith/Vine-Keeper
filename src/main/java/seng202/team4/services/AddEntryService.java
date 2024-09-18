package seng202.team4.services;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import seng202.team4.exceptions.InvalidParameterException;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A service class that provides validation methods for user input fields.
 * All of these methods return true if there is an error
 */
public class AddEntryService {
    private static LocationService locationService = new LocationService();

    /**
     * Validates if the given country is a valid country based on the list of countries
     * provided by the LocationService.
     *
     * @param country the country to validate
     * @return the valid country as a string
     * @throws InvalidParameterException if the country is invalid
     */
    public static boolean validCountry(String country) {
        List<String> allCountries = List.of("Afghanistan", "Albania", "Algeria", "Andorra", "Angola", "Antigua and Barbuda", "Argentina", "Armenia", "Australia", "Austria", "Azerbaijan", "Bahamas", "Bahrain", "Bangladesh", "Barbados", "Belarus", "Belgium", "Belize", "Benin", "Bhutan", "Bolivia", "Bosnia and Herzegovina", "Botswana", "Brazil", "Brunei", "Bulgaria", "Burkina Faso", "Burundi", "Cabo Verde", "Cambodia", "Cameroon", "Canada", "Central African Republic", "Chad", "Chile", "China", "Colombia", "Comoros", "Congo (Congo-Brazzaville)", "Costa Rica", "Croatia", "Cuba", "Cyprus", "Czechia (Czech Republic)", "Denmark", "Djibouti", "Dominica", "Dominican Republic", "Ecuador", "Egypt", "El Salvador", "Equatorial Guinea", "Eritrea", "Estonia", "Eswatini", "Ethiopia", "Fiji", "Finland", "France", "Gabon", "Gambia", "Georgia", "Germany", "Ghana", "Greece", "Grenada", "Guatemala", "Guinea", "Guinea-Bissau", "Guyana", "Haiti", "Honduras", "Hungary", "Iceland", "India", "Indonesia", "Iran", "Iraq", "Ireland", "Israel", "Italy", "Jamaica", "Japan", "Jordan", "Kazakhstan", "Kenya", "Kiribati", "Kuwait", "Kyrgyzstan", "Laos", "Latvia", "Lebanon", "Lesotho", "Liberia", "Libya", "Liechtenstein", "Lithuania", "Luxembourg", "Madagascar", "Malawi", "Malaysia", "Maldives", "Mali", "Malta", "Marshall Islands", "Mauritania", "Mauritius", "Mexico", "Micronesia", "Moldova", "Monaco", "Mongolia", "Montenegro", "Morocco", "Mozambique", "Myanmar (Burma)", "Namibia", "Nauru", "Nepal", "Netherlands", "New Zealand", "Nicaragua", "Niger", "Nigeria", "North Korea", "North Macedonia", "Norway", "Oman", "Pakistan", "Palau", "Palestine State", "Panama", "Papua New Guinea", "Paraguay", "Peru", "Philippines", "Poland", "Portugal", "Qatar", "Romania", "Russia", "Rwanda", "Saint Kitts and Nevis", "Saint Lucia", "Saint Vincent and the Grenadines", "Samoa", "San Marino", "Sao Tome and Principe", "Saudi Arabia", "Senegal", "Serbia", "Seychelles", "Sierra Leone", "Singapore", "Slovakia", "Slovenia", "Solomon Islands", "Somalia", "South Africa", "South Sudan", "Spain", "Sri Lanka", "Sudan", "Suriname", "Sweden", "Switzerland", "Syria", "Taiwan", "Tajikistan", "Tanzania", "Thailand", "Timor-Leste", "Turkey", "Turkmenistan", "Tuvalu", "Uganda", "Ukraine", "United Arab Emirates", "United Kingdom", "US", "Uruguay", "Uzbekistan", "Vanuatu", "Vatican City", "Venezuela", "Vietnam", "Yemen", "Zambia", "Zimbabwe");
        if (country != null && !country.isBlank()) {
            if (allCountries.contains(country.strip())) {
                return true;
            } else {
                return false;
            }
        }
        return false;
    }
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
            Pattern p = Pattern.compile("^[A-Za-z0-9 \\(\\)]+$");
            // Create a matcher from the pattern and the text from the text field
            Matcher m = p.matcher(field);
            // Return true if any non-letter, non-number, or non-space characters are found
            return !m.matches() || field.length() < 3 || field.length() > 70;
        }
    }

    /**
     * Checks if there is an error in the price field input.
     *
     * @param field The input string from the price field.
     * @return {@code true} if the field does not match the pattern for decimal or whole numbers; {@code false} otherwise.
     */
    public static boolean priceError(String field) {
        Pattern p = Pattern.compile("^([0-9]+(\\.?[0-9]+)?)?$"); // only decimals or whole numbers, non-negative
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
        if (field == null || field.equals("")) {
            return false;
        } else {
            String numString = field;
            if (!numString.matches("\\d*")) {
                return true;
            }
            if ((Integer.parseInt(field) > 100) || (Integer.parseInt(field) < 0)) { // true if any non-letter characters are found
                return true;
            }
            return false;
        }
    }
}
