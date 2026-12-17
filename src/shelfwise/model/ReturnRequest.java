package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public class ReturnRequest extends LibraryRequest {
    private static final BigDecimal DAILY_LATE_FINE = new BigDecimal("0.50");

    private final Book book;
    private final int lateDays;

    public ReturnRequest(String requestId, String memberName, Book book, int lateDays, LocalDateTime createdAt) {
        super(requestId, memberName, createdAt);
        this.book = Objects.requireNonNull(book, "Book must not be null");
        if (lateDays < 0) {
            throw new IllegalArgumentException("Late days cannot be negative");
        }
        this.lateDays = lateDays;
    }

    public ReturnRequest(String requestId, String memberName, Book book, int lateDays) {
        this(requestId, memberName, book, lateDays, LocalDateTime.now());
    }

    public Book getBook() {
        return book;
    }

    public int getLateDays() {
        return lateDays;
    }

    @Override
    public RequestType getType() {
        return RequestType.RETURN;
    }

    @Override
    public Map<Book, Integer> getRequiredCopies() {
        return Collections.emptyMap();
    }

    @Override
    public Map<Book, Integer> getReturnedCopies() {
        return Map.of(book, 1);
    }

    @Override
    public BigDecimal getFee() {
        return DAILY_LATE_FINE.multiply(BigDecimal.valueOf(lateDays));
    }

    @Override
    public String getDetails() {
        if (lateDays == 0) {
            return "\"" + book.title() + "\" (on time)";
        }
        return "\"" + book.title() + "\" (" + lateDays + " days late)";
    }

    @Override
    public String serializeData() {
        return book.isbn() + ";" + lateDays;
    }
}
