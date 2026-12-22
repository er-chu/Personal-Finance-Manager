package finance.ui;

import finance.model.Category;
import finance.service.filtering.TransactionFilter;
import finance.service.sorting.SortType;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.time.LocalDate;

/**
 * Lets the user build a TransactionFilter from simple fields.
 * Empty date fields mean that no date limit is used.
 */
public class FilterPanel extends JPanel {
    private static final String ALL_CATEGORIES = "All categories";

    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JTextField fromDateField = new JTextField();
    private final JTextField toDateField = new JTextField();
    private final JComboBox<SortType> sortBox = new JComboBox<>(SortType.values());

    public FilterPanel(final ActionListener applyListener, final ActionListener clearListener) {
        super(new GridLayout(2, 6));

        categoryBox.addItem(ALL_CATEGORIES);
        for (Category category : Category.values()) {
            categoryBox.addItem(category.name());
        }

        JButton applyButton = new JButton("Apply filter");
        applyButton.addActionListener(applyListener);
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(clearListener);

        add(new JLabel("Category"));
        add(new JLabel("From date"));
        add(new JLabel("To date"));
        add(new JLabel("Sort"));
        add(new JLabel());
        add(new JLabel());
        add(categoryBox);
        add(fromDateField);
        add(toDateField);
        add(sortBox);
        add(applyButton);
        add(clearButton);
    }

    public TransactionFilter createFilter() {
        return new TransactionFilter(
                getSelectedCategory(),
                parseOptionalDate(fromDateField.getText()),
                parseOptionalDate(toDateField.getText()),
                (SortType) sortBox.getSelectedItem()
        );
    }

    public void clear() {
        categoryBox.setSelectedIndex(0);
        fromDateField.setText("");
        toDateField.setText("");
    }

    private Category getSelectedCategory() {
        if (categoryBox.getSelectedIndex() == 0) {
            return null;
        }
        return Category.valueOf((String) categoryBox.getSelectedItem());
    }

    private LocalDate parseOptionalDate(final String text) {
        String trimmedText = text.trim();
        if (trimmedText.isEmpty()) {
            return null;
        }
        return LocalDate.parse(trimmedText);
    }
}
