package shelfwise.desk;

import shelfwise.exception.InsufficientCopiesException;
import shelfwise.exception.LibraryException;
import shelfwise.model.Book;
import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

import java.util.List;
import java.util.Map;

/**
 * Handles course reading packs: several different books at once.
 * All-or-nothing: if even one book is missing, the whole pack is rejected
 * and nothing is removed. The error names every missing book.
 */
public class AcademicServicesDesk implements IDesk {

    @Override
    public String getName() {
        return "Academic Services Desk";
    }

    @Override
    public boolean canHandle(LibraryRequest r) {
        return r.getType() == RequestType.READING_PACK;
    }

    @Override
    public void handle(LibraryRequest r, InventoryManager inv) throws LibraryException {
        Map<Book, Integer> needed = r.getRequiredCopies();

        List<String> missing = needed.entrySet().stream()
                .filter(e -> inv.getCopies(e.getKey()) < e.getValue())
                .map(e -> "'" + e.getKey().title() + "'")
                .sorted()
                .toList();

        if (!missing.isEmpty()) {
            throw new InsufficientCopiesException(
                    "reading pack incomplete, missing " + String.join(", ", missing));
        }
        inv.removeCopies(needed); // re-checks atomically inside InventoryManager
        inv.addIncome(r.getFee());
    }
}
