package finance.service.sorting;

import finance.model.Transaction;

import java.util.Comparator;
import java.util.List;

/**
 * Sorts transactions from oldest date to newest date.
 * This is the default chronological order used when no explicit sort type is selected.
 */
public class SortByDateAscending implements TransactionSorter {
    @Override
    public List<Transaction> sort(final List<Transaction> transactions) {
        return copySorted(transactions, Comparator.comparing(Transaction::getDate));
    }
}
