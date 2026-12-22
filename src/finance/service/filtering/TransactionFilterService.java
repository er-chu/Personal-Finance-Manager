package finance.service.filtering;

import finance.model.Transaction;
import finance.service.sorting.TransactionSortService;

import java.util.ArrayList;
import java.util.List;

/**
 * Selects transactions matching a TransactionFilter to TransactionSortService.
 */
public class TransactionFilterService {
    private final TransactionSortService transactionSortService;

    /**
     * Creates a filter service with the default transaction sorting service.
     */
    public TransactionFilterService() {
        // Filtering owns the selection step, then delegates ordering to the sorting service.
        this.transactionSortService = new TransactionSortService();
    }

    /**
     * Returns transactions that match the filter's category and date interval, sorted by the
     * filter's selected SortType.
     */
    public List<Transaction> apply(final List<Transaction> transactions, final TransactionFilter filter) {
        if (transactions == null) {
            throw new IllegalArgumentException("Transactions cannot be null");
        }
        if (filter == null) {
            throw new IllegalArgumentException("Filter cannot be null");
        }

        List<Transaction> filteredTransactions = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (matchesFilter(transaction, filter)) {
                filteredTransactions.add(transaction);
            }
        }

        return transactionSortService.sort(filteredTransactions, filter.getSortType());
    }

    private boolean matchesFilter(final Transaction transaction, final TransactionFilter filter) {
        return  matchesCategory(transaction, filter) &&
                matchesFromDate(transaction, filter) &&
                matchesToDate(transaction, filter);
    }

    private boolean matchesCategory(final Transaction transaction, final TransactionFilter filter) {
        return filter.getCategory() == null || transaction.getCategory() == filter.getCategory();
    }

    private boolean matchesFromDate(final Transaction transaction, final TransactionFilter filter) {
        return filter.getFromDate() == null || !transaction.getDate().isBefore(filter.getFromDate());
    }

    private boolean matchesToDate(final Transaction transaction, final TransactionFilter filter) {
        return filter.getToDate() == null || !transaction.getDate().isAfter(filter.getToDate());
    }
}
