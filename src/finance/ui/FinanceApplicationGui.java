package finance.ui;

import finance.model.Account;
import finance.model.Transaction;
import finance.service.TransferService;
import finance.service.filtering.TransactionFilter;
import finance.service.logging.ApplicationLogger;
import finance.service.persistence.PersistenceService;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Swing front end for the finance model.
 * The GUI owns the visible Swing components, while Account and service classes handle validation,
 * persistence, transfers, filtering, and transaction calculations.
 */
public class FinanceApplicationGui {
    private static final Logger LOGGER = ApplicationLogger.getLogger();
    private static final Path SAVE_FILE = Path.of(
            System.getProperty("user.home"),
            ".personal-finance-manager",
            "finance-data.json"
    );

    private final List<Account> accounts = new ArrayList<>();
    private final TransferService transferService = new TransferService();
    private final PersistenceService persistenceService = new PersistenceService();

    private final AccountPanel accountPanel = new AccountPanel(
            event -> refreshView(),
            event -> addAccount(),
            event -> saveAccounts(),
            event -> loadAccounts()
    );

    private final TransactionFormPanel transactionFormPanel = new TransactionFormPanel(event -> addTransaction());
    private final TransferFormPanel transferFormPanel = new TransferFormPanel(event -> addTransfer());
    private final FilterPanel filterPanel = new FilterPanel(event -> applyFilter(), event -> clearFilter());
    private final DefaultTableModel transactionModel = new DefaultTableModel(
            new String[]{"Date", "Type", "Direction", "Category", "Description", "Amount"},
            0
    );

    private TransactionFilter activeFilter = null;

    /**
     * Starts the Swing GUI on the event dispatch thread.
     */
    public static void main(final String[] args) {
        SwingUtilities.invokeLater(() -> new FinanceApplicationGui().show());
    }

    /**
     * Builds and shows the main application window.
     */
    private void show() {
        LOGGER.info("Finance GUI started");
        accounts.forEach(this::addAccountToPanels);

        JFrame frame = new JFrame("Finance");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(accountPanel, BorderLayout.NORTH);
        frame.add(new JScrollPane(new JTable(transactionModel)), BorderLayout.CENTER);
        frame.add(createFormPanel(), BorderLayout.SOUTH);

        refreshView();
        frame.setSize(800, 500);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.add(transactionFormPanel);
        panel.add(transferFormPanel);
        panel.add(filterPanel);
        return panel;
    }

    /**
     * Refreshes balance and transaction rows for the currently selected account.
     */
    private void refreshView() {
        Account selectedAccount = getSelectedAccount();
        if (selectedAccount == null) {
            showTransactions(List.of());
            return;
        }

        accountPanel.setBalance("Balance: " + selectedAccount.getBalance());
        showTransactions(getVisibleTransactions(selectedAccount));
    }

    private void showTransactions(final List<Transaction> transactions) {
        transactionModel.setRowCount(0);

        for (Transaction transaction : transactions) {
            transactionModel.addRow(new Object[]{
                    transaction.getDate(),
                    transaction.getType(),
                    transaction.getDirection(),
                    transaction.getCategory(),
                    transaction.getDescription(),
                    transaction.getAmount()
            });
        }
    }

    private List<Transaction> getVisibleTransactions(final Account account) {
        if (activeFilter == null) {
            return account.getTransactions();
        }
        return account.getTransactions(activeFilter);
    }

    private Account getSelectedAccount() {
        return getAccountAt(accountPanel.getSelectedAccountIndex());
    }

    private Account getTransferTargetAccount() {
        return getAccountAt(transferFormPanel.getSelectedAccountIndex());
    }

    private Account getAccountAt(final int selectedIndex) {
        if (selectedIndex < 0 || selectedIndex >= accounts.size()) {
            return null;
        }
        return accounts.get(selectedIndex);
    }

    private void addAccount() {
        String name = accountPanel.getNewAccountName();
        if (name.isEmpty()) {
            return;
        }

        Account account = new Account(name);
        accounts.add(account);
        addAccountToPanels(account);
        accountPanel.setSelectedAccountIndex(accounts.size() - 1);
        accountPanel.clearNewAccountName();
        accountPanel.setStatus("Added account");
        LOGGER.info("Account created: " + name);
    }

    private void addAccountToPanels(final Account account) {
        accountPanel.addAccount(account);
        transferFormPanel.addAccount(account);
    }

    private void reloadAccountPanels() {
        accountPanel.clearAccounts();
        transferFormPanel.clearAccounts();
        accounts.forEach(this::addAccountToPanels);
    }

    private void addTransaction() {
        Account account = getSelectedAccount();
        if (account == null) {
            return;
        }

        try {
            account.addTransaction(
                    transactionFormPanel.getTransactionType(),
                    transactionFormPanel.getAmount(),
                    transactionFormPanel.getDate(),
                    transactionFormPanel.getDescription(),
                    transactionFormPanel.getCategory()
            );

            transactionFormPanel.clear();
            accountPanel.setStatus("Added transaction");
            LOGGER.info("Transaction added to account: " + account.getName());
            refreshView();
        } catch (RuntimeException exception) {
            LOGGER.log(Level.WARNING, "Could not add transaction", exception);
            accountPanel.setStatus(exception.getMessage());
        }
    }

    private void addTransfer() {
        Account from = getSelectedAccount();
        Account to = getTransferTargetAccount();
        if (from == null || to == null) {
            return;
        }

        try {
            transferService.transfer(
                    from,
                    to,
                    transferFormPanel.getAmount(),
                    transferFormPanel.getDate(),
                    transferFormPanel.getNote()
            );

            transferFormPanel.clear();
            accountPanel.setStatus("Added transfer");
            LOGGER.info("Transfer added from " + from.getName() + " to " + to.getName());
            refreshView();
        } catch (RuntimeException exception) {
            LOGGER.log(Level.WARNING, "Could not add transfer", exception);
            accountPanel.setStatus(exception.getMessage());
        }
    }

    private void applyFilter() {
        try {
            activeFilter = filterPanel.createFilter();
            accountPanel.setStatus("Filter applied");
            LOGGER.info("Transaction filter applied");
            refreshView();
        } catch (RuntimeException exception) {
            LOGGER.log(Level.WARNING, "Could not apply filter", exception);
            accountPanel.setStatus(exception.getMessage());
        }
    }

    private void clearFilter() {
        activeFilter = null;
        filterPanel.clear();
        accountPanel.setStatus("Filter cleared");
        LOGGER.info("Transaction filter cleared");
        refreshView();
    }

    private void saveAccounts() {
        try {
            Files.createDirectories(SAVE_FILE.getParent());
            persistenceService.save(accounts, SAVE_FILE);
            accountPanel.setStatus("Saved to " + SAVE_FILE);
            LOGGER.info("Accounts saved to " + SAVE_FILE);
        } catch (IOException | RuntimeException exception) {
            LOGGER.log(Level.WARNING, "Could not save accounts", exception);
            accountPanel.setStatus(exception.getMessage());
        }
    }

    private void loadAccounts() {
        try {
            List<Account> loadedAccounts = persistenceService.load(SAVE_FILE);
            accounts.clear();
            accounts.addAll(loadedAccounts);
            activeFilter = null;
            filterPanel.clear();
            reloadAccountPanels();
            accountPanel.setStatus("Loaded from " + SAVE_FILE);
            LOGGER.info("Accounts loaded from " + SAVE_FILE);
            refreshView();
        } catch (IOException | RuntimeException exception) {
            LOGGER.log(Level.WARNING, "Could not load accounts", exception);
            accountPanel.setStatus(exception.getMessage());
        }
    }

}
