package service;

import dao.CategoryDao;
import dao.ExpenseDao;
import dao.UserDao;
import model.Category;
import model.Expense;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ExpenseService {
    private final ExpenseDao expenseDao;
    private final UserDao userDao;
    private final CategoryDao categoryDao;

    public ExpenseService() {
        this(new ExpenseDao(), new UserDao(), new CategoryDao());
    }

    public ExpenseService(ExpenseDao expenseDao, UserDao userDao, CategoryDao categoryDao) {
        this.expenseDao = expenseDao;
        this.userDao = userDao;
        this.categoryDao = categoryDao;
    }

    public String addExpense(BigDecimal amount, LocalDate date, String description, int categoryId, int userId) throws SQLException {
        Category category = validateExpenseData(amount, date, description, categoryId, userId);
        String cleanDescription = (description == null || description.isBlank()) ? null : description.trim();

        expenseDao.save(new Expense(amount, date, cleanDescription, categoryId, userId));

        BigDecimal budget = category.getMonthlyBudget();
        if (budget != null) {
            BigDecimal totalSpent = expenseDao.getTotalByCategoryAndMonth(
                    categoryId,
                    date.getYear(),
                    date.getMonthValue()
            );
            if (totalSpent.compareTo(budget) > 0) {
                BigDecimal exceededBy = totalSpent.subtract(budget);
                return String.format(
                        "ВНИМАНИЕ! Превышен месячный бюджет по категории '%s': потрачено %s из %s (превышение на %s)",
                        category.getName(), totalSpent, budget, exceededBy
                );
            }
        }
        return null;
    }

    public List<Expense> getAllExpenses() throws SQLException {
        return expenseDao.findAll();
    }

    public void updateExpense(Expense expense) throws SQLException {
        if (expense == null || expense.getId() <= 0) {
            throw new IllegalArgumentException("Некорректный ID расхода для обновления");
        }
        validateExpenseData(
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getDescription(),
                expense.getCategoryId(),
                expense.getUserId()
        );
        String cleanDescription = (expense.getDescription() == null || expense.getDescription().isBlank())
                ? null
                : expense.getDescription().trim();
        expense.setDescription(cleanDescription);
        expenseDao.update(expense);
    }

    public void deleteExpense(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID расхода должен быть больше 0");
        }
        expenseDao.deleteById(id);
    }

    public List<Expense> getExpensesByCategory(int categoryId) throws SQLException {
        if (categoryId <= 0) {
            throw new IllegalArgumentException("ID категории должен быть больше 0");
        }
        return expenseDao.findByCategoryId(categoryId);
    }

    public List<Expense> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Начальная и конечная даты не могут быть пустыми");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Начальная дата не может быть позже конечной");
        }
        return expenseDao.findByDateRange(startDate, endDate);
    }

    public Map<String, BigDecimal> getMonthlyReport(int year, int month) throws SQLException {
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Некорректный год");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Месяц должен быть от 1 до 12");
        }
        return expenseDao.getMonthlyReportByCategory(year, month);
    }

    private Category validateExpenseData(BigDecimal amount, LocalDate date, String description, int categoryId, int userId) throws SQLException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма расхода должна быть больше 0");
        }
        if (date == null) {
            throw new IllegalArgumentException("Дата расхода не может быть пустой");
        }
        if (description != null && description.trim().length() > 255) {
            throw new IllegalArgumentException("Описание не должно превышать 255 символов");
        }
        if (categoryId <= 0) {
            throw new IllegalArgumentException("ID категории должен быть больше 0");
        }
        if (userId <= 0) {
            throw new IllegalArgumentException("ID пользователя должен быть больше 0");
        }
        if (userDao.findById(userId) == null) {
            throw new IllegalArgumentException("Пользователь с ID " + userId + " не найден");
        }
        Category category = categoryDao.findById(categoryId);
        if (category == null) {
            throw new IllegalArgumentException("Категория с ID " + categoryId + " не найдена");
        }
        return category;
    }
}
