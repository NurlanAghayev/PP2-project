package shelfwise.model;

import java.math.BigDecimal;
import java.util.Objects;

public record Book(String isbn, String title, String author, Genre genre, BigDecimal price) {
    public Book {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN must not be blank");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author must not be blank");
        }
        Objects.requireNonNull(genre, "Genre must not be null");
        Objects.requireNonNull(price, "Price must not be null");
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must not be negative");
        }
    }
}
