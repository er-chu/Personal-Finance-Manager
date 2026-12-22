package finance.model;

/**
 * User-visible transaction kinds.
 * Income and expenses are normal account movements, while transfer is represented by two linked transactions.
 * Transaction uses the type together with TransactionDirection to validate how a row affects balance.
 */
public enum TransactionType {
    INCOME,
    EXPENSE,
    TRANSFER
}
