package finance.service.reporting;

import finance.model.Category;

import java.math.BigDecimal;

/**
 * Immutable result object for one category in a financial report.
 */
public class CategorySummary {
    private final Category category;
    private final BigDecimal income;
    private final BigDecimal expenses;

    /**
     * Creates a summary row for one category.
    */
    public CategorySummary(final Category category, final BigDecimal income, final BigDecimal expenses) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        if (income == null) {
            throw new IllegalArgumentException("Income cannot be null");
        }
        if (expenses == null) {
            throw new IllegalArgumentException("Expenses cannot be null");
        }

        this.category = category;
        this.income = income;
        this.expenses = expenses;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getIncome() {
        return income;
    }

    public BigDecimal getExpenses() {
        return expenses;
    }

    /**
     * Returns income minus expenses for the category.
     */
    public BigDecimal getNetAmount() {
        return income.subtract(expenses);
    }
}
