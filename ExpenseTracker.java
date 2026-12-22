import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

// Represents a single Expense entry
class Expense implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String title;
    private final double amount;
    private final String category;
    private final LocalDate date;

    public Expense(String title, double amount, String category, LocalDate date) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public String getTitle() { return title; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public LocalDate getDate() { return date; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return String.format("Date: %s | Title: %-15s | Category: %-12s | Amount: $%.2f",
                date.format(formatter), title, category, amount);
    }
}

// Main Expense Tracker Manager
public class ExpenseTracker {
    private static final String DATA_FILE = "expenses.dat";
    private List<Expense> expenses;
    private final Scanner scanner;

    public ExpenseTracker() {
        expenses = new ArrayList<>();
        scanner = new Scanner(System.in);
        loadExpenses();
    }

    // Add a new expense
    public void addExpense() {
        System.out.println("\n--- Add New Expense ---");
        System.out.print("Enter title/description: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Title cannot be empty.");
            return;
        }

        double amount = -1;
        while (amount < 0) {
            System.out.print("Enter amount ($): ");
            try {
                double parsed = Double.parseDouble(scanner.nextLine().trim());
                if (!Double.isFinite(parsed)) {
                    System.out.println("Invalid input. Please enter a valid number.");
                } else if (parsed < 0) {
                    System.out.println("Amount cannot be negative. Try again.");
                } else {
                    amount = parsed;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }

        System.out.print("Enter category (e.g., Food, Transport, Utilities, Entertainment): ");
        String category = scanner.nextLine().trim();
        if (category.isEmpty()) {
            category = "General";
        }

        LocalDate date = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        while (date == null) {
            System.out.print("Enter date (YYYY-MM-DD) or press Enter for today: ");
            String dateInput = scanner.nextLine().trim();
            if (dateInput.isEmpty()) {
                date = LocalDate.now();
            } else {
                try {
                    date = LocalDate.parse(dateInput, formatter);
                } catch (DateTimeParseException e) {
                    System.out.println("Invalid date format. Please use YYYY-MM-DD.");
                }
            }
        }

        expenses.add(new Expense(title, amount, category, date));
        saveExpenses();
        System.out.println("Expense added successfully!");
    }

    // View all expenses
    public void viewAllExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("\nNo expenses recorded yet.");
            return;
        }

        System.out.println("\n--- All Expenses ---");
        double total = 0;
        for (int i = 0; i < expenses.size(); i++) {
            System.out.println((i + 1) + ". " + expenses.get(i));
            total += expenses.get(i).getAmount();
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("Total Spent: $%.2f%n", total);
    }

    // View expenses filtered by category
    public void viewExpensesByCategory() {
        if (expenses.isEmpty()) {
            System.out.println("\nNo expenses recorded yet.");
            return;
        }

        System.out.print("\nEnter category to filter by: ");
        String targetCategory = scanner.nextLine().trim();

        System.out.println("\n--- Expenses in Category: " + targetCategory + " ---");
        double categoryTotal = 0;
        boolean found = false;

        for (int i = 0; i < expenses.size(); i++) {
            Expense exp = expenses.get(i);
            if (exp.getCategory().equalsIgnoreCase(targetCategory)) {
                System.out.println((i + 1) + ". " + exp);
                categoryTotal += exp.getAmount();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No expenses found for category: " + targetCategory);
        } else {
            System.out.println("--------------------------------------------------");
            System.out.printf("Total for '%s': $%.2f%n", targetCategory, categoryTotal);
        }
    }

    // Delete an expense by index
    public void deleteExpense() {
        if (expenses.isEmpty()) {
            System.out.println("\nNo expenses to delete.");
            return;
        }

        viewAllExpenses();
        System.out.print("\nEnter the number of the expense you want to delete: ");
        try {
            int index = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (index >= 0 && index < expenses.size()) {
                Expense removed = expenses.remove(index);
                saveExpenses();
                System.out.println("Deleted: " + removed.getTitle());
            } else {
                System.out.println("Invalid expense number.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid integer number.");
        }
    }

    // Save expenses to a file (data persistence)
    private void saveExpenses() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(expenses);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // Load expenses from file
    @SuppressWarnings("unchecked")
    private void loadExpenses() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            expenses = (List<Expense>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading previous data: " + e.getMessage());
        }
    }

    // Main menu loop
    public void start() {
        int choice = -1;
        while (choice != 5) {
            System.out.println("\n==============================");
            System.out.println("    EXPENSE TRACKER MENU      ");
            System.out.println("==============================");
            System.out.println("1. Add Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. View Expenses by Category");
            System.out.println("4. Delete Expense");
            System.out.println("5. Exit");
            System.out.print("Choose an option (1-5): ");

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
                switch (choice) {
                    case 1:
                        addExpense();
                        break;
                    case 2:
                        viewAllExpenses();
                        break;
                    case 3:
                        viewExpensesByCategory();
                        break;
                    case 4:
                        deleteExpense();
                        break;
                    case 5:
                        System.out.println("Thank you for using Expense Tracker. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please pick between 1 and 5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 5.");
            } catch (NoSuchElementException e) {
                // Input stream closed (e.g., Ctrl+D) - exit gracefully
                System.out.println("\nInput closed. Goodbye!");
                return;
            }
        }
    }

    public static void main(String[] args) {
        ExpenseTracker tracker = new ExpenseTracker();
        tracker.start();
    }
}
