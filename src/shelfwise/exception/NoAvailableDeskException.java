package shelfwise.exception;

/**
 * Thrown when no desk's canHandle() accepts a request.
 */
public class NoAvailableDeskException extends LibraryException {

    public NoAvailableDeskException(String message) {
        super(message);
    }
}
