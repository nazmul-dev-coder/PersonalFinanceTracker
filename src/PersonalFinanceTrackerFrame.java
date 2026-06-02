import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PersonalFinanceTrackerFrame extends JFrame {
    private final FinanceService financeService;

    private final JTextField amountField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final JComboBox<TransactionType> typeCombo = new JComboBox<>(TransactionType.values());
    private final JTextField dateField = new JTextField(LocalDate.now().toString());

    private final JLabel incomeLabel = new JLabel("Income: 0.00");
    private final JLabel expenseLabel = new JLabel("Expense: 0.00");
    private final JLabel balanceLabel = new JLabel("Balance: 0.00");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] { "ID", "Date", "Type", "Amount", "Description" },
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public PersonalFinanceTrackerFrame(FinanceService financeService) {
        this.financeService = financeService;
        setupLookAndFeel();
        initializeFrame();
        initializeContent();
        refreshUI();
    }

    private void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private void initializeFrame() {
        setTitle("Personal Finance Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));
    }

    private void initializeContent() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        root.add(createHeaderPanel(), BorderLayout.NORTH);
        root.add(createTablePanel(), BorderLayout.CENTER);
        root.add(createFormPanel(), BorderLayout.SOUTH);

        add(root, BorderLayout.CENTER);
        pack();
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 12));
        panel.add(createSummaryCard(incomeLabel, new Color(24, 140, 80)));
        panel.add(createSummaryCard(expenseLabel, new Color(183, 28, 28)));
        panel.add(createSummaryCard(balanceLabel, new Color(13, 71, 161)));
        return panel;
    }

    private JPanel createSummaryCard(JLabel label, Color color) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(color.darker());

        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTablePanel() {
        JTable transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(24);
        transactionTable.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Transactions"));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Add Transaction"));

        panel.add(new JLabel("Amount:"));
        panel.add(amountField);
        panel.add(new JLabel("Description:"));
        panel.add(descriptionField);

        panel.add(new JLabel("Type:"));
        panel.add(typeCombo);
        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);

        JButton addButton = new JButton("Add Transaction");
        addButton.addActionListener(e -> handleAddTransaction());
        panel.add(addButton);

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearInputFields());
        panel.add(clearButton);

        return panel;
    }

    private void handleAddTransaction() {
        try {
            double amount = Integer.parseInt(amountField.getText().trim());
            String description = descriptionField.getText();
            TransactionType type = (TransactionType) typeCombo.getSelectedItem();
            LocalDate date = LocalDate.parse(dateField.getText().trim());

            financeService.addTransaction(amount, description, type, date);
            clearInputFields();
            refreshUI();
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

    private void clearInputFields() {
        amountField.setText("");
        descriptionField.setText("");
        typeCombo.setSelectedIndex(0);
        dateField.setText(LocalDate.now().toString());
    }

    private void refreshUI() {
        tableModel.setRowCount(0);
        for (Transaction transaction : financeService.getAllTransactions()) {
            tableModel.addRow(new Object[] {
                    transaction.getId(),
                    transaction.getDate(),
                    transaction.getType(),
                    transaction.getAmount(),
                    transaction.getDescription()
            });
        }

        incomeLabel.setText("Income: " + financeService.getTotalIncome());
        expenseLabel.setText("Expense: " + financeService.getTotalExpense());
        balanceLabel.setText("Balance: " + financeService.getBalance());
    }

    public void open() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
