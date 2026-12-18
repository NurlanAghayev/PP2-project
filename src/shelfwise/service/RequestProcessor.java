package shelfwise.service;

import shelfwise.desk.AcademicServicesDesk;
import shelfwise.desk.CirculationDesk;
import shelfwise.desk.IDesk;
import shelfwise.desk.ReservationDesk;
import shelfwise.exception.LibraryException;
import shelfwise.exception.NoAvailableDeskException;
import shelfwise.model.LibraryRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * "Process Next Request": polls the queue, picks a desk polymorphically
 * via canHandle(), lets it update inventory and budget, and records the result.
 *
 * On failure the request is recorded as failed and the exception is re-thrown
 * so the menu can print and log the error. State never changes on failure,
 * because desks / InventoryManager validate before modifying anything.
 */
public class RequestProcessor {

    private final InventoryManager inventory;
    private final RequestQueue queue;
    private final EventLog<LogEntry> log;
    private final List<IDesk> desks;
    private final List<ProcessedRecord> history = new ArrayList<>();

    /** Uses the three standard desks. */
    public RequestProcessor(InventoryManager inventory, RequestQueue queue, EventLog<LogEntry> log) {
        this(inventory, queue, log,
                List.of(new CirculationDesk(), new ReservationDesk(), new AcademicServicesDesk()));
    }

    public RequestProcessor(InventoryManager inventory, RequestQueue queue,
                            EventLog<LogEntry> log, List<IDesk> desks) {
        this.inventory = inventory;
        this.queue = queue;
        this.log = log;
        this.desks = List.copyOf(desks);
    }

    /**
     * Processes the request at the front of the queue.
     *
     * @return the result, or Optional.empty() if the queue was empty
     * @throws LibraryException if the request could not be processed
     */
    public Optional<ProcessedRecord> processNext() throws LibraryException {
        LibraryRequest r = queue.poll();
        if (r == null) {
            return Optional.empty();
        }

        // Polymorphic desk selection: the first desk whose canHandle() says yes.
        Optional<IDesk> chosen = desks.stream()
                .filter(d -> d.canHandle(r))
                .findFirst();

        if (chosen.isEmpty()) {
            String msg = "Cannot process #" + r.getRequestId() + " - no desk can handle it";
            recordFailure(r, "-", msg);
            throw new NoAvailableDeskException(msg);
        }

        IDesk desk = chosen.get();
        log.add(new LogEntry(LocalDateTime.now(), LogLevel.INFO,
                "#" + r.getRequestId() + " sent to " + desk.getName()));
        try {
            desk.handle(r, inventory);
        } catch (LibraryException e) {
            String msg = "Cannot process #" + r.getRequestId() + " - " + e.getMessage();
            recordFailure(r, desk.getName(), msg);
            throw new LibraryException(msg, e);
        }

        String msg = r + " handled by " + desk.getName() + ". Budget +$" + r.getFee();
        ProcessedRecord record = new ProcessedRecord(r, true, desk.getName(),
                r.getFee(), LocalDateTime.now(), msg);
        synchronized (history) {
            history.add(record);
        }
        return Optional.of(record); // the menu prints and logs the success message
    }

    private void recordFailure(LibraryRequest r, String deskName, String msg) {
        synchronized (history) {
            history.add(new ProcessedRecord(r, false, deskName, BigDecimal.ZERO,
                    LocalDateTime.now(), msg));
        }
    }

    /** Copy of the full history (for Library Statistics). */
    public List<ProcessedRecord> getHistory() {
        synchronized (history) {
            return List.copyOf(history);
        }
    }

    public List<IDesk> getDesks() {
        return desks;
    }
}
