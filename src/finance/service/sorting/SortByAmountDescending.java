package finance.service.sorting;

import finance.model.Transaction;

import java.util.Comparator;
import java.util.List;

/**
 * Sorts transactions from the largest amount to the smallest amount.
 * The sorter compares the absolute transaction amount, not the signed balance effect, so income
 * and expense rows are ordered by their visible amount.
 */
public class SortByAmountDescending implements TransactionSorter {
    @Override
    public List<Transaction> sort(final List<Transaction> transactions) {
        return copySorted(transactions, Comparator.comparing(Transaction::getAmount).reversed());
    }
}
