package finance.model;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Defines a monthly spending limit for one transaction category.
 * Budget goals are stored on Account and evaluated by BudgetService against the account
 * expense transactions for the selected month.
 */
public class BudgetGoal {
    private final String name;
    private final Category category;
    private final BigDecimal limit;
    private final YearMonth month;

    /**
     * Creates a budget goal with validation of the user-visible name, target category,
     * limit, and month. The limit may be zero, but not negative.
     */
    public BudgetGoal(final String name, final Category category, final BigDecimal limit, final YearMonth month) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Budget name cannot be empty");
        } else if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        } else if (limit == null || limit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Budget limit cannot be negative");
        } else if (month == null) {
            throw new IllegalArgumentException("Budget month cannot be null");
        }

        this.name = name;
        this.category = category;
        this.limit = limit;
        this.month = month;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getLimit() {
        return limit;
    }

    public YearMonth getMonth() {
        return month;
    }

    public boolean hasSameNameAs(final BudgetGoal other) {
        return other != null && name.equalsIgnoreCase(other.name);
    }
}
