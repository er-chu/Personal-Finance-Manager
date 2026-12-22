package finance.ui;

import finance.model.Account;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;

/**
 * Shows account selection, balance, status, and the small add-account form.
 * FinanceApplicationGui listens to this panel's buttons and selection changes, while the panel
 * only manages Swing widgets and user-entered account names.
 */
public class AccountPanel extends JPanel {
    private final JComboBox<String> accountComboBox = new JComboBox<>();
    private final JLabel balanceLabel = new JLabel();
    private final JLabel statusLabel = new JLabel(" ");
    private final JTextField accountNameField = new JTextField(16);

    public AccountPanel(
            final ActionListener selectionListener,
            final ActionListener addAccountListener,
            final ActionListener saveListener,
            final ActionListener loadListener
    ) {
        super(new BorderLayout());

        accountComboBox.addActionListener(selectionListener);

        JButton addButton = new JButton("Add account");
        addButton.addActionListener(addAccountListener);
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(saveListener);
        saveButton.setMargin(new Insets(2, 8, 2, 8));
        JButton loadButton = new JButton("Load");
        loadButton.addActionListener(loadListener);
        loadButton.setMargin(new Insets(2, 8, 2, 8));

        JPanel accountForm = new JPanel(new BorderLayout(8, 0));
        accountForm.add(new JLabel("Account name"), BorderLayout.WEST);
        accountForm.add(accountNameField, BorderLayout.CENTER);
        accountForm.add(addButton, BorderLayout.EAST);

        JPanel fileButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        fileButtons.add(saveButton);
        fileButtons.add(loadButton);

        JPanel accountSelector = new JPanel(new BorderLayout(4, 0));
        accountSelector.add(accountComboBox, BorderLayout.CENTER);
        accountSelector.add(fileButtons, BorderLayout.EAST);

        JPanel accountStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        accountStatus.add(balanceLabel);
        accountStatus.add(statusLabel);

        JPanel accountControls = new JPanel(new BorderLayout(0, 2));
        accountControls.add(accountSelector, BorderLayout.NORTH);
        accountControls.add(accountStatus, BorderLayout.CENTER);
        accountControls.add(accountForm, BorderLayout.SOUTH);

        add(accountControls, BorderLayout.CENTER);
    }

    public void addAccount(final Account account) {
        accountComboBox.addItem(account.getName());
    }

    public void clearAccounts() {
        accountComboBox.removeAllItems();
    }

    public String getNewAccountName() {
        return accountNameField.getText().trim();
    }

    public int getSelectedAccountIndex() {
        return accountComboBox.getSelectedIndex();
    }

    public void setSelectedAccountIndex(final int selectedIndex) {
        accountComboBox.setSelectedIndex(selectedIndex);
    }

    public void setBalance(final String balanceText) {
        balanceLabel.setText(balanceText);
    }

    public void setStatus(final String statusText) {
        statusLabel.setText(statusText);
    }

    public void clearNewAccountName() {
        accountNameField.setText("");
    }
}
