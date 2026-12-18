package shelfwise.desk;

import shelfwise.exception.InsufficientCopiesException;
import shelfwise.exception.LibraryException;
import shelfwise.model.LibraryRequest;
import shelfwise.model.RequestType;
import shelfwise.service.InventoryManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Puts a copy of a book aside for a member. The copy is taken off the shelf
 * and the desk keeps its own list of reservations waiting to be collected.
 */
public class ReservationDesk implements IDesk {

    private final List<String> reservations = new ArrayList<>();

    @Override
    public String getName() {
        return "Reservation Desk";
    }

    @Override
    public boolean canHandle(LibraryRequest r) {
        return r.getType() == RequestType.RESERVATION;
    }

    @Override
    public void handle(LibraryRequest r, InventoryManager inv) throws LibraryException {
        if (!inv.hasCopies(r.getRequiredCopies())) {
            throw new InsufficientCopiesException("nothing left on the shelf to reserve " + r.getDetails());
        }
        inv.removeCopies(r.getRequiredCopies());
        inv.addIncome(r.getFee());
        synchronized (reservations) {
            reservations.add("#" + r.getRequestId() + " " + r.getDetails() + " for " + r.getMemberName());
        }
    }

    /** Copy of the reservations made at this desk. */
    public List<String> getReservations() {
        synchronized (reservations) {
            return List.copyOf(reservations);
        }
    }
}
