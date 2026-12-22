package finance.service.sorting;

import finance.model.Transaction;

import java.util.Comparator;
import java.util.List;

/**
 * Sorts transactions from the smallest amount to the largest amount.
 * The original list is copied before sorting so callers can keep their stored transaction order.
 */
public class SortByAmountAscending implements TransactionSorter {
    @Override
    public List<Transaction> sort(final List<Transaction> transactions) {
        return copySorted(transactions, Comparator.comparing(Transaction::getAmount));
    }
}
