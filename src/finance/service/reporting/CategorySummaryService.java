package finance.service.reporting;

import finance.model.Category;
import finance.model.Transaction;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Report logic is separated from Account so more summaries can be added without changing the model.
 */
public class CategorySummaryService {
    /**
     * Groups income and expenses by category, ignoring transfers.
     * Transfers do not represent profit or spending, so they are excluded from category totals.
     */
    public Map<Category, CategorySummary> summarizeByCategory(final List<Transaction> transactions) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transactions cannot be null");
        }

        Map<Category, BigDecimal> incomeByCategory = new EnumMap<>(Category.class);
        Map<Category, BigDecimal> expensesByCategory = new EnumMap<>(Category.class);

        for (Transaction transaction : transactions) {
            addTransactionAmount(transaction, incomeByCategory, expensesByCategory);
        }

        return createSummaries(incomeByCategory, expensesByCategory);
    }

    private void addTransactionAmount(
            final Transaction transaction,
            final Map<Category, BigDecimal> incomeByCategory,
            final Map<Category, BigDecimal> expensesByCategory
    ) {
        if (transaction.isIncome()) {
            addAmount(incomeByCategory, transaction);
        } else if (transaction.isExpense()) {
            addAmount(expensesByCategory, transaction);
        }
    }

    private void addAmount(final Map<Category, BigDecimal> amountsByCategory, final Transaction transaction) {
        amountsByCategory.merge(transaction.getCategory(), transaction.getAmount(), BigDecimal::add);
    }

    private Map<Category, CategorySummary> createSummaries(
            final Map<Category, BigDecimal> incomeByCategory,
            final Map<Category, BigDecimal> expensesByCategory
    ) {
        Map<Category, CategorySummary> summaries = new EnumMap<>(Category.class);

        for (Category category : Category.values()) {
            BigDecimal income = incomeByCategory.getOrDefault(category, BigDecimal.ZERO);
            BigDecimal expenses = expensesByCategory.getOrDefault(category, BigDecimal.ZERO);

            if (hasAnyAmount(income, expenses)) {
                summaries.put(category, new CategorySummary(category, income, expenses));
            }
        }

        return summaries;
    }

    private boolean hasAnyAmount(final BigDecimal income, final BigDecimal expenses) {
        return income.compareTo(BigDecimal.ZERO) > 0 || expenses.compareTo(BigDecimal.ZERO) > 0;
    }
}
