package shelfwise.model;

public enum RequestType {
    BORROW("Borrow"),
    RETURN("Return"),
    RESERVATION("Reservation"),
    READING_PACK("Course Reading Pack");

    private final String displayName;

    RequestType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
