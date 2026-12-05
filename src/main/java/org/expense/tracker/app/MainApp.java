package org.expense.tracker.app;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;
import java.util.TreeMap;
import org.expense.tracker.model.Expense;
import org.expense.tracker.service.ExpenseService;

/**
 * CLI entry point. All data lives in memory (ExpenseService), no database.
 * Data is lost when the program exits.
 */
public class MainApp {
    private final Scanner scanner;
    private final ExpenseService service;

    public MainApp() {
        this.scanner = new Scanner(System.in);
        this.service = new ExpenseService();
    }

    public static void main(String[] args) {
        new MainApp().run();
    }

    public void run() {
        printWelcomeMessage();
        try {
            while (true) {
                printMenu();
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> addExpense();
                    case "2" -> viewAllExpenses();
                    case "3" -> searchExpenses();
                    case "4" -> updateExpense();
                    case "5" -> deleteExpense();
                    case "6" -> viewSummary();
                    case "9" -> showHelp();
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            }
        } catch (NoSuchElementException e) {
            // stdin closed (Ctrl+D / piped input ended)
            System.out.println("\nInput closed. Goodbye!");
        }
    }

    // ---------- Menu ----------

    private void printWelcomeMessage() {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║            CLI Expense Tracker                   ║");
        System.out.println("║        In-memory mode (no database)              ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    private void printMenu() {
        System.out.println("\nMain Menu:");
        System.out.println("1. Add New Expense");
        System.out.println("2. View All Expenses");
        System.out.println("3. Search/Filter Expenses");
        System.out.println("4. Update Expense");
        System.out.println("5. Delete Expense");
        System.out.println("6. Summary Report");
        System.out.println("9. Help");
        System.out.println("0. Exit");
        System.out.print("\nEnter your choice: ");
    }

    // ---------- Actions ----------

    private void addExpense() {
        System.out.println("\n-- Add New Expense --");
        LocalDate date = promptForDate("Date (YYYY-MM-DD, blank = today): ");
        if (date == null) {
            date = LocalDate.now();
        }
        String category = promptForNonEmpty("Category: ");
        System.out.print("Description (optional): ");
        String description = scanner.nextLine().trim();
        BigDecimal amount = promptForAmount("Amount: ", false);

        Expense e = service.add(date, category, description, amount);
        System.out.println("Added: " + e);
    }

    private void viewAllExpenses() {
        System.out.println("\n-- All Expenses --");
        displayExpenses(service.getAll());
    }

    private void searchExpenses() {
        System.out.println("\n-- Search/Filter (blank = skip) --");
        LocalDate from = promptForDate("From date (YYYY-MM-DD): ");
        LocalDate to = promptForDate("To date (YYYY-MM-DD): ");
        System.out.print("Category: ");
        String category = scanner.nextLine().trim();
        System.out.print("Keyword in description: ");
        String keyword = scanner.nextLine().trim().toLowerCase();

        List<Expense> result = service.getAll().stream()
                .filter(e -> from == null || !e.getDate().isBefore(from))
                .filter(e -> to == null || !e.getDate().isAfter(to))
                .filter(e -> category.isEmpty() || e.getCategory().equalsIgnoreCase(category))
                .filter(e -> keyword.isEmpty()
                        || (e.getDescription() != null && e.getDescription().toLowerCase().contains(keyword)))
                .toList();
        displayExpenses(result);
    }

    private void updateExpense() {
        System.out.println("\n-- Update Expense --");
        Optional<Expense> found = service.findById(promptForInt("ID to update: "));
        if (found.isEmpty()) {
            System.out.println("Expense not found.");
            return;
        }
        Expense cur = found.get();
        System.out.println("Current: " + cur);
        System.out.println("(blank = keep current)");

        LocalDate date = promptForDate("New date [" + cur.getDate() + "]: ");
        System.out.print("New category [" + cur.getCategory() + "]: ");
        String category = scanner.nextLine().trim();
        System.out.print("New description [" + cur.getDescription() + "]: ");
        String description = scanner.nextLine().trim();
        BigDecimal amount = promptForAmount("New amount [" + cur.getAmount() + "]: ", true);

        service.update(
                cur.getId(),
                date != null ? date : cur.getDate(),
                category.isEmpty() ? cur.getCategory() : category,
                description.isEmpty() ? cur.getDescription() : description,
                amount != null ? amount : cur.getAmount());
        System.out.println("Updated.");
    }

    private void deleteExpense() {
        System.out.println("\n-- Delete Expense --");
        Optional<Expense> found = service.findById(promptForInt("ID to delete: "));
        if (found.isEmpty()) {
            System.out.println("Expense not found.");
            return;
        }
        System.out.println(found.get());
        System.out.print("Delete this expense? (yes/no): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
            service.delete(found.get().getId());
            System.out.println("Deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private void viewSummary() {
        System.out.println("\n-- Summary --");
        List<Expense> all = service.getAll();
        if (all.isEmpty()) {
            System.out.println("No expenses yet.");
            return;
        }
        BigDecimal total = service.total();
        System.out.println("Count  : " + all.size());
        System.out.println("Total  : " + total);

        Map<String, BigDecimal> byCategory = new TreeMap<>();
        Map<String, BigDecimal> byMonth = new TreeMap<>();
        for (Expense e : all) {
            byCategory.merge(e.getCategory(), e.getAmount(), BigDecimal::add);
            byMonth.merge(e.getDate().toString().substring(0, 7), e.getAmount(), BigDecimal::add);
        }
        System.out.println("\nBy category:");
        byCategory.forEach((k, v) -> System.out.printf("  %-15s %s%n", k, v));
        System.out.println("\nBy month:");
        byMonth.forEach((k, v) -> System.out.printf("  %-15s %s%n", k, v));
    }

    private void showHelp() {
        System.out.println("\n-- Help --");
        System.out.println("Data is kept in memory only and is lost when you exit.");
        System.out.println("Dates use YYYY-MM-DD. Amounts must be positive numbers.");
        System.out.println("In Update, leave a field blank to keep its current value.");
    }

    // ---------- Display ----------

    private void displayExpenses(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }
        System.out.printf("%-5s %-12s %-15s %-28s %12s%n", "ID", "Date", "Category", "Description", "Amount");
        System.out.println("-".repeat(76));
        BigDecimal sum = BigDecimal.ZERO;
        for (Expense e : expenses) {
            System.out.printf("%-5d %-12s %-15s %-28s %12s%n",
                    e.getId(), e.getDate(), truncate(e.getCategory(), 15),
                    truncate(e.getDescription(), 28), e.getAmount());
            sum = sum.add(e.getAmount());
        }
        System.out.println("-".repeat(76));
        System.out.printf("%d item(s), total: %s%n", expenses.size(), sum);
    }

    private String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() > max ? s.substring(0, max - 3) + "..." : s;
    }

    // ---------- Input helpers ----------

    /** Returns null on blank input. */
    private LocalDate promptForDate(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    private String promptForNonEmpty(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This field is required.");
        }
    }

    /** Positive amounts only. If optional, blank returns null. */
    private BigDecimal promptForAmount(String message, boolean optional) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();
            if (input.isEmpty() && optional) {
                return null;
            }
            try {
                BigDecimal amount = new BigDecimal(input);
                if (amount.signum() > 0) {
                    return amount;
                }
                System.out.println("Amount must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number.");
            }
        }
    }

    private int promptForInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
