package finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import finance.service.filtering.TransactionFilter;
import finance.service.filtering.TransactionFilterService;

/**
 * Represents one finance account and protects its balance and transaction invariants.
 */
public class Account {
    private final UUID id;
    private final String name;

    private final List<Transaction> transactions;
    private final List<BudgetGoal> budgetGoals;
    private final TransactionFilterService transactionFilterService;

    /**
     * Creates a new account with an automatically generated UUID.
     * Using a stable identifier makes the account easier to store and reference later.
     */
    public Account(final String name) {
        this(UUID.randomUUID(), name);
    }

    /**
     * Creates a new account with an explicit UUID.
     * This is useful when account identity must stay stable across saves and loads.
     */
    public Account(final UUID id, final String name) {
        if (id == null) {
            throw new IllegalArgumentException("Account id cannot be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Account name cannot be empty");
        }

        this.id = id;
        this.name = name;
        this.transactions = new ArrayList<>();
        this.budgetGoals = new ArrayList<>();
        this.transactionFilterService = new TransactionFilterService();
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Adds an income transaction that increases this account's balance.
     */
    public void addIncome(
            final BigDecimal amount,
            final LocalDate date,
            final String description,
            final Category category
    ) {
        applyTransaction(new Transaction(amount, date, description, category, TransactionType.INCOME));
    }

    /**
     * Adds an expense transaction after checking that the account balance will not become negative.
     */
    public void addExpense(
            final BigDecimal amount,
            final LocalDate date,
            final String description,
            final Category category
    ) {
        applyTransaction(new Transaction(amount, date, description, category, TransactionType.EXPENSE));
    }

    /**
     * Adds a normal income or expense transaction based on the given type.
     */
    public void addTransaction(
            final TransactionType type,
            final BigDecimal amount,
            final LocalDate date,
            final String description,
            final Category category
    ) {
        if (type == TransactionType.INCOME) {
            addIncome(amount, date, description, category);
        } else if (type == TransactionType.EXPENSE) {
            addExpense(amount, date, description, category);
        } else {
            throw new IllegalArgumentException("Only income and expense transactions can be added directly");
        }
    }

    /**
     * Registers one side of a transfer.
     */
    public void registerTransfer(final Transaction transaction) {
        validateTransactionNotNull(transaction);
        if (!transaction.isTransfer()) {
            throw new IllegalArgumentException("Only transfer transactions may be registered through this method");
        }

        applyTransaction(transaction);
    }

    /**
     * Restores a previously created transaction, primarily when loading saved data.
     */
    public void recordTransaction(final Transaction transaction) {
        validateTransactionNotNull(transaction);
        applyTransaction(transaction);
    }

    private void applyTransaction(final Transaction transaction) {
        validateTransactionNotNull(transaction);

        final BigDecimal projectedBalance = getBalance().add(transaction.getSignedAmount());
        if (projectedBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Transaction would result in a negative account balance");
        }

        transactions.add(transaction);
    }

    private void validateTransactionNotNull(final Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
    }

    /**
     * Returns a copy of all transactions in order.
     */
    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    /**
     * Returns account transactions after applying filtering and sorting.
     */
    public List<Transaction> getTransactions(final TransactionFilter filter) {
        return transactionFilterService.apply(transactions, filter);
    }

    /**
     * Adds a named budget goal to this account.
     */
    public void addBudgetGoal(final BudgetGoal budgetGoal) {
        if (budgetGoal == null) {
            throw new IllegalArgumentException("Budget goal cannot be null");
        }
        validateUniqueBudgetGoalName(budgetGoal);
        budgetGoals.add(budgetGoal);
    }

    private void validateUniqueBudgetGoalName(final BudgetGoal budgetGoal) {
        for (BudgetGoal existingBudgetGoal : budgetGoals) {
            if (existingBudgetGoal.hasSameNameAs(budgetGoal)) {
                throw new IllegalArgumentException("Budget goal name must be unique within an account");
            }
        }
    }

    /**
     * Returns a copy of this account's budget goals.
     */
    public List<BudgetGoal> getBudgetGoals() {
        return new ArrayList<>(budgetGoals);
    }

    /**
     * Calculates the current balance using exact decimal arithmetic.
     */
    public BigDecimal getBalance() {
        BigDecimal balance = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            balance = balance.add(transaction.getSignedAmount());
        }
        return balance;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Account account)) {
            return false;
        }
        return id.equals(account.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Account{" +
            "id=" + id +
            ", name='" + name + '\'' +
            ", balance=" + getBalance() +
            ", transactions=" + transactions.size() +
            ", budgetGoals=" + budgetGoals.size() +
            '}';
    }
}
