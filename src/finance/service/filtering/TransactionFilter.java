package finance.service.filtering;

import java.time.LocalDate;
import finance.model.Category;
import finance.service.sorting.SortType;

/**
 * Value object describing category, date, and sort choices for transaction lists.
 * Null category or date values mean that the corresponding filter limit is disabled.
 * FilterPanel creates this object from user input, and TransactionFilterService applies it to
 * account transaction lists.
 */
public class TransactionFilter {
    private final Category category;
    private final LocalDate fromDate;
    private final LocalDate toDate;
    private final SortType sortType;

    /**
     * Creates a filter with an optional category, optional date interval, and sort order.
     * If no sort order is provided, transactions are sorted by ascending date.
     */
    public TransactionFilter(
            final Category category,
            final LocalDate fromDate,
            final LocalDate toDate,
            final SortType sortType
    ) {
        validateDateInterval(fromDate, toDate);

        this.category = category;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.sortType = sortType == null ? SortType.DATE_ASCENDING : sortType;
    }

    /**
     * Returns the category restriction.
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Returns the first accepted transaction date.
     */
    public LocalDate getFromDate() {
        return fromDate;
    }

    /**
     * Returns the last accepted transaction date.
     */
    public LocalDate getToDate() {
        return toDate;
    }

    public SortType getSortType() {
        return sortType;
    }

    private void validateDateInterval(final LocalDate fromDate, final LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("From date cannot be after to date");
        }
    }
}
