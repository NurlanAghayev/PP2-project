package shelfwise.exception;

import java.math.BigDecimal;

/**
 * Thrown when an order would cost more than the current budget.
 */
public class InsufficientBudgetException extends LibraryException {

    private final BigDecimal required;
    private final BigDecimal available;

    public InsufficientBudgetException(BigDecimal required, BigDecimal available) {
        super("Not enough budget: need $" + required + ", have $" + available);
        this.required = required;
        this.available = available;
    }

    public BigDecimal getRequired() {
        return required;
    }

    public BigDecimal getAvailable() {
        return available;
    }
}
