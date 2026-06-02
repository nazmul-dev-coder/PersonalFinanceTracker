import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TransactionRepository {
    private static final String APP_DIR = ".personalfinancetracker";
    private static final String DATA_FILE = "transactions.txt";

    private final List<Transaction> transactions = new ArrayList<>();
    private final Path dataFilePath;

    public TransactionRepository() {
        this.dataFilePath = Path.of(System.getProperty("user.home"), APP_DIR, DATA_FILE);
        loadFromDisk();
    }

    public void addTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }
        transactions.add(transaction);
        saveToDisk();
    }

    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }

    public List<Transaction> getTransactionsByType(TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByDateRange(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end date are required.");
        }

        return transactions.stream()
                .filter(transaction -> !transaction.getDate().isBefore(start)
                        && !transaction.getDate().isAfter(end))
                .collect(Collectors.toList());
    }

    public boolean deleteTransaction(long id) {
        boolean deleted = transactions.removeIf(transaction -> transaction.getId() == id);
        if (deleted) {
            saveToDisk();
        }
        return deleted;
    }

    public void clearAllTransactions() {
        transactions.clear();
        saveToDisk();
    }

    public double getBalance() {
        double income = transactions.stream()
                .filter(transaction -> transaction.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double expense = transactions.stream()
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();

        return income - expense;
    }

    private void loadFromDisk() {
        try {
            Files.createDirectories(dataFilePath.getParent());
            if (!Files.exists(dataFilePath)) {
                return;
            }

            try (BufferedReader reader = Files.newBufferedReader(dataFilePath)) {
                String line;
                transactions.clear();
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split("\\|", -1);
                    if (parts.length >= 5) {
                        try {
                            long id = Long.parseLong(parts[0]);
                            double amount = Double.parseDouble(parts[1]);
                            TransactionType type = TransactionType.valueOf(parts[2]);
                            String description = parts[3];
                            LocalDate date = LocalDate.parse(parts[4]);
                            transactions.add(new Transaction(id, amount, type, description, date));
                        } catch (Exception e) {
                            // Skip invalid lines
                        }
                    }
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load transactions from text file.", ex);
        }
    }

    private void saveToDisk() {
        try {
            Files.createDirectories(dataFilePath.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(dataFilePath)) {
                for (Transaction t : transactions) {
                    writer.write(String.format("%d|%s|%s|%s|%s",
                            t.getId(),
                            t.getAmount(),
                            t.getType().name(),
                            t.getDescription(),
                            t.getDate().toString()));
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save transactions to text file.", ex);
        }
    }
}
