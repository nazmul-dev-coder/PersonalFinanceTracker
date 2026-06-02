# Personal Finance Tracker

A desktop application (Java + Swing) for tracking personal income and expenses.
Users can add transactions, view and search their history, delete entries, and
see monthly income/expense/balance summaries with a simple income-vs-expense
chart. All data is persisted locally to a text file in the user's home directory
(`~/.personalfinancetracker/transactions.txt`).

## Features

- Add income and expense transactions (amount, type, description, date)
- View all transactions in a sortable table
- Search transactions by description, type, date, or amount
- Delete a single transaction or clear all
- Live balance, total income, and total expense
- Monthly summary and an Income vs Expense report chart
- Automatic save/load to disk (no database required)

## Tech Stack

- **Language:** Java
- **GUI:** Swing (custom-painted charts via `Graphics2D`)
- **Storage:** Plain-text file (pipe-delimited records)

## How to Run

```bash
# From the project root
javac -d out src/*.java
java -cp out Main
```

## Architecture (OOP Design)

The project follows a **layered, object-oriented design** that separates the
data model, persistence, business logic, and the user interface. Each layer only
depends on the one beneath it, keeping responsibilities cleanly isolated.

| Layer | Class(es) | Responsibility |
|-------|-----------|----------------|
| **Model** | `Transaction`, `TransactionType`, `MonthlySummary` | Plain data objects (encapsulation) |
| **Persistence** | `TransactionRepository` | Loads/saves transactions to disk (CRUD) |
| **Service** | `FinanceService` | Business rules, validation, calculations |
| **UI** | `FinanceDashboard`, `TransactionsPanel`, `ReportsPanel`, `AddTransactionDialog` | Swing screens (inherit from `JFrame`/`JPanel`/`JDialog`) |
| **Entry** | `Main` | Wires the layers together and launches the app |

### OOP Concepts Demonstrated

- **Encapsulation** — model fields are `private` with public getters/setters; `MonthlySummary` is immutable (`final` fields).
- **Inheritance** — UI classes `extends JFrame` / `JPanel` / `JDialog`.
- **Polymorphism** — overridden `toString()`, anonymous subclasses of `DefaultTableModel`, custom `paintComponent()` in chart panels.
- **Abstraction** — the UI talks only to `FinanceService` and never touches storage directly.
- **Composition** — `FinanceService` *has-a* `TransactionRepository`; the dashboard *has-a* set of panels.
- **Enumeration** — `TransactionType` (`INCOME` / `EXPENSE`) for type-safe categories.

## Class Diagram

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }

    class TransactionType {
        <<enumeration>>
        INCOME
        EXPENSE
    }

    class Transaction {
        -long id
        -double amount
        -TransactionType type
        -String description
        -LocalDate date
        +getters()
        +setters()
        +toString() String
    }

    class MonthlySummary {
        -double totalIncome
        -double totalExpense
        -double balance
        +getTotalIncome() double
        +getTotalExpense() double
        +getBalance() double
    }

    class TransactionRepository {
        -List~Transaction~ transactions
        -Path dataFilePath
        +addTransaction(Transaction)
        +getAllTransactions() List
        +getTransactionsByType(TransactionType) List
        +getTransactionsByDateRange(LocalDate, LocalDate) List
        +deleteTransaction(long) boolean
        +clearAllTransactions()
        +getBalance() double
        -loadFromDisk()
        -saveToDisk()
    }

    class FinanceService {
        -TransactionRepository repository
        -AtomicLong idGenerator
        +addTransaction(double, String, TransactionType, LocalDate) Transaction
        +getAllTransactions() List
        +getTotalIncome() double
        +getTotalExpense() double
        +getBalance() double
        +getMonthlySummary() MonthlySummary
        +searchTransactions(String) List
        +deleteTransaction(long) boolean
        +clearAllTransactions()
    }

    class FinanceDashboard {
        -FinanceService financeService
        +refreshDataViews()
    }

    class TransactionsPanel {
        -FinanceService financeService
        +loadTransactions(List)
    }

    class ReportsPanel {
        -FinanceService financeService
        +refreshData()
    }

    class AddTransactionDialog {
        -FinanceService financeService
        -Runnable onSaved
    }

    JFrame <|-- FinanceDashboard
    JPanel <|-- TransactionsPanel
    JPanel <|-- ReportsPanel
    JDialog <|-- AddTransactionDialog

    Transaction --> TransactionType : has a
    TransactionRepository "1" o-- "*" Transaction : stores
    FinanceService --> TransactionRepository : uses
    FinanceService ..> MonthlySummary : creates
    FinanceService ..> Transaction : creates

    Main --> TransactionRepository : creates
    Main --> FinanceService : creates
    Main --> FinanceDashboard : launches

    FinanceDashboard --> FinanceService : uses
    TransactionsPanel --> FinanceService : uses
    ReportsPanel --> FinanceService : uses
    AddTransactionDialog --> FinanceService : uses
```

## Data Format

Each transaction is stored as one pipe-delimited line:

```
id|amount|TYPE|description|yyyy-MM-dd
```
