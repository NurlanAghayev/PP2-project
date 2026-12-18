package shelfwise.desk;

import shelfwise.exception.LibraryException;
import shelfwise.exception.UnknownBookException;
import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

import java.util.EnumSet;
import java.util.Set;

/**
 * Handles day-to-day lending: borrows (copy leaves the shelf, service fee)
 * and returns (copy comes back, late fine is charged).
 */
public class CirculationDesk implements IDesk {

    private static final Set<RequestType> HANDLED = EnumSet.of(RequestType.BORROW, RequestType.RETURN);

    @Override
    public String getName() {
        return "Circulation Desk";
    }

    @Override
    public boolean canHandle(LibraryRequest r) {
        return HANDLED.contains(r.getType());
    }

    @Override
    public void handle(LibraryRequest r, InventoryManager inv) throws LibraryException {
        // Check returned books exist BEFORE removing anything, so nothing changes on failure.
        for (var book : r.getReturnedCopies().keySet()) {
            if (!inv.contains(book)) {
                throw new UnknownBookException("'" + book.title() + "' is not in the catalog");
            }
        }
        // Borrow -> required copies leave the shelf (validated inside removeCopies).
        if (!r.getRequiredCopies().isEmpty()) {
            inv.removeCopies(r.getRequiredCopies());
        }
        // Return -> the copy goes back on the shelf.
        if (!r.getReturnedCopies().isEmpty()) {
            inv.addCopies(r.getReturnedCopies());
        }
        inv.addIncome(r.getFee()); // borrow fee, or late fine (0 if on time)
    }
}
