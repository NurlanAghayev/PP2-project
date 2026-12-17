package shelfwise.io;

public class StateFileException extends Exception {
    public StateFileException(String message) { super(message); }
    public StateFileException(String message, Throwable cause) { super(message, cause); }
}
