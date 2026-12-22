package finance.ui;

import finance.model.Category;
import finance.model.TransactionType;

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
 * Minimal form for creating income and expense transactions.
 * The panel exposes typed getters so FinanceApplicationGui can build Transaction objects without
 * knowing the individual Swing fields.
 */
public class TransactionFormPanel extends JPanel {
    private final JComboBox<TransactionType> typeBox = new JComboBox<>(
            new TransactionType[]{TransactionType.INCOME, TransactionType.EXPENSE}
    );
    private final JTextField amountField = new JTextField();
    private final JTextField dateField = new JTextField(LocalDate.now().toString());
    private final JComboBox<Category> categoryBox = new JComboBox<>(Category.values());
    private final JTextField descriptionField = new JTextField();

    public TransactionFormPanel(final ActionListener addTransactionListener) {
        super(new GridLayout(2, 6));

        JButton button = new JButton("Add transaction");
        button.addActionListener(addTransactionListener);

        add(new JLabel("Type"));
        add(new JLabel("Amount"));
        add(new JLabel("Date"));
        add(new JLabel("Category"));
        add(new JLabel("Description"));
        add(new JLabel());
        add(typeBox);
        add(amountField);
        add(dateField);
        add(categoryBox);
        add(descriptionField);
        add(button);
    }

    public TransactionType getTransactionType() {
        return (TransactionType) typeBox.getSelectedItem();
    }

    public BigDecimal getAmount() {
        return new BigDecimal(amountField.getText().trim());
    }

    public LocalDate getDate() {
        return LocalDate.parse(dateField.getText().trim());
    }

    public Category getCategory() {
        return (Category) categoryBox.getSelectedItem();
    }

    public String getDescription() {
        return descriptionField.getText().trim();
    }

    public void clear() {
        amountField.setText("");
        dateField.setText(LocalDate.now().toString());
        descriptionField.setText("");
    }
}
