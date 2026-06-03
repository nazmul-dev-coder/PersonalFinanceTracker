import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public class FinanceDashboard extends JFrame {
    private static final String CARD_DASHBOARD = "dashboard";
    private static final String CARD_ADD_TRANSACTION = "add_transaction";
    private static final String CARD_TRANSACTIONS = "transactions";
    private static final String CARD_REPORTS = "reports";

    private final FinanceService financeService;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    private final JLabel balanceValueLabel = new JLabel("$0.00");
    private final JLabel incomeValueLabel = new JLabel("$0.00");
    private final JLabel expenseValueLabel = new JLabel("$0.00");

    private final JLabel monthlySummaryLabel = new JLabel("No monthly data yet.");
    private final JTextField searchField = new JTextField();

    private final DefaultTableModel transactionsTableModel = new DefaultTableModel(
            new String[] { "ID", "Date", "Type", "Amount", "Description" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public FinanceDashboard(FinanceService financeService) {
        this.financeService = financeService;
        setupLookAndFeel();
        initializeFrame();
        initializeLayout();
        refreshDataViews();
    }

    private void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private void initializeFrame() {
        setTitle("Personal Finance Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(980, 650));
        setLocationRelativeTo(null);
    }

    private void initializeLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(245, 247, 251));

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createContentArea(), BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(16, 24, 40));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 14, 22, 14));

        JLabel title = new JLabel("Finance Hub");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Tracker Dashboard");
        subtitle.setForeground(new Color(154, 164, 178));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(24));

        sidebar.add(createNavButton("Dashboard", CARD_DASHBOARD));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavButton("Add Transaction", CARD_ADD_TRANSACTION));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavButton("Transactions List", CARD_TRANSACTIONS));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavButton("Reports", CARD_REPORTS));
        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setBackground(new Color(255, 255, 255));
        button.setForeground(new Color(15, 23, 42));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        button.addActionListener(e -> cardLayout.show(cardPanel, cardName));
        return button;
    }

    private JPanel createContentArea() {
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        content.add(createTopBar(), BorderLayout.NORTH);
        content.add(createCardsPanel(), BorderLayout.CENTER);

        return content;
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JPanel summaryRow = new JPanel(new GridLayout(1, 3, 12, 0));
        summaryRow.setOpaque(false);
        summaryRow.add(createSummaryCard("Current Balance", balanceValueLabel, new Color(29, 78, 216)));
        summaryRow.add(createSummaryCard("Total Income", incomeValueLabel, new Color(22, 163, 74)));
        summaryRow.add(createSummaryCard("Total Expense", expenseValueLabel, new Color(220, 38, 38)));

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightActions.setOpaque(false);
        JButton quickAddButton = new JButton("Quick Add Transaction");
        quickAddButton.setFocusPainted(false);
        quickAddButton.setOpaque(true);
        quickAddButton.setContentAreaFilled(true);
        quickAddButton.setBackground(new Color(255, 255, 255));
        quickAddButton.setForeground(new Color(15, 23, 42));
        quickAddButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        quickAddButton.addActionListener(e -> openQuickAddDialog());

        JButton clearAllButton = new JButton("Clear All");
        clearAllButton.setFocusPainted(false);
        clearAllButton.setOpaque(true);
        clearAllButton.setContentAreaFilled(true);
        clearAllButton.setBackground(new Color(255, 255, 255));
        clearAllButton.setForeground(new Color(15, 23, 42));
        clearAllButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(248, 113, 113)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        clearAllButton.addActionListener(e -> clearAllTransactions());

        rightActions.add(quickAddButton);
        rightActions.add(Box.createHorizontalStrut(8));
        rightActions.add(clearAllButton);

        topBar.add(summaryRow, BorderLayout.CENTER);
        topBar.add(rightActions, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 228, 235)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(accentColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createCardsPanel() {
        cardPanel.add(createDashboardCard(), CARD_DASHBOARD);
        cardPanel.add(createAddTransactionCard(), CARD_ADD_TRANSACTION);
        cardPanel.add(createTransactionsCard(), CARD_TRANSACTIONS);
        cardPanel.add(new ReportsPanel(financeService), CARD_REPORTS);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        wrapper.add(cardPanel, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createDashboardCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(new Color(30, 41, 59));

        monthlySummaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        monthlySummaryLabel.setForeground(new Color(71, 85, 105));
        header.add(title, BorderLayout.NORTH);
        header.add(monthlySummaryLabel, BorderLayout.SOUTH);

        JTable recentTable = new JTable(transactionsTableModel);
        recentTable.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(recentTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Recent Transactions"));

        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAddTransactionCard() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(248, 250, 252));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 227, 235)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;

        JTextField amountField = new JTextField();
        JTextField descriptionField = new JTextField();
        JComboBox<TransactionType> typeBox = new JComboBox<>(TransactionType.values());
        JTextField dateField = new JTextField(LocalDate.now().toString());

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Amount"), gbc);
        gbc.gridy = 1;
        form.add(amountField, gbc);

        gbc.gridy = 2;
        form.add(new JLabel("Description"), gbc);
        gbc.gridy = 3;
        form.add(descriptionField, gbc);

        gbc.gridy = 4;
        form.add(new JLabel("Type"), gbc);
        gbc.gridy = 5;
        form.add(typeBox, gbc);

        gbc.gridy = 6;
        form.add(new JLabel("Date (YYYY-MM-DD)"), gbc);
        gbc.gridy = 7;
        form.add(dateField, gbc);

        JButton submit = new JButton("Add Transaction");
        submit.setFocusPainted(false);
        submit.setBackground(new Color(37, 99, 235));
        submit.setForeground(Color.BLACK);
        submit.addActionListener(e -> {
            try {
                double amount = Integer.parseInt(amountField.getText().trim());
                String description = descriptionField.getText();
                TransactionType type = (TransactionType) typeBox.getSelectedItem();
                LocalDate date = LocalDate.parse(dateField.getText().trim());

                financeService.addTransaction(amount, description, type, date);
                amountField.setText("");
                descriptionField.setText("");
                typeBox.setSelectedIndex(0);
                dateField.setText(LocalDate.now().toString());
                refreshDataViews();
                JOptionPane.showMessageDialog(this, "Transaction added successfully.", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                showError("Amount must be a valid integer.");
            } catch (DateTimeParseException ex) {
                showError("Date must be in YYYY-MM-DD format.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        gbc.gridy = 8;
        form.add(submit, gbc);

        panel.add(form);
        return panel;
    }

    private JPanel createTransactionsCard() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(
                e -> refreshTransactionsTable(financeService.searchTransactions(searchField.getText())));
        searchPanel.add(searchButton, BorderLayout.EAST);

        JTable table = new JTable(transactionsTableModel);
        table.setRowHeight(24);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void openQuickAddDialog() {
        JDialog dialog = new JDialog(this, "Quick Add Transaction", true);
        dialog.setSize(420, 270);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JTextField amountField = new JTextField();
        JTextField descriptionField = new JTextField();
        JComboBox<TransactionType> typeBox = new JComboBox<>(TransactionType.values());
        JTextField dateField = new JTextField(LocalDate.now().toString());

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Amount"), gbc);
        gbc.gridy = 1;
        panel.add(amountField, gbc);

        gbc.gridy = 2;
        panel.add(new JLabel("Description"), gbc);
        gbc.gridy = 3;
        panel.add(descriptionField, gbc);

        gbc.gridy = 4;
        panel.add(new JLabel("Type"), gbc);
        gbc.gridy = 5;
        panel.add(typeBox, gbc);

        gbc.gridy = 6;
        panel.add(new JLabel("Date (YYYY-MM-DD)"), gbc);
        gbc.gridy = 7;
        panel.add(dateField, gbc);

        JButton saveButton = new JButton("Save");
        saveButton.setBackground(new Color(20, 141, 101));
        saveButton.setForeground(Color.WHITE);
        saveButton.addActionListener(e -> {
            try {
                double amount = Integer.parseInt(amountField.getText().trim());
                String description = descriptionField.getText();
                TransactionType type = (TransactionType) typeBox.getSelectedItem();
                LocalDate date = LocalDate.parse(dateField.getText().trim());

                financeService.addTransaction(amount, description, type, date);
                refreshDataViews();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                showError("Amount must be a valid integer.");
            } catch (DateTimeParseException ex) {
                showError("Date must be in YYYY-MM-DD format.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        gbc.gridy = 8;
        panel.add(saveButton, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void refreshDataViews() {
        double balance = financeService.getBalance();
        double totalIncome = financeService.getTotalIncome();
        double totalExpense = financeService.getTotalExpense();

        balanceValueLabel.setText(formatCurrency(balance));
        incomeValueLabel.setText(formatCurrency(totalIncome));
        expenseValueLabel.setText(formatCurrency(totalExpense));

        MonthlySummary summary = financeService.getMonthlySummary();
        monthlySummaryLabel.setText("Current month -> Income: " + formatCurrency(summary.getTotalIncome())
                + " | Expense: " + formatCurrency(summary.getTotalExpense())
                + " | Balance: " + formatCurrency(summary.getBalance()));

        refreshTransactionsTable(financeService.getAllTransactions());
        
        // Refresh the ReportsPanel if it's currently loaded
        for (Component comp : cardPanel.getComponents()) {
            if (comp instanceof ReportsPanel) {
                ((ReportsPanel) comp).refreshData();
            }
        }
    }

    private void refreshTransactionsTable(List<Transaction> transactions) {
        transactionsTableModel.setRowCount(0);

        for (Transaction transaction : transactions) {
            transactionsTableModel.addRow(new Object[] {
                    transaction.getId(),
                    transaction.getDate(),
                    transaction.getType(),
                    formatCurrency(transaction.getAmount()),
                    transaction.getDescription()
            });
        }
    }

    private String formatCurrency(double amount) {
        return String.format(Locale.US, "$%,.2f", amount);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private void clearAllTransactions() {
        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete all transactions? This cannot be undone.",
                "Confirm Clear All",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        financeService.clearAllTransactions();
        refreshDataViews();
    }

    public void open() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
