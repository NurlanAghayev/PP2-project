package shelfwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public abstract class LibraryRequest {
    private final String requestId;
    private final String memberName;
    private final LocalDateTime createdAt;

    protected LibraryRequest(String requestId, String memberName, LocalDateTime createdAt) {
        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException("Request ID must not be blank");
        }
        if (memberName == null || memberName.isBlank()) {
            throw new IllegalArgumentException("Member name must not be blank");
        }
        this.requestId = requestId;
        this.memberName = memberName;
        this.createdAt = Objects.requireNonNull(createdAt, "Creation time must not be null");
    }

    protected LibraryRequest(String requestId, String memberName) {
        this(requestId, memberName, LocalDateTime.now());
    }

    public String getRequestId() {
        return requestId;
    }

    public String getMemberName() {
        return memberName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public abstract RequestType getType();

    public abstract Map<Book, Integer> getRequiredCopies();

    public Map<Book, Integer> getReturnedCopies() {
        return Collections.emptyMap();
    }

    public abstract BigDecimal getFee();

    public abstract String getDetails();

    public abstract String serializeData();

    @Override
    public String toString() {
        return "#" + requestId + " " + getType().name() + " " + memberName + " " + getDetails();
    }
}
