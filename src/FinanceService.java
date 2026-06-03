import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class FinanceService {
    private final TransactionRepository repository;
    private final AtomicLong idGenerator;

    public FinanceService(TransactionRepository repository) {
        this.repository = repository;
        long nextId = repository.getAllTransactions().stream()
                .mapToLong(Transaction::getId)
                .max()
                .orElse(0L) + 1;
        this.idGenerator = new AtomicLong(nextId);
    }

    public Transaction addTransaction(double amount, String description, TransactionType type, LocalDate date) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type is required.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }

        Transaction transaction = new Transaction(
                idGenerator.getAndIncrement(),
                amount,
                type,
                description == null ? "" : description.trim(),
                date);

        repository.addTransaction(transaction);
        return transaction;
    }

    public List<Transaction> getAllTransactions() {
        return repository.getAllTransactions().stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed()
                        .thenComparing(Transaction::getId).reversed())
                .toList();
    }

    public double getTotalIncome() {
        return sumByType(TransactionType.INCOME);
    }

    public double getTotalExpense() {
        return sumByType(TransactionType.EXPENSE);
    }

    public double getBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    public MonthlySummary getMonthlySummary() {
        YearMonth currentMonth = YearMonth.now();
        LocalDate start = currentMonth.atDay(1);
        LocalDate end = currentMonth.atEndOfMonth();

        List<Transaction> monthlyTransactions = repository.getTransactionsByDateRange(start, end);

        double totalIncome = monthlyTransactions.stream()
                .filter(transaction -> transaction.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalExpense = monthlyTransactions.stream()
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();

        return new MonthlySummary(totalIncome, totalExpense, totalIncome - totalExpense);
    }

    public List<Transaction> searchTransactions(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllTransactions();
        }

        String normalizedKeyword = keyword.toLowerCase();

        return repository.getAllTransactions().stream()
                .filter(transaction -> containsIgnoreCase(transaction.getDescription(), normalizedKeyword)
                        || transaction.getType().name().toLowerCase().contains(normalizedKeyword)
                        || transaction.getDate().toString().contains(normalizedKeyword)
                        || String.valueOf(transaction.getAmount()).contains(normalizedKeyword))
                .sorted(Comparator.comparing(Transaction::getDate).reversed()
                        .thenComparing(Transaction::getId).reversed())
                .toList();
    }

    public boolean deleteTransaction(long id) {
        return repository.deleteTransaction(id);
    }

    public void clearAllTransactions() {
        repository.clearAllTransactions();
    }

    private double sumByType(TransactionType type) {
        return repository.getTransactionsByType(type).stream()
                .filter(t -> t.getType() == type)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    private boolean containsIgnoreCase(String value, String keyword) {
        return value != null && value.toLowerCase().contains(keyword);
    }
}
