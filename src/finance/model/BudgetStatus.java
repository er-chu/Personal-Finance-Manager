package finance.model;

import java.math.BigDecimal;

/**
 * Immutable result from evaluating one budget goal against actual transactions.
 * BudgetService returns this object so callers can display spent amount, remaining amount, and
 * whether the goal has been exceeded without repeating budget calculations.
 */
public class BudgetStatus {
    private final BigDecimal spent;
    private final BigDecimal remaining;
    private final boolean overBudget;

    /**
     * Creates a budget evaluation result. Remaining may be negative when spending is over the limit.
     */
    public BudgetStatus(
            final BigDecimal spent,
            final BigDecimal remaining,
            final boolean overBudget
    ) {
        if (spent == null) {
            throw new IllegalArgumentException("Spent amount cannot be null");
        } else if (remaining == null) {
            throw new IllegalArgumentException("Remaining amount cannot be null");
        }

        this.spent = spent;
        this.remaining = remaining;
        this.overBudget = overBudget;
    }

    public BigDecimal getSpent() {
        return spent;
    }

    public BigDecimal getRemaining() {
        return remaining;
    }

    public boolean isOverBudget() {
        return overBudget;
    }
}
