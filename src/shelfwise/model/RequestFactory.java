package shelfwise.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class RequestFactory {
    private static final List<String> MEMBER_NAMES = List.of(
            "Aysel M.",
            "Nigar A.",
            "Murad K.",
            "Leyla H.",
            "Tural R.",
            "Kamran V.",
            "Sabina E.",
            "Farid N."
    );

    private static final AtomicInteger counter = new AtomicInteger(1);
    private final List<Book> catalog;

    public RequestFactory(List<Book> catalog) {
        if (catalog == null || catalog.size() < 3) {
            throw new IllegalArgumentException("Catalog must contain at least 3 books");
        }
        this.catalog = List.copyOf(catalog);
    }

    public RequestFactory() {
        this(DefaultCatalog.getBooks());
    }

    public static void syncCounter(int nextIdNumber) {
        counter.updateAndGet(current -> Math.max(current, nextIdNumber));
    }

    public static void syncCounter(List<LibraryRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return;
        }
        int maxId = 0;
        for (LibraryRequest request : requests) {
            if (request == null || request.getRequestId() == null) {
                continue;
            }
            String digits = request.getRequestId().replaceAll("\\D+", "");
            if (!digits.isEmpty()) {
                try {
                    maxId = Math.max(maxId, Integer.parseInt(digits));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (maxId > 0) {
            syncCounter(maxId + 1);
        }
    }

    public LibraryRequest createRandomRequest() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        RequestType[] types = RequestType.values();
        RequestType chosenType = types[random.nextInt(types.length)];
        String requestId = String.format("R-%04d", counter.getAndIncrement());
        String memberName = MEMBER_NAMES.get(random.nextInt(MEMBER_NAMES.size()));

        return switch (chosenType) {
            case BORROW -> new BorrowRequest(requestId, memberName, pickRandomBook(random));
            case RETURN -> new ReturnRequest(requestId, memberName, pickRandomBook(random), random.nextInt(0, 6));
            case RESERVATION -> new ReservationRequest(requestId, memberName, pickRandomBook(random));
            case READING_PACK -> new CourseReadingPackRequest(requestId, memberName, pickRandomPackBooks(random));
        };
    }

    private Book pickRandomBook(ThreadLocalRandom random) {
        return catalog.get(random.nextInt(catalog.size()));
    }

    private List<Book> pickRandomPackBooks(ThreadLocalRandom random) {
        int packSize = random.nextInt(2, 4);
        List<Book> shuffled = new ArrayList<>(catalog);
        Collections.shuffle(shuffled, random);
        return shuffled.subList(0, packSize);
    }
}
