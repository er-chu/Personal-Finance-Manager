package finance.service.budgeting;

import finance.model.BudgetGoal;
import finance.model.BudgetStatus;
import finance.model.Transaction;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * Evaluates actual expenses against budget goals.
 * It keeps budget calculations outside Account so account objects only need to protect balance
 * and transaction invariants.
 */
public class BudgetService {
    /**
     * Sums expenses that match the budget goal's category and month.
     * Income and transfers are ignored because a budget goal measures spending.
     */
    public BigDecimal calculateSpent(final List<Transaction> transactions, final BudgetGoal budgetGoal) {
        validateInput(transactions, budgetGoal);

        BigDecimal spent = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            if (isRelevantExpense(transaction, budgetGoal)) {
                spent = spent.add(transaction.getAmount());
            }
        }
        return spent;
    }

    /**
     * Compares actual spending with the goal and returns a status object for display or tests.
     */
    public BudgetStatus evaluate(final List<Transaction> transactions, final BudgetGoal budgetGoal) {
        final BigDecimal spent = calculateSpent(transactions, budgetGoal);
        final BigDecimal remaining = budgetGoal.getLimit().subtract(spent);
        final boolean overBudget = spent.compareTo(budgetGoal.getLimit()) > 0;

        return new BudgetStatus(spent, remaining, overBudget);
    }

    private void validateInput(final List<Transaction> transactions, final BudgetGoal budgetGoal) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transactions cannot be null");
        }
        if (budgetGoal == null) {
            throw new IllegalArgumentException("Budget goal cannot be null");
        }
    }

    private boolean isRelevantExpense(final Transaction transaction, final BudgetGoal budgetGoal) {
        if (transaction == null) {
            return false;
        }

        // Budgets compare only real expenses in the same category and month.
        YearMonth transactionMonth = YearMonth.from(transaction.getDate());
        return transaction.isExpense() &&
                transaction.getCategory() == budgetGoal.getCategory() &&
                transactionMonth.equals(budgetGoal.getMonth());
    }
}
