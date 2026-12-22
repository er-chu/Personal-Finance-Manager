package finance.service.sorting;

import finance.model.Transaction;

import java.util.Comparator;
import java.util.List;

/**
 * Sorts transactions from newest date to oldest date.
 * This strategy is used through TransactionSortService when the user wants the latest
 * transactions first in account views or filtered lists.
 */
public class SortByDateDescending implements TransactionSorter {
    @Override
    public List<Transaction> sort(final List<Transaction> transactions) {
        return copySorted(transactions, Comparator.comparing(Transaction::getDate).reversed());
    }
}
