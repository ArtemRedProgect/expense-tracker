package service;

import dao.CategoryDao;
import model.Category;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class CategoryService {
    private final CategoryDao categoryDao = new CategoryDao();

    public void addCategory(String name) throws SQLException {
        addCategory(name, null);
    }

    public void addCategory(String name, BigDecimal monthlyBudget) throws SQLException {
        validateName(name);
        validateBudget(monthlyBudget);
        categoryDao.save(new Category(0, name.trim(), monthlyBudget));
    }

    public List<Category> getAllCategories() throws SQLException {
        return categoryDao.findAll();
    }

    public Category getCategoryById(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID категории должен быть больше 0");
        }
        return categoryDao.findById(id);
    }

    public void updateCategory(int id, String newName, BigDecimal newMonthlyBudget) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID категории должен быть больше 0");
        }
        validateName(newName);
        validateBudget(newMonthlyBudget);
        categoryDao.update(new Category(id, newName.trim(), newMonthlyBudget));
    }

    public void deleteCategory(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID категории должен быть больше 0");
        }
        categoryDao.deleteById(id);
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название категории не может быть пустым");
        }
        if (name.trim().length() > 100) {
            throw new IllegalArgumentException("Название категории не должно превышать 100 символов");
        }
    }

    private void validateBudget(BigDecimal budget) {
        if (budget != null && budget.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Месячный бюджет должен быть больше 0");
        }
    }
}
