package finance.ui;

import finance.model.Account;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Minimal form for moving money between two accounts.
 * Transfer validation and transaction creation are delegated to TransferService.
 */
public class TransferFormPanel extends JPanel {
    private final JComboBox<String> transferToBox = new JComboBox<>();
    private final JTextField amountField = new JTextField();
    private final JTextField dateField = new JTextField(LocalDate.now().toString());
    private final JTextField noteField = new JTextField();

    public TransferFormPanel(final ActionListener transferListener) {
        super(new GridLayout(2, 5));

        JButton button = new JButton("Transfer");
        button.addActionListener(transferListener);

        add(new JLabel("To account"));
        add(new JLabel("Amount"));
        add(new JLabel("Date"));
        add(new JLabel("Note"));
        add(new JLabel());
        add(transferToBox);
        add(amountField);
        add(dateField);
        add(noteField);
        add(button);
    }

    public void addAccount(final Account account) {
        transferToBox.addItem(account.getName());
    }

    public int getSelectedAccountIndex() {
        return transferToBox.getSelectedIndex();
    }

    public BigDecimal getAmount() {
        return new BigDecimal(amountField.getText().trim());
    }

    public LocalDate getDate() {
        return LocalDate.parse(dateField.getText().trim());
    }

    public String getNote() {
        return noteField.getText().trim();
    }

    public void clear() {
        amountField.setText("");
        dateField.setText(LocalDate.now().toString());
        noteField.setText("");
    }

    public void clearAccounts() {
        transferToBox.removeAllItems();
    }
}
