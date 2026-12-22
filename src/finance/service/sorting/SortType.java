package finance.service.sorting;

/**
 * Available transaction ordering choices.
 * The values are used by filters and the GUI to select one TransactionSorter strategy.
 */
public enum SortType {
    CATEGORY_THEN_DATE,
    DATE_ASCENDING,
    DATE_DESCENDING,
    AMOUNT_ASCENDING,
    AMOUNT_DESCENDING
}
