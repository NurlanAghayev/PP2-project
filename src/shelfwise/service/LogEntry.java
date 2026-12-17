package shelfwise.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public record LogEntry(LocalDateTime time, LogLevel level, String message) {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public LogEntry {
        Objects.requireNonNull(time, "Log time must not be null");
        Objects.requireNonNull(level, "Log level must not be null");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Log message must not be blank");
        }
    }

    public LogEntry(LogLevel level, String message) {
        this(LocalDateTime.now(), level, message);
    }

    @Override
    public String toString() {
        return "[" + time.format(FORMATTER) + "] [" + level.name() + "] " + message;
    }
}
