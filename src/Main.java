import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.UIManager;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Font;

public class Main {
    public static void main(String[] args) {
        TransactionRepository repository = new TransactionRepository();
        FinanceService financeService = new FinanceService(repository);
        configureUiDefaults();

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new FinanceDashboard(financeService);
            frame.setVisible(true);
        });
    }

    private static void configureUiDefaults() {
        Font baseFont = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("defaultFont", baseFont);
        UIManager.put("Label.font", baseFont);
        UIManager.put("Button.font", baseFont);
        UIManager.put("TextField.font", baseFont);
        UIManager.put("ComboBox.font", baseFont);
        UIManager.put("Table.font", baseFont);
        UIManager.put("TableHeader.font", baseFont.deriveFont(Font.BOLD, 13f));
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        UIManager.put("Table.selectionBackground", new Color(219, 234, 254));
        UIManager.put("Table.selectionForeground", new Color(15, 23, 42));
    }
}
