package shelfwise.service;

import shelfwise.exception.InsufficientBudgetException;
import shelfwise.exception.InsufficientCopiesException;
import shelfwise.exception.UnknownBookException;
import shelfwise.model.Book;
import shelfwise.model.DefaultCatalog;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Owns the stock of book copies and the library budget.
 *
 * Encapsulation rules:
 *  - the HashMap is private and is NEVER returned; callers only get read-only copies
 *  - every change is validated BEFORE anything is modified (all-or-nothing)
 *  - copies and budget can never become negative
 *
 * Methods are synchronized so the state stays consistent while the
 * background generator thread runs next to the menu.
 */
public class InventoryManager {

    private final Map<Book, Integer> stock = new HashMap<>();
    private BigDecimal budget;

    /**
     * Starts with the given catalog. Each book gets its default number of copies
     * from DefaultCatalog (0 if the book is not in the default catalog).
     */
    public InventoryManager(List<Book> catalog, BigDecimal initialBudget) {
        Objects.requireNonNull(catalog, "catalog");
        if (initialBudget == null || initialBudget.signum() < 0) {
            throw new IllegalArgumentException("Initial budget must be non-negative");
        }
        Map<Book, Integer> defaults = DefaultCatalog.getInitialInventory();
        for (Book book : catalog) {
            stock.put(book, defaults.getOrDefault(book, 0));
        }
        this.budget = money(initialBudget);
    }

    // ------------------------------------------------------------------ read-only views

    /** Read-only copy of the stock, sorted by title (never the internal map). */
    public synchronized Map<Book, Integer> snapshot() {
        Map<Book, Integer> copy = new LinkedHashMap<>();
        stock.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Book::title)))
                .forEach(e -> copy.put(e.getKey(), e.getValue()));
        return Collections.unmodifiableMap(copy);
    }

    /** Catalog sorted by title. */
    public synchronized List<Book> getCatalog() {
        return List.copyOf(snapshot().keySet());
    }

    public synchronized int getCopies(Book book) {
        return stock.getOrDefault(book, 0);
    }

    public synchronized boolean contains(Book book) {
        return stock.containsKey(book);
    }

    public synchronized BigDecimal getBudget() {
        return budget;
    }

    // ------------------------------------------------------------------ copies

    /** True if every book in {@code needed} has at least the requested number of copies. */
    public synchronized boolean hasCopies(Map<Book, Integer> needed) {
        return needed.entrySet().stream()
                .allMatch(e -> stock.getOrDefault(e.getKey(), 0) >= e.getValue());
    }

    /**
     * Removes copies for all books in {@code needed}. Checks EVERY book first;
     * if any one is unknown or short, nothing is removed and an exception is thrown.
     */
    public synchronized void removeCopies(Map<Book, Integer> needed)
            throws InsufficientCopiesException, UnknownBookException {
        validateQuantities(needed);
        for (Map.Entry<Book, Integer> e : needed.entrySet()) {
            Book book = e.getKey();
            if (!stock.containsKey(book)) {
                throw new UnknownBookException("'" + book.title() + "' is not in the catalog");
            }
            int available = stock.get(book);
            if (available < e.getValue()) {
                throw new InsufficientCopiesException("no copies of '" + book.title() + "' left!");
            }
        }
        // validation passed -> now it is safe to change the map
        needed.forEach((book, qty) -> stock.merge(book, -qty, Integer::sum));
    }

    /** Adds copies (e.g. a member returning a book). Every book must be in the catalog. */
    public synchronized void addCopies(Map<Book, Integer> copies) throws UnknownBookException {
        validateQuantities(copies);
        for (Book book : copies.keySet()) {
            if (!stock.containsKey(book)) {
                throw new UnknownBookException("'" + book.title() + "' is not in the catalog");
            }
        }
        copies.forEach((book, qty) -> stock.merge(book, qty, Integer::sum));
    }

    // ------------------------------------------------------------------ money

    /** Adds a fee / fine to the budget. Negative amounts are rejected. */
    public synchronized void addIncome(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("Income cannot be negative");
        }
        budget = money(budget.add(amount));
    }

    /**
     * Buys {@code quantity} copies of {@code book}. The cost is checked against the
     * budget BEFORE anything changes, so the budget never goes negative.
     *
     * @return the total cost paid
     */
    public synchronized BigDecimal orderCopies(Book book, int quantity) throws InsufficientBudgetException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (!stock.containsKey(book)) {
            throw new IllegalArgumentException("Unknown book: " + book.title());
        }
        BigDecimal cost = money(book.price().multiply(BigDecimal.valueOf(quantity)));
        if (cost.compareTo(budget) > 0) {
            throw new InsufficientBudgetException(cost, budget);
        }
        budget = money(budget.subtract(cost));
        stock.merge(book, quantity, Integer::sum);
        return cost;
    }

    // ------------------------------------------------------------------ load support

    /**
     * Replaces the whole state (used by Load State). Validates first, so a bad
     * file can never leave the inventory half-loaded.
     */
    public synchronized void restore(Map<Book, Integer> newStock, BigDecimal newBudget) {
        if (newBudget == null || newBudget.signum() < 0) {
            throw new IllegalArgumentException("Budget cannot be negative");
        }
        for (Map.Entry<Book, Integer> e : newStock.entrySet()) {
            if (e.getKey() == null || e.getValue() == null || e.getValue() < 0) {
                throw new IllegalArgumentException("Invalid stock entry: " + e);
            }
        }
        stock.clear();
        stock.putAll(newStock);
        budget = money(newBudget);
    }

    // ------------------------------------------------------------------ helpers

    private static void validateQuantities(Map<Book, Integer> map) {
        for (Map.Entry<Book, Integer> e : map.entrySet()) {
            if (e.getKey() == null || e.getValue() == null || e.getValue() <= 0) {
                throw new IllegalArgumentException("Quantities must be positive: " + e);
            }
        }
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
