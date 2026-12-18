package shelfwise.exception;

/**
 * Thrown when a request refers to a book that is not in the library's catalog
 * (e.g. after loading a save file with a different set of books).
 */
public class UnknownBookException extends LibraryException {

    public UnknownBookException(String message) {
        super(message);
    }
}
