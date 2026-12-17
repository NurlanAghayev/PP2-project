package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

public class BorrowRequest extends LibraryRequest {
    private static final BigDecimal SERVICE_FEE = new BigDecimal("2.00");

    private final Book book;

    public BorrowRequest(String requestId, String memberName, Book book, LocalDateTime createdAt) {
        super(requestId, memberName, createdAt);
        this.book = Objects.requireNonNull(book, "Book must not be null");
    }

    public BorrowRequest(String requestId, String memberName, Book book) {
        this(requestId, memberName, book, LocalDateTime.now());
    }

    public Book getBook() {
        return book;
    }

    @Override
    public RequestType getType() {
        return RequestType.BORROW;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        return Map.of(book, 1);
    }

    @Override
    public BigDecimal getFee() {
        return SERVICE_FEE;
    }

    @Override
    public String getDetails() {
        return "\"" + book.title() + "\"";
    }

    @Override
    public String serializeData() {
        return book.isbn();
    }
}
