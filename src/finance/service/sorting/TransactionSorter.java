package finance.service.sorting;

import finance.model.Transaction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Interface for adding new transaction ordering rules.
 */
public interface TransactionSorter {
    /**
     * Returns a sorted copy of the supplied transaction list.
     */
    List<Transaction> sort(List<Transaction> transactions);

    /**
     * Copies the list before sorting so stored account transaction order is not changed.
     */
    default List<Transaction> copySorted(final List<Transaction> transactions, final Comparator<Transaction> comparator) {
        List<Transaction> sortedTransactions = new ArrayList<>(transactions);
        sortedTransactions.sort(comparator);
        return sortedTransactions;
    }
}
