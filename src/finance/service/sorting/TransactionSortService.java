package finance.service.sorting;

import finance.model.Transaction;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Delegates sorting to small strategy classes selected by SortType.
 */
public class TransactionSortService {
    private final Map<SortType, TransactionSorter> sorters;

    /**
     * Creates a sort service and registers all available sort strategies.
     */
    public TransactionSortService() {
        sorters = new EnumMap<>(SortType.class);
        sorters.put(SortType.CATEGORY_THEN_DATE, new SortByCategoryThenDate());
        sorters.put(SortType.DATE_ASCENDING, new SortByDateAscending());
        sorters.put(SortType.DATE_DESCENDING, new SortByDateDescending());
        sorters.put(SortType.AMOUNT_ASCENDING, new SortByAmountAscending());
        sorters.put(SortType.AMOUNT_DESCENDING, new SortByAmountDescending());
    }

    /**
     * Returns a sorted copy of the supplied transactions.
     * The original list is left untouched by the strategy implementations.
     */
    public List<Transaction> sort(final List<Transaction> transactions, final SortType sortType) {
        validateInput(transactions, sortType);

        TransactionSorter sorter = sorters.get(sortType);
        if (sorter == null) {
            throw new IllegalArgumentException("Unsupported sort type: " + sortType);
        }

        return sorter.sort(transactions);
    }

    private void validateInput(final List<Transaction> transactions, final SortType sortType) {
        String missingArgument = null;
        if (transactions == null) {
            missingArgument = "Transactions";
        } else if (sortType == null) {
            missingArgument = "Sort type";
        }

        if (missingArgument != null) {
            throw new IllegalArgumentException(missingArgument + " cannot be null");
        }
    }
}
