import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.Locale;

public class ReportsPanel extends JPanel {
    private final FinanceService financeService;

    private final JLabel incomeValueLabel = new JLabel("$0.00", SwingConstants.CENTER);
    private final JLabel expenseValueLabel = new JLabel("$0.00", SwingConstants.CENTER);
    private final JLabel balanceValueLabel = new JLabel("$0.00", SwingConstants.CENTER);

    private final IncomeExpenseComparisonPanel comparisonPanel = new IncomeExpenseComparisonPanel();

    public ReportsPanel(FinanceService financeService) {
        this.financeService = financeService;
        initializePanel();
        refreshData();
    }

    private void initializePanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.add(createSummaryCards(), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Reports");
        refreshButton.addActionListener(e -> refreshData());
        top.add(refreshButton, BorderLayout.EAST);

        JPanel charts = new JPanel(new GridLayout(1, 1, 12, 12));
        charts.add(wrapChartCard("Income vs Expense", comparisonPanel));

        add(top, BorderLayout.NORTH);
        add(charts, BorderLayout.CENTER);
    }

    private JPanel createSummaryCards() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 10));

        cards.add(createSummaryCard("Monthly Income", incomeValueLabel, new Color(22, 163, 74)));
        cards.add(createSummaryCard("Monthly Expense", expenseValueLabel, new Color(220, 38, 38)));
        cards.add(createSummaryCard("Monthly Balance", balanceValueLabel, new Color(37, 99, 235)));

        return cards;
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel, Color valueColor) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 228, 235)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(valueColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel wrapChartCard(String title, JPanel content) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 228, 235)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(new Color(30, 41, 59));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    public void refreshData() {
        MonthlySummary summary = financeService.getMonthlySummary();

        incomeValueLabel.setText(formatCurrency(summary.getTotalIncome()));
        expenseValueLabel.setText(formatCurrency(summary.getTotalExpense()));
        balanceValueLabel.setText(formatCurrency(summary.getBalance()));

        comparisonPanel.setData(summary.getTotalIncome(), summary.getTotalExpense());
    }

    private String formatCurrency(double amount) {
        return String.format(Locale.US, "$%,.2f", amount);
    }

    private static class IncomeExpenseComparisonPanel extends JPanel {
        private double income;
        private double expense;

        public IncomeExpenseComparisonPanel() {
            setBackground(Color.WHITE);
        }

        public void setData(double income, double expense) {
            this.income = Math.max(0, income);
            this.expense = Math.max(0, expense);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int centerX = width / 2;
            int baseY = getHeight() - 34;
            int maxBarHeight = Math.max(80, getHeight() - 90);

            double max = Math.max(1.0, Math.max(income, expense));
            int incomeHeight = (int) ((income / max) * maxBarHeight);
            int expenseHeight = (int) ((expense / max) * maxBarHeight);

            int barWidth = 72;
            int gap = 34;

            int incomeX = centerX - gap - barWidth;
            int expenseX = centerX + gap;

            g2.setColor(new Color(226, 232, 240));
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawLine(20, baseY, width - 20, baseY);

            g2.setColor(new Color(22, 163, 74));
            g2.fillRoundRect(incomeX, baseY - incomeHeight, barWidth, incomeHeight, 8, 8);

            g2.setColor(new Color(220, 38, 38));
            g2.fillRoundRect(expenseX, baseY - expenseHeight, barWidth, expenseHeight, 8, 8);

            g2.setColor(new Color(51, 65, 85));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));

            g2.drawString("Income", incomeX + 14, baseY + 18);
            g2.drawString("Expense", expenseX + 10, baseY + 18);

            g2.drawString(String.format(Locale.US, "$%.2f", income), incomeX - 4, baseY - incomeHeight - 8);
            g2.drawString(String.format(Locale.US, "$%.2f", expense), expenseX - 4, baseY - expenseHeight - 8);

            double total = Math.max(1.0, income + expense);
            double incomePct = (income / total) * 100.0;
            double expensePct = (expense / total) * 100.0;

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(new Color(71, 85, 105));
            g2.drawString(String.format(Locale.US, "Income %.1f%% vs Expense %.1f%%", incomePct, expensePct), 18, 22);

            g2.dispose();
        }
    }
}
