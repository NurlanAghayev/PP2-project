package shelfwise.service;

import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Background thread that simulates library members: every 3-5 seconds it
 * creates a random request (via RequestFactory) and adds it to the shared queue
 * through the synchronized RequestQueue.add. Stopped with stop() via a volatile flag.
 */
public class RequestGenerator implements Runnable {

    /** Above this many pending requests, new arrivals are turned away. */
    public static final int MAX_PENDING = 50;

    private final RequestQueue queue;
    private final Supplier<List<Book>> catalogSource;
    private final EventLog<LogEntry> log;
    private final Random random = new Random();

    private volatile boolean running = true;

    /** Generates requests for a fixed list of books. */
    public RequestGenerator(RequestQueue queue, List<Book> catalog, EventLog<LogEntry> log) {
        this(queue, () -> catalog, log);
    }

    /**
     * Generates requests for whatever books the inventory currently holds,
     * so after loading a save file new requests use the loaded catalog.
     */
    public RequestGenerator(RequestQueue queue, InventoryManager inventory, EventLog<LogEntry> log) {
        this(queue, inventory::getCatalog, log);
    }

    private RequestGenerator(RequestQueue queue, Supplier<List<Book>> catalogSource, EventLog<LogEntry> log) {
        this.queue = queue;
        this.catalogSource = catalogSource;
        this.log = log;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(3000 + random.nextInt(2001)); // 3-5 seconds
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break; // interrupted on exit -> stop
            }
            if (!running) {
                break;
            }
            generateOne();
        }
    }

    /** Creates one random request and queues it (or turns it away if the queue is full). */
    void generateOne() {
        try {
            LibraryRequest r = new RequestFactory(catalogSource.get()).createRandomRequest();
            if (queue.size() >= MAX_PENDING) {
                log.add(new LogEntry(LocalDateTime.now(), LogLevel.WARNING,
                        "Queue full (" + MAX_PENDING + "), request from " + r.getMemberName() + " turned away"));
                return;
            }
            queue.add(r);
            log.add(new LogEntry(LocalDateTime.now(), LogLevel.INFO,
                    "New Request: " + r.getType().getDisplayName() + " " + r.getDetails()
                            + " (" + r.getMemberName() + ") #" + r.getRequestId()));
        } catch (IllegalArgumentException e) {
            // e.g. catalog too small for RequestFactory -> skip this round, never kill the thread
            log.add(new LogEntry(LocalDateTime.now(), LogLevel.WARNING,
                    "Could not generate request: " + e.getMessage()));
        }
    }

    /** Asks the thread to finish (it exits after its sleep, or at once if interrupted). */
    public void stop() {
        running = false;
    }

    public boolean isRunning() {
        return running;
    }
}
