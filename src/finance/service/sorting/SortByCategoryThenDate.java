package finance.service.sorting;

import finance.model.Transaction;

import java.util.Comparator;
import java.util.List;

/**
 * Groups transactions by category and orders each category by date.
 * This gives reports and filtered account views a predictable order when the user wants to compare
 * transactions within the same spending area.
 */
public class SortByCategoryThenDate implements TransactionSorter {
    @Override
    public List<Transaction> sort(final List<Transaction> transactions) {
        return copySorted(transactions, Comparator.comparing(Transaction::getCategory).thenComparing(Transaction::getDate));
    }
}
