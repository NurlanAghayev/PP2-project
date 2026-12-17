package shelfwise.ui;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.LibraryException;
import shelfwise.io.StateFileException;
import shelfwise.io.StateFileService;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.service.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ConsoleMenu {

    private static final String DEFAULT_SAVE = "library_save.txt";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final InventoryManager inventory;
    private final RequestQueue queue;
    private final RequestProcessor processor;
    private final EventLog<LogEntry> log;
    private final StatisticsService stats;
    private final StateFileService files;
    private final Scanner in;

    public ConsoleMenu(InventoryManager inventory, RequestQueue queue, RequestProcessor processor,
                       EventLog<LogEntry> log, StatisticsService stats, StateFileService files, Scanner in) {
        this.inventory = inventory;
        this.queue = queue;
        this.processor = processor;
        this.log = log;
        this.stats = stats;
        this.files = files;
        this.in = in;
    }

        public void run() {
        boolean running = true;
        while (running) {
            printHeader();
            OptionalInt choice = readInt("Choose an option: ");
            if (choice.isEmpty()) {
                if (!in.hasNextLine()) break;
                System.out.println("Please enter a number from the menu.");
                continue;
            }
            running = switch (choice.getAsInt()) {
                case 1 -> { viewPending(); yield true; }
                case 2 -> { processNext(); yield true; }
                case 3 -> { viewInventory(); yield true; }
                case 4 -> { restock(); yield true; }
                case 5 -> { viewLog(); yield true; }
                case 6 -> { viewStatistics(); yield true; }
                case 7 -> { saveState(); yield true; }
                case 8 -> { loadState(); yield true; }
                case 0 -> false;
                default -> { System.out.println("Unknown option. Choose a number from 0 to 8."); yield true; }
            };
        }
        log(LogLevel.INFO, "Library closed by user.");
        System.out.println("Closing the library. Goodbye!");
    }

    private void printHeader() {
        List<ProcessedRecord> h = processor.getHistory();
        System.out.println();
        System.out.println("======================================================");
        System.out.println(" SHELFWISE CITY LIBRARY");
        System.out.printf(" Pending: %d | Budget: $%s | Processed: %d | Failed: %d%n",
                queue.size(), money(inventory.getBudget()), stats.countProcessed(h), stats.countFailed(h));
        System.out.println("======================================================");
        System.out.println(" 1. View Pending Requests");
        System.out.println(" 2. Process Next Request");
        System.out.println(" 3. View Inventory & Budget");
        System.out.println(" 4. Order New Copies");
        System.out.println(" 5. View Activity Log");
        System.out.println(" 6. Library Statistics");
        System.out.println(" 7. Save State");
        System.out.println(" 8. Load State");
        System.out.println(" 0. Exit");
    }

    private void viewPending() {
        List<LibraryRequest> pending = queue.getPendingRequests();
        if (pending.isEmpty()) {
            System.out.println("No pending requests.");
            return;
        }
        System.out.println("--- Pending requests (front first) ---");
        int i = 1;
        for (LibraryRequest r : pending) System.out.println(i++ + ". " + r);
    }

    private void processNext() {
        try {
            Optional<ProcessedRecord> result = processor.processNext();
            if (result.isEmpty()) {
                System.out.println("No pending requests to process.");
                return;
            }
            System.out.println("[OK] " + result.get().message());
            log(LogLevel.INFO, result.get().message());
        } catch (LibraryException ex) {
            System.out.println("[ERROR] " + ex.getMessage());
            log(LogLevel.ERROR, ex.getMessage());
        }
    }

    private void viewInventory() {
        System.out.println("--- Stockroom ---");
        inventory.snapshot().forEach((book, copies) ->
                System.out.printf(" %-32s copies: %d%n", book.title(), copies));
        System.out.println("Budget: $" + money(inventory.getBudget()));
    }

    private void restock() {
        List<Book> books = new ArrayList<>(inventory.snapshot().keySet());
        System.out.println("--- Book Supplier ---");
        for (int i = 0; i < books.size(); i++) {
            System.out.printf(" %d. %-32s $%s per copy%n", i + 1, books.get(i).title(), money(books.get(i).price()));
        }
        OptionalInt idx = readInt("Book number (0 to cancel): ");
        if (idx.isEmpty()) { System.out.println("That is not a number."); return; }
        if (idx.getAsInt() == 0) return;
        if (idx.getAsInt() < 1 || idx.getAsInt() > books.size()) {
            System.out.println("There is no book with that number.");
            return;
        }
        OptionalInt qty = readInt("Quantity: ");
        if (qty.isEmpty()) { System.out.println("That is not a number."); return; }
        if (qty.getAsInt() <= 0) { System.out.println("Quantity must be a positive number."); return; }

        Book book = books.get(idx.getAsInt() - 1);
        try {
            inventory.orderCopies(book, qty.getAsInt());
            String msg = "Ordered " + qty.getAsInt() + " copies of '" + book.title() + "'";
            System.out.println("[OK] " + msg + ". Budget now $" + money(inventory.getBudget()));
            log(LogLevel.INFO, msg);
        } catch (InsufficientBudgetException ex) {
            System.out.println("[ERROR] " + ex.getMessage());
            log(LogLevel.ERROR, ex.getMessage());
        }
    }

    private void viewLog() {
        List<LogEntry> last = log.last(10);
        if (last.isEmpty()) { System.out.println("The activity log is empty."); return; }
        System.out.println("--- Last " + last.size() + " log entries ---");
        last.forEach(e -> System.out.printf(" %s [%s] %s%n", e.time().format(TIME), e.level(), e.message()));
    }

    private void viewStatistics() {
        System.out.println("--- Annual Report ---");
        stats.buildReport(processor.getHistory(), inventory).forEach(line -> System.out.println(" " + line));
    }

    private void saveState() {
        try {
            Path file = files.pathOf(readLine("File name [" + DEFAULT_SAVE + "]: ", DEFAULT_SAVE));
            files.save(file, inventory, queue);
            System.out.println("[OK] State saved to " + file);
            log(LogLevel.INFO, "State saved to " + file);
        } catch (StateFileException ex) {
            System.out.println("[ERROR] " + ex.getMessage());
            log(LogLevel.ERROR, ex.getMessage());
        }
    }

    private void loadState() {
        try {
            Path file = files.pathOf(readLine("File name [" + DEFAULT_SAVE + "]: ", DEFAULT_SAVE));
            files.load(file, inventory, queue);
            System.out.println("[OK] State loaded from " + file);
            log(LogLevel.INFO, "State loaded from " + file);
        } catch (StateFileException ex) {
            System.out.println("[ERROR] " + ex.getMessage() + " (current state kept)");
            log(LogLevel.ERROR, "Load failed: " + ex.getMessage());
        }
    }

    private void log(LogLevel level, String msg) {
        log.add(new LogEntry(LocalDateTime.now(), level, msg));
    }

    private String money(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

        private String readLine(String prompt, String def) {
        System.out.print(prompt);
        if (!in.hasNextLine()) return def;
        String s = in.nextLine().strip();
        return s.isEmpty() ? def : s;
    }

        private OptionalInt readInt(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) return OptionalInt.empty();
        try {
            return OptionalInt.of(Integer.parseInt(in.nextLine().strip()));
        } catch (NumberFormatException ex) {
            return OptionalInt.empty();
        }
    }
}
