package service;

import dao.CategoryDao;
import model.Category;

import java.sql.SQLException;
import java.util.List;

public class CategoryService {
    private final CategoryDao categoryDao = new CategoryDao();

    public void addCategory(String name) throws SQLException {
        validateName(name);
        categoryDao.save(new Category(0, name.trim()));
    }

    public List<Category> getAllCategories() throws SQLException {
        return categoryDao.findAll();
    }

    public void updateCategory(int id, String newName) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID категории должен быть больше 0");
        }
        validateName(newName);
        categoryDao.update(new Category(id, newName.trim()));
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
}
