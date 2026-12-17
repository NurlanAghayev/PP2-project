package shelfwise.io;

import shelfwise.model.*;
import shelfwise.service.InventoryManager;
import shelfwise.service.RequestQueue;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.*;

public class StateFileService {

    private static final String SEP = ";";

    public void save(Path file, InventoryManager inv, RequestQueue queue) throws StateFileException {
        List<String> lines = new ArrayList<>();
        lines.add("# ShelfWise save file");
        lines.add("BUDGET" + SEP + inv.getBudget().toPlainString());
        for (Map.Entry<Book, Integer> e : inv.snapshot().entrySet()) {
            Book b = e.getKey();
            lines.add(String.join(SEP, "BOOK", b.isbn(), b.title(), b.author(),
                    b.genre().name(), b.price().toPlainString(), String.valueOf(e.getValue())));
        }
        for (LibraryRequest r : queue.getPendingRequests()) {
            lines.add(String.join(SEP, "REQUEST", r.getType().name(), r.getRequestId(),
                    r.getMemberName(), r.serializeData()));
        }
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (String line : lines) {
                w.write(line);
                w.newLine();
            }
        } catch (IOException ex) {
            throw new StateFileException("Could not write '" + file + "'. Check that the folder exists and can be written to.", ex);
        }
    }

        public void load(Path file, InventoryManager inv, RequestQueue queue) throws StateFileException {
        BigDecimal budget = null;
        Map<String, Book> byIsbn = new LinkedHashMap<>();
        Map<Book, Integer> copies = new LinkedHashMap<>();
        List<LibraryRequest> requests = new ArrayList<>();

        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int n = 0;
            while ((line = r.readLine()) != null) {
                n++;
                line = line.strip();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split(SEP, -1);
                try {
                    switch (p[0]) {
                        case "BUDGET" -> budget = parseMoney(p[1], "budget");
                        case "BOOK" -> {
                            Book b = new Book(p[1], p[2], p[3], Genre.valueOf(p[4]), parseMoney(p[5], "price"));
                            int c = Integer.parseInt(p[6]);
                            if (c < 0) throw new StateFileException("negative copies for '" + p[2] + "'");
                            byIsbn.put(b.isbn(), b);
                            copies.put(b, c);
                        }
                        case "REQUEST" -> requests.add(parseRequest(p, byIsbn));
                        default -> throw new StateFileException("unknown record '" + p[0] + "'");
                    }
                } catch (StateFileException ex) {
                    throw new StateFileException("Line " + n + ": " + ex.getMessage(), ex);
                } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException ex) {

                    throw new StateFileException("Line " + n + ": malformed record (" + line + ")", ex);
                }
            }
        } catch (NoSuchFileException ex) {
            throw new StateFileException("File not found: " + file, ex);
        } catch (IOException ex) {
            throw new StateFileException("Could not read '" + file + "': " + ex.getMessage(), ex);
        }

        if (budget == null) throw new StateFileException("File has no BUDGET line");
        if (copies.isEmpty()) throw new StateFileException("File has no BOOK lines");

        inv.restore(copies, budget);
        queue.clear();
        for (LibraryRequest req : requests) queue.add(req);
        RequestFactory.syncCounter(requests);
    }

    public Path pathOf(String name) throws StateFileException {
        try {
            return Path.of(name);
        } catch (InvalidPathException ex) {
            throw new StateFileException("Invalid file name: " + name, ex);
        }
    }

    private LibraryRequest parseRequest(String[] p, Map<String, Book> byIsbn) throws StateFileException {
        RequestType type = RequestType.valueOf(p[1]);
        String id = p[2];
        String member = p[3];
        return switch (type) {
            case BORROW -> new BorrowRequest(id, member, book(byIsbn, p[4]));
            case RETURN -> {
                int late = Integer.parseInt(p[5]);
                if (late < 0) throw new StateFileException("negative late days");
                yield new ReturnRequest(id, member, book(byIsbn, p[4]), late);
            }
            case RESERVATION -> new ReservationRequest(id, member, book(byIsbn, p[4]));
            case READING_PACK -> {
                List<Book> books = new ArrayList<>();
                for (String isbn : p[4].split(",")) books.add(book(byIsbn, isbn.strip()));
                yield new CourseReadingPackRequest(id, member, books);
            }
        };
    }

    private Book book(Map<String, Book> byIsbn, String isbn) throws StateFileException {
        Book b = byIsbn.get(isbn);
        if (b == null) throw new StateFileException("unknown book ISBN " + isbn);
        return b;
    }

    private BigDecimal parseMoney(String s, String what) throws StateFileException {
        BigDecimal v = new BigDecimal(s.strip());
        if (v.signum() < 0) throw new StateFileException("negative " + what);
        return v;
    }
}
