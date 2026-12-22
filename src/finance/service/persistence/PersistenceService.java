package finance.service.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import finance.model.Account;
import finance.model.BudgetGoal;
import finance.model.Category;
import finance.model.Transaction;
import finance.model.TransactionDirection;
import finance.model.TransactionType;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Saves and loads accounts as local JSON.
 * Small saved-data records are used because the model classes protect their fields and invariants.
 */
public class PersistenceService {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Saves the supplied accounts as UTF-8 JSON.
     */
    public void save(final List<Account> accounts, final Path path) throws IOException {
        validateSaveInput(accounts, path);

        List<SavedAccount> savedAccounts = new ArrayList<>();
        for (Account account : accounts) {
            savedAccounts.add(SavedAccount.from(account));
        }

        Files.writeString(path, gson.toJson(savedAccounts), StandardCharsets.UTF_8);
    }

    /**
     * Loads accounts from a JSON file created by save.
     */
    public List<Account> load(final Path path) throws IOException {
        validateLoadInput(path);

        String json = Files.readString(path, StandardCharsets.UTF_8);
        if (json.isBlank()) {
            return new ArrayList<>();
        }

        SavedAccount[] savedAccounts = gson.fromJson(json, SavedAccount[].class);
        List<Account> accounts = new ArrayList<>();
        if (savedAccounts == null) {
            return accounts;
        }

        for (SavedAccount savedAccount : savedAccounts) {
            accounts.add(savedAccount.toAccount());
        }
        return accounts;
    }

    private void validateSaveInput(final List<Account> accounts, final Path path) {
        if (accounts == null) {
            throw new IllegalArgumentException("Accounts cannot be null");
        }
        if (path == null) {
            throw new IllegalArgumentException("Path cannot be null");
        }
        for (Account account : accounts) {
            if (account == null) {
                throw new IllegalArgumentException("Account cannot be null");
            }
        }
    }

    private void validateLoadInput(final Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Path cannot be null");
        }
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("File does not exist: " + path);
        }
    }

    private record SavedAccount(
            UUID id,
            String name,
            List<SavedTransaction> transactions,
            List<SavedBudgetGoal> budgetGoals
    ) {
        private static SavedAccount from(final Account account) {
            List<SavedTransaction> savedTransactions = new ArrayList<>();
            for (Transaction transaction : account.getTransactions()) {
                savedTransactions.add(SavedTransaction.from(transaction));
            }

            List<SavedBudgetGoal> savedBudgetGoals = new ArrayList<>();
            for (BudgetGoal budgetGoal : account.getBudgetGoals()) {
                savedBudgetGoals.add(SavedBudgetGoal.from(budgetGoal));
            }

            return new SavedAccount(account.getId(), account.getName(), savedTransactions, savedBudgetGoals);
        }

        private Account toAccount() {
            Account account = new Account(id, name);

            if (transactions != null) {
                for (SavedTransaction transaction : transactions) {
                    account.recordTransaction(transaction.toTransaction());
                }
            }
            if (budgetGoals != null) {
                for (SavedBudgetGoal budgetGoal : budgetGoals) {
                    account.addBudgetGoal(budgetGoal.toBudgetGoal());
                }
            }

            return account;
        }
    }

    private record SavedTransaction(
            UUID id,
            UUID transferId,
            BigDecimal amount,
            String date,
            String description,
            Category category,
            TransactionType type,
            TransactionDirection direction
    ) {
        private static SavedTransaction from(final Transaction transaction) {
            return new SavedTransaction(
                    transaction.getId(),
                    transaction.getTransferId(),
                    transaction.getAmount(),
                    transaction.getDate().toString(),
                    transaction.getDescription(),
                    transaction.getCategory(),
                    transaction.getType(),
                    transaction.getDirection()
            );
        }

        private Transaction toTransaction() {
            return Transaction.restore(
                    id,
                    amount,
                    LocalDate.parse(date),
                    description,
                    category,
                    type,
                    direction,
                    transferId
            );
        }
    }

    private record SavedBudgetGoal(String name, Category category, BigDecimal limit, String month) {
        private static SavedBudgetGoal from(final BudgetGoal budgetGoal) {
            return new SavedBudgetGoal(
                    budgetGoal.getName(),
                    budgetGoal.getCategory(),
                    budgetGoal.getLimit(),
                    budgetGoal.getMonth().toString()
            );
        }

        private BudgetGoal toBudgetGoal() {
            return new BudgetGoal(name, category, limit, YearMonth.parse(month));
        }
    }
}
