package finance.model;

/**
 * Describes whether a transaction increases or decreases an account balance.
 * Income transactions use IN, expenses use OUT, and transfers use either direction depending on
 * which account owns the transaction row.
 */
public enum TransactionDirection {
    IN,
    OUT
}
