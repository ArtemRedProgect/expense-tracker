package ui;

import model.Category;
import model.Expense;
import model.User;
import service.CategoryService;
import service.ExpenseService;
import service.UserService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleMenu {
    private final UserService userService;
    private final CategoryService categoryService;
    private final ExpenseService expenseService;
    private final Scanner scanner;

    public ConsoleMenu(UserService userService, CategoryService categoryService, ExpenseService expenseService) {
        this.userService = userService;
        this.categoryService = categoryService;
        this.expenseService = expenseService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> handleAddUser();
                    case "2" -> handleShowAllUsers();
                    case "3" -> handleAddCategory();
                    case "4" -> handleShowAllCategories();
                    case "5" -> handleAddExpense();
                    case "6" -> handleShowAllExpenses();
                    case "7" -> handleFilterByCategory();
                    case "8" -> handleFilterByDateRange();
                    case "9" -> handleMonthlyReport();
                    case "0" -> {
                        System.out.println("Выход из программы.");
                        return;
                    }
                    default -> System.out.println("Неизвестная команда. Выберите пункт от 0 до 9.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка ввода: ожидалось корректное число.");
            } catch (DateTimeParseException e) {
                System.out.println("Ошибка ввода: неверный формат даты. Используйте ГГГГ-ММ-ДД (например, 2026-12-02).");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка валидации: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Ошибка базы данных: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== EXPENSE TRACKER ===");
        System.out.println("1. Добавить пользователя");
        System.out.println("2. Показать всех пользователей");
        System.out.println("3. Добавить категорию");
        System.out.println("4. Показать все категории");
        System.out.println("5. Добавить расход");
        System.out.println("6. Показать все расходы");
        System.out.println("7. Фильтр расходов по категории");
        System.out.println("8. Фильтр расходов по диапазону дат");
        System.out.println("9. Отчёт за месяц по категориям");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private void handleAddUser() throws SQLException {
        System.out.print("Введите имя пользователя: ");
        String username = scanner.nextLine();
        userService.addUser(username);
        System.out.println("Пользователь успешно добавлен.");
    }

    private void handleShowAllUsers() throws SQLException {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("Пользователи пока не добавлены.");
            return;
        }
        System.out.println("\nСписок пользователей:");
        for (User user : users) {
            System.out.println(user);
        }
    }

    private void handleAddCategory() throws SQLException {
        System.out.print("Введите название категории: ");
        String name = scanner.nextLine();

        System.out.print("Введите месячный бюджет (или нажмите Enter, чтобы оставить без лимита): ");
        String budgetInput = scanner.nextLine().trim();
        BigDecimal budget = budgetInput.isBlank()
                ? null
                : new BigDecimal(budgetInput.replace(',', '.'));

        categoryService.addCategory(name, budget);
        System.out.println("Категория успешно добавлена.");
    }

    private void handleShowAllCategories() throws SQLException {
        List<Category> categories = categoryService.getAllCategories();
        if (categories.isEmpty()) {
            System.out.println("Категории пока не добавлены.");
            return;
        }
        System.out.println("\nСписок категорий:");
        for (Category category : categories) {
            System.out.println(category);
        }
    }

    private void handleAddExpense() throws SQLException {
        int userId = readInt("Введите ID пользователя: ");
        int categoryId = readInt("Введите ID категории: ");
        BigDecimal amount = readBigDecimal("Введите сумму расхода: ");
        LocalDate date = readDate("Введите дату (ГГГГ-ММ-ДД): ");

        System.out.print("Введите описание (необязательно): ");
        String description = scanner.nextLine();

        String warning = expenseService.addExpense(amount, date, description, categoryId, userId);
        System.out.println("Расход успешно сохранён.");

        if (warning != null) {
            System.out.println(warning);
        }
    }

    private void handleShowAllExpenses() throws SQLException {
        printExpenses(expenseService.getAllExpenses());
    }

    private void handleFilterByCategory() throws SQLException {
        int categoryId = readInt("Введите ID категории: ");
        printExpenses(expenseService.getExpensesByCategory(categoryId));
    }

    private void handleFilterByDateRange() throws SQLException {
        LocalDate startDate = readDate("Введите начальную дату (ГГГГ-ММ-ДД): ");
        LocalDate endDate = readDate("Введите конечную дату (ГГГГ-ММ-ДД): ");
        printExpenses(expenseService.getExpensesByDateRange(startDate, endDate));
    }

    private void handleMonthlyReport() throws SQLException {
        int year = readInt("Введите год (например, 2026): ");
        int month = readInt("Введите месяц (1-12): ");

        Map<String, BigDecimal> report = expenseService.getMonthlyReport(year, month);
        if (report.isEmpty()) {
            System.out.println("За выбранный месяц расходов не найдено.");
            return;
        }

        System.out.printf("\nРасходы по категориям за %02d.%d:%n", month, year);
        BigDecimal grandTotal = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entry : report.entrySet()) {
            System.out.printf("- %s: %s%n", entry.getKey(), entry.getValue());
            grandTotal = grandTotal.add(entry.getValue());
        }
        System.out.println("Итого за месяц: " + grandTotal);
    }

    private void printExpenses(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            System.out.println("Расходы не найдены.");
            return;
        }
        System.out.println("\nНайденные расходы:");
        for (Expense expense : expenses) {
            System.out.println(expense);
        }
    }

    private int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private BigDecimal readBigDecimal(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim().replace(',', '.');
        return new BigDecimal(input);
    }

    private LocalDate readDate(String prompt) {
        System.out.print(prompt);
        return LocalDate.parse(scanner.nextLine().trim());
    }
}
