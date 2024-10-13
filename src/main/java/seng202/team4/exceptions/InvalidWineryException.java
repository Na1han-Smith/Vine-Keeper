package seng202.team4.exceptions;
/**
 * A simple extension to the {@code Exception} class which is thrown when a winery is
 * invalid. e.g. duplicate or blank names, invalid coords ect.
 */
public class InvalidWineryException extends RuntimeException {
    /**
    * Simple constructor for an InvalidWineryException which includes a message with
     * more details about the nature of the error.
    * @param message the message to be displayed to the user
     */
    public InvalidWineryException(String message) {
        super(message);
    }
}
