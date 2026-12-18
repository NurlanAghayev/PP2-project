package shelfwise.exception;

/**
 * Thrown when a request needs more copies of a book than the library has.
 */
public class InsufficientCopiesException extends LibraryException {

    public InsufficientCopiesException(String message) {
        super(message);
    }

    public InsufficientCopiesException(String message, Throwable cause) {
        super(message, cause);
    }
}
