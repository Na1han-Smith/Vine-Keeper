package seng202.team4.exceptions;

/**
 * A simple extension to the {@code Exception} class which is thrown when a search, sort or filter
 * parameter is invalid. The case where a parameter is omitted is acceptable.
 */

public class InvalidParameterException extends RuntimeException {
    /**
     * Simple constructor for an InvalidParameterException which includes a message.
     * @param message the message to be displayed to the user
     */
    public InvalidParameterException(String message) {
        super(message);
    }
}
