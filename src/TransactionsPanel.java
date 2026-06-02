import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionsPanel extends JPanel {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final FinanceService financeService;
    private final JTextField searchField = new JTextField();
    private final JButton deleteButton = new JButton("Delete Selected");
    private final JButton clearAllButton = new JButton("Clear All");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] { "Date", "Type", "Description", "Amount" },
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);
    private List<Transaction> displayedTransactions = new ArrayList<>();

    public TransactionsPanel(FinanceService financeService) {
        this.financeService = financeService;
        initializePanel();
        loadTransactions(financeService.getAllTransactions());
    }

    private void initializePanel() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchBar = createSearchBar();
        JScrollPane tableScroll = createTableArea();
        JPanel actions = createActionsPanel();

        add(searchBar, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    private JPanel createSearchBar() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));

        JLabel label = new JLabel("Search:");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> performSearch());

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadTransactions(financeService.getAllTransactions());
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(searchButton);
        right.add(clearButton);

        searchField.addActionListener(e -> performSearch());

        panel.add(label, BorderLayout.WEST);
        panel.add(searchField, BorderLayout.CENTER);
        panel.add(right, BorderLayout.EAST);
        return panel;
    }

    private JScrollPane createTableArea() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                deleteButton.setEnabled(table.getSelectedRow() >= 0);
            }
        });

        DefaultTableCellRenderer amountRenderer = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                java.awt.Component component = super.getTableCellRendererComponent(
                        table,
                        value,
                        isSelected,
                        hasFocus,
                        row,
                        column);

                setHorizontalAlignment(SwingConstants.RIGHT);

                int modelRow = table.convertRowIndexToModel(row);
                if (modelRow >= 0 && modelRow < displayedTransactions.size()) {
                    TransactionType type = displayedTransactions.get(modelRow).getType();
                    if (!isSelected) {
                        component.setForeground(type == TransactionType.INCOME
                                ? new Color(22, 163, 74)
                                : new Color(220, 38, 38));
                    }
                }

                return component;
            }
        };

        table.getColumnModel().getColumn(3).setCellRenderer(amountRenderer);

        return new JScrollPane(table);
    }

    private JPanel createActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        deleteButton.setEnabled(false);
        deleteButton.addActionListener(e -> deleteSelectedTransaction());

        clearAllButton.addActionListener(e -> clearAllTransactions());

        panel.add(deleteButton);
        panel.add(clearAllButton);
        return panel;
    }

    private void performSearch() {
        loadTransactions(financeService.searchTransactions(searchField.getText()));
    }

    private void loadTransactions(List<Transaction> transactions) {
        displayedTransactions = new ArrayList<>(transactions);
        tableModel.setRowCount(0);

        for (Transaction transaction : displayedTransactions) {
            tableModel.addRow(new Object[] {
                    transaction.getDate().format(DATE_FORMATTER),
                    transaction.getType(),
                    transaction.getDescription(),
                    String.format(Locale.US, "%.2f", transaction.getAmount())
            });
        }

        deleteButton.setEnabled(false);
    }

    private void deleteSelectedTransaction() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        if (modelRow < 0 || modelRow >= displayedTransactions.size()) {
            return;
        }

        Transaction selectedTransaction = displayedTransactions.get(modelRow);

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete the selected transaction?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        boolean deleted = financeService.deleteTransaction(selectedTransaction.getId());
        if (!deleted) {
            JOptionPane.showMessageDialog(this, "Unable to delete transaction.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        performSearch();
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
        searchField.setText("");
        loadTransactions(financeService.getAllTransactions());
    }
}
