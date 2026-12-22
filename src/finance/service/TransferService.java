package finance.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import finance.model.Account;
import finance.model.Category;
import finance.model.Transaction;
import finance.model.TransactionDirection;
import finance.model.TransactionType;

/**
 * Creates linked transfer transactions between two accounts.
 */
public class TransferService {
    /**
     * Creates linked transfer transactions between two accounts.
     * The service keeps transfer construction outside Account because a transfer affects two accounts
     * and must create one outgoing and one incoming transaction with the same transfer id.
     */
    public void transfer(
            final Account from,
            final Account to,
            final BigDecimal amount,
            final LocalDate date,
            final String note
    ) {
        validateTransferInput(from, to, amount, date, note);

        final UUID transferId = UUID.randomUUID();
        final String normalizedNote = note.trim();
        final String fromDescription = "Transfer to " + to.getName() + ": " + normalizedNote;
        final String toDescription = "Transfer from " + from.getName() + ": " + normalizedNote;

        final Transaction outgoing = new Transaction(
                amount,
                date,
                fromDescription,
                Category.TRANSFER,
                TransactionType.TRANSFER,
                TransactionDirection.OUT,
                transferId
        );
        final Transaction incoming = new Transaction(
                amount,
                date,
                toDescription,
                Category.TRANSFER,
                TransactionType.TRANSFER,
                TransactionDirection.IN,
                transferId
        );

        from.registerTransfer(outgoing);
        to.registerTransfer(incoming);
    }

    private void validateTransferInput(
            final Account from,
            final Account to,
            final BigDecimal amount,
            final LocalDate date,
            final String note
    ) {
        if (from == null) {
            throw new IllegalArgumentException("From account cannot be null");
        } else if (to == null) {
            throw new IllegalArgumentException("To account cannot be null");
        } else if (from.equals(to)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        } else if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than 0");
        } else if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds for transfer");
        } else if (date == null) {
            throw new IllegalArgumentException("Transfer date cannot be null");
        } else if (note == null || note.isBlank()) {
            throw new IllegalArgumentException("Transfer note cannot be empty");
        }
    }
}
