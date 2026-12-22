package finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Immutable financial event that changes an account balance.
 */
public class Transaction {
    private final UUID id;
    private final UUID transferId;
    private final BigDecimal amount;
    private final LocalDate date;
    private final String description;
    private final Category category;
    private final TransactionType type;
    private final TransactionDirection direction;

    /**
     * Creates a transaction using BigDecimal so monetary values stay exact.
     * Income and expense directions are derived from the transaction type.
     */
    public Transaction(
            final BigDecimal amount,
            final LocalDate date,
            final String description,
            final Category category,
            final TransactionType type
    ) {
        this(UUID.randomUUID(), amount, date, description, category, type, deriveDirection(type), null);
    }

    /**
     * Creates a transaction with explicit direction and transfer linkage metadata.
     * Transfer transactions must provide a shared transfer id for pairing.
     */
    public Transaction(
            final BigDecimal amount,
            final LocalDate date,
            final String description,
            final Category category,
            final TransactionType type,
            final TransactionDirection direction,
            final UUID transferId
    ) {
        this(UUID.randomUUID(), amount, date, description, category, type, direction, transferId);
    }

    /**
     * Recreates a transaction with its original identity when loading saved data.
     */
    public static Transaction restore(
            final UUID id,
            final BigDecimal amount,
            final LocalDate date,
            final String description,
            final Category category,
            final TransactionType type,
            final TransactionDirection direction,
            final UUID transferId
    ) {
        // Used by persistence to restore saved transactions without generating a new id.
        return new Transaction(id, amount, date, description, category, type, direction, transferId);
    }

    private Transaction(
            final UUID id,
            final BigDecimal amount,
            final LocalDate date,
            final String description,
            final Category category,
            final TransactionType type,
            final TransactionDirection direction,
            final UUID transferId
    ) {
        validateRequiredFields(id, amount, date, description, category, type, direction);
        validateTypeDirectionCombination(type, direction);
        validateTransferMetadata(type, transferId);

        this.id = id;
        this.amount = amount;
        this.date = date;
        this.description = description.trim();
        this.category = category;
        this.type = type;
        this.direction = direction;
        this.transferId = transferId;
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public TransactionType getType() {
        return type;
    }

    public TransactionDirection getDirection() {
        return direction;
    }

    /**
     * Returns the shared transfer id, if this transaction is part of a transfer.
     */
    public UUID getTransferId() {
        return transferId;
    }

    /**
     * Returns the amount with a sign suitable for balance calculations.
     */
    public BigDecimal getSignedAmount() {
        return direction == TransactionDirection.IN ? amount : amount.negate();
    }

    public boolean isIncome() {
        return type == TransactionType.INCOME;
    }

    public boolean isExpense() {
        return type == TransactionType.EXPENSE;
    }

    public boolean isTransfer() {
        return type == TransactionType.TRANSFER;
    }

    private static TransactionDirection deriveDirection(final TransactionType type) {
        if (type == null) {
            return null;
        }
        return switch (type) {
            case INCOME -> TransactionDirection.IN;
            case EXPENSE -> TransactionDirection.OUT;
            case TRANSFER -> throw new IllegalArgumentException(
                    "Transfer transactions must declare an explicit direction"
            );
        };
    }

    private void validateRequiredFields(
            final UUID id,
            final BigDecimal amount,
            final LocalDate date,
            final String description,
            final Category category,
            final TransactionType type,
            final TransactionDirection direction
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Transaction id cannot be null");
        } else if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        } else if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        } else if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty");
        } else if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        } else if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null");
        } else if (direction == null) {
            throw new IllegalArgumentException("Transaction direction cannot be null");
        }
    }

    private void validateTransferMetadata(final TransactionType type, final UUID transferId) {
        if (isTransferType(type) && transferId == null) {
            throw new IllegalArgumentException("Transfer transactions must have a transfer id");
        } else if (!isTransferType(type) && transferId != null) {
            throw new IllegalArgumentException("Only transfer transactions may have a transfer id");
        }
    }

    private boolean isTransferType(final TransactionType type) {
        return type == TransactionType.TRANSFER;
    }

    private void validateTypeDirectionCombination(
            final TransactionType type,
            final TransactionDirection direction
    ) {
        switch (type) {
            case INCOME -> {
                if (direction != TransactionDirection.IN) {
                    throw new IllegalArgumentException("Income transactions must use IN direction");
                }
            }
            case EXPENSE -> {
                if (direction != TransactionDirection.OUT) {
                    throw new IllegalArgumentException("Expense transactions must use OUT direction");
                }
            }
            case TRANSFER -> {
                // Both IN and OUT are valid for transfers.
            }
        }
    }

    @Override
    public String toString() {
        return "Transaction{" +
               "id=" + id +
               ", transferId=" + transferId +
               ", amount=" + amount +
               ", date=" + date +
               ", description='" + description + '\'' +
               ", category=" + category +
               ", type=" + type +
               ", direction=" + direction +
               '}';
    }
}
