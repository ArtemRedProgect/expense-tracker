package service;

import dao.UserDao;
import model.User;

import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserDao userDao = new UserDao();

    public void addUser(String username) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Имя пользователя не может быть пустым");
        }
        if (username.trim().length() > 50) {
            throw new IllegalArgumentException("Имя пользователя не должно превышать 50 символов");
        }
        userDao.save(new User(username.trim()));
    }

    public List<User> getAllUsers() throws SQLException {
        return userDao.findAll();
    }

    public User getUserById(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("ID пользователя должен быть больше 0");
        }
        return userDao.findById(id);
    }
}
