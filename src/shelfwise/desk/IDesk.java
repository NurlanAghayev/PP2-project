package shelfwise.desk;

import shelfwise.exception.LibraryException;
import shelfwise.model.LibraryRequest;
import shelfwise.service.InventoryManager;

/**
 * A processor for library requests. RequestProcessor loops over a list of
 * desks and gives the request to the first one whose canHandle() returns true.
 */
public interface IDesk {

    /** Display name, e.g. "Circulation Desk". */
    String getName();

    /** Does this desk accept this kind of request? */
    boolean canHandle(LibraryRequest r);

    /**
     * Processes the request: updates the inventory and adds the fee to the budget.
     * If anything is missing it throws, and the state is left unchanged.
     */
    void handle(LibraryRequest r, InventoryManager inv) throws LibraryException;
}
