package shelfwise.model;

public enum Genre {
    PROGRAMMING("Programming"),
    COMPUTER_SCIENCE("Computer Science"),
    MATHEMATICS("Mathematics"),
    SCIENCE("Science"),
    HISTORY("History"),
    FICTION("Fiction");

    private final String displayName;

    Genre(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
