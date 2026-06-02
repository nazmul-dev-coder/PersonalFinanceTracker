import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AddTransactionDialog extends JDialog {
    private final FinanceService financeService;
    private final Runnable onSaved;

    private final JTextField amountField = new JTextField();
    private final JRadioButton incomeRadio = new JRadioButton("Income");
    private final JRadioButton expenseRadio = new JRadioButton("Expense");
    private final JTextField descriptionField = new JTextField();
    private final JTextField dateField = new JTextField(LocalDate.now().toString());

    public AddTransactionDialog(JFrame parent, FinanceService financeService, Runnable onSaved) {
        super(parent, "Add Transaction", true);
        this.financeService = financeService;
        this.onSaved = onSaved;

        initializeDialog();
        initializeLayout();
    }

    private void initializeDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(520, 320);
        setLocationRelativeTo(getParent());
        setResizable(false);
    }

    private void initializeLayout() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 227, 235)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(incomeRadio);
        typeGroup.add(expenseRadio);
        incomeRadio.setSelected(true);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        typePanel.add(incomeRadio);
        typePanel.add(expenseRadio);

        addFormRow(formPanel, gbc, 0, "Amount", amountField);
        addFormRow(formPanel, gbc, 1, "Type", typePanel);
        addFormRow(formPanel, gbc, 2, "Description", descriptionField);
        addFormRow(formPanel, gbc, 3, "Date (YYYY-MM-DD)", dateField);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        JButton saveButton = new JButton("Save");
        saveButton.setFocusPainted(false);
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        saveButton.addActionListener(e -> saveTransaction());

        actionPanel.add(cancelButton);
        actionPanel.add(saveButton);

        root.add(formPanel, BorderLayout.CENTER);
        root.add(actionPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label + ":"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void saveTransaction() {
        try {
            double amount = Integer.parseInt(amountField.getText().trim());
            String description = descriptionField.getText();
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            TransactionType type = incomeRadio.isSelected() ? TransactionType.INCOME : TransactionType.EXPENSE;

            financeService.addTransaction(amount, description, type, date);

            if (onSaved != null) {
                onSaved.run();
            }

            dispose();
        } catch (NumberFormatException ex) {
            showValidationError("Amount must be a valid integer.");
        } catch (DateTimeParseException ex) {
            showValidationError("Date must be in YYYY-MM-DD format.");
        } catch (IllegalArgumentException ex) {
            showValidationError(ex.getMessage());
        }
    }

    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}
