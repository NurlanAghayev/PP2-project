package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class CourseReadingPackRequest extends LibraryRequest {
    private static final BigDecimal PACK_FEE = new BigDecimal("5.00");

    private final List<Book> books;

    public CourseReadingPackRequest(String requestId, String memberName, List<Book> books, LocalDateTime createdAt) {
        super(requestId, memberName, createdAt);
        Objects.requireNonNull(books, "Books list must not be null");
        List<Book> distinctBooks = books.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (distinctBooks.size() < 2 || distinctBooks.size() > 3) {
            throw new IllegalArgumentException("Course reading pack must contain 2 or 3 distinct books");
        }
        this.books = distinctBooks;
    }

    public CourseReadingPackRequest(String requestId, String memberName, List<Book> books) {
        this(requestId, memberName, books, LocalDateTime.now());
    }

    public List<Book> getBooks() {
        return books;
    }

    @Override
    public RequestType getType() {
        return RequestType.READING_PACK;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        Map<Book, Integer> required = new LinkedHashMap<>();
        for (Book book : books) {
            required.put(book, 1);
        }
        return Collections.unmodifiableMap(required);
    }

    @Override
    public BigDecimal getFee() {
        return PACK_FEE;
    }

    @Override
    public String getDetails() {
        return books.stream()
                .map(book -> "\"" + book.title() + "\"")
                .collect(Collectors.joining(", ", "[", "]"));
    }

    @Override
    public String serializeData() {
        return books.stream()
                .map(Book::isbn)
                .collect(Collectors.joining(","));
    }
}
