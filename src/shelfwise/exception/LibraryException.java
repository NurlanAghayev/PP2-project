package shelfwise.exception;

/**
 * Base class for all business-rule failures in ShelfWise.
 * The menu catches this one type to print and log any failed request.
 */
public class LibraryException extends Exception {

    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
