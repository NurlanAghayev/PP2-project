package shelfwise.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DefaultCatalog {
    public static final BigDecimal DEFAULT_BUDGET = new BigDecimal("300.00");

    private static final List<Book> BOOKS = List.of(
            new Book("978-0134685991", "Effective Java", "Joshua Bloch", Genre.PROGRAMMING, new BigDecimal("45.00")),
            new Book("978-0132350884", "Clean Code", "Robert C. Martin", Genre.PROGRAMMING, new BigDecimal("38.00")),
            new Book("978-1260440232", "Java: The Complete Reference", "Herbert Schildt", Genre.PROGRAMMING, new BigDecimal("52.00")),
            new Book("978-0262046305", "Introduction to Algorithms", "Thomas H. Cormen", Genre.COMPUTER_SCIENCE, new BigDecimal("85.00")),
            new Book("978-0135957059", "The Pragmatic Programmer", "David Thomas", Genre.PROGRAMMING, new BigDecimal("42.00")),
            new Book("978-0321573513", "Algorithms", "Robert Sedgewick", Genre.COMPUTER_SCIENCE, new BigDecimal("64.00")),
            new Book("978-0131103627", "Linear Algebra and Its Applications", "Gilbert Strang", Genre.MATHEMATICS, new BigDecimal("70.00")),
            new Book("978-0062316097", "Sapiens", "Yuval Noah Harari", Genre.HISTORY, new BigDecimal("24.00"))
    );

    private DefaultCatalog() {
    }

    public static List<Book> getBooks() {
        return BOOKS;
    }

    public static Map<Book, Integer> getInitialInventory() {
        Map<Book, Integer> inventory = new LinkedHashMap<>();
        int[] initialCopies = {4, 3, 2, 3, 3, 2, 2, 4};
        for (int i = 0; i < BOOKS.size(); i++) {
            inventory.put(BOOKS.get(i), initialCopies[i]);
        }
        return inventory;
    }

    public static Optional<Book> findByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return Optional.empty();
        }
        return BOOKS.stream()
                .filter(book -> book.isbn().equalsIgnoreCase(isbn.trim()))
                .findFirst();
    }
}
