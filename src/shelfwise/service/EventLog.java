package shelfwise.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class EventLog<T> {
    public static final Path DEFAULT_LOG_FILE = Path.of("activity.log");

    private final List<T> entries = new ArrayList<>();
    private final Path logFile;

    public EventLog() {
        this(DEFAULT_LOG_FILE);
    }

    public EventLog(Path logFile) {
        this.logFile = logFile;
    }

    public synchronized void add(T item) {
        Objects.requireNonNull(item, "Log item must not be null");
        entries.add(item);
        if (logFile != null) {
            appendToFile(item.toString());
        }
    }

    public synchronized List<T> last(int n) {
        if (n <= 0 || entries.isEmpty()) {
            return Collections.emptyList();
        }
        int fromIndex = Math.max(0, entries.size() - n);
        return List.copyOf(entries.subList(fromIndex, entries.size()));
    }

    public synchronized List<T> getAll() {
        return List.copyOf(entries);
    }

    public synchronized int size() {
        return entries.size();
    }

    public Path getLogFile() {
        return logFile;
    }

    private void appendToFile(String line) {
        try (BufferedWriter writer = Files.newBufferedWriter(
                logFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        )) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Failed to write to log file " + logFile + ": " + e.getMessage());
        }
    }
}
