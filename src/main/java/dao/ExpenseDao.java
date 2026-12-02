package dao;

import model.Expense;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExpenseDao {

    public void save(Expense expense) throws SQLException {
        String sql = "INSERT INTO expenses (amount, expense_date, description, category_id, user_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, expense.getAmount());
            stmt.setDate(2, Date.valueOf(expense.getExpenseDate()));
            stmt.setString(3, expense.getDescription());
            stmt.setInt(4, expense.getCategoryId());
            stmt.setInt(5, expense.getUserId());
            stmt.executeUpdate();
        }
    }

    public List<Expense> findAll() throws SQLException {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT id, amount, expense_date, description, category_id, user_id FROM expenses ORDER BY expense_date DESC, id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                expenses.add(mapRow(rs));
            }
        }
        return expenses;
    }

    public void update(Expense expense) throws SQLException {
        String sql = "UPDATE expenses SET amount = ?, expense_date = ?, description = ?, category_id = ?, user_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, expense.getAmount());
            stmt.setDate(2, Date.valueOf(expense.getExpenseDate()));
            stmt.setString(3, expense.getDescription());
            stmt.setInt(4, expense.getCategoryId());
            stmt.setInt(5, expense.getUserId());
            stmt.setInt(6, expense.getId());
            stmt.executeUpdate();
        }
    }

    public void deleteById(int id) throws SQLException {
        String sql = "DELETE FROM expenses WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Expense mapRow(ResultSet rs) throws SQLException {
        return new Expense(
                rs.getInt("id"),
                rs.getBigDecimal("amount"),
                rs.getDate("expense_date").toLocalDate(),
                rs.getString("description"),
                rs.getInt("category_id"),
                rs.getInt("user_id")
        );
    }

    public List<Expense> findByCategoryId(int categoryId) throws SQLException {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT id, amount, expense_date, description, category_id, user_id " +
                "FROM expenses WHERE category_id = ? ORDER BY expense_date DESC, id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapRow(rs));
                }
            }
        }
        return expenses;
    }

    public List<Expense> findByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT id, amount, expense_date, description, category_id, user_id " +
                "FROM expenses WHERE expense_date BETWEEN ? AND ? ORDER BY expense_date DESC, id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapRow(rs));
                }
            }
        }
        return expenses;
    }

    public Map<String, BigDecimal> getMonthlyReportByCategory(int year, int month) throws SQLException {
        Map<String, BigDecimal> report = new LinkedHashMap<>();
        String sql = "SELECT c.name AS category_name, SUM(e.amount) AS total_amount " +
                "FROM expenses e " +
                "JOIN categories c ON e.category_id = c.id " +
                "WHERE EXTRACT(YEAR FROM e.expense_date) = ? " +
                "  AND EXTRACT(MONTH FROM e.expense_date) = ? " +
                "GROUP BY c.name " +
                "ORDER BY total_amount DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, year);
            stmt.setInt(2, month);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    report.put(
                            rs.getString("category_name"),
                            rs.getBigDecimal("total_amount")
                    );
                }
            }
        }
        return report;
    }
    public BigDecimal getTotalByCategoryAndMonth(int categoryId, int year, int month) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total " +
                "FROM expenses " +
                "WHERE category_id = ? " +
                "  AND EXTRACT(YEAR FROM expense_date) = ? " +
                "  AND EXTRACT(MONTH FROM expense_date) = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            stmt.setInt(2, year);
            stmt.setInt(3, month);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }
        return BigDecimal.ZERO;
    }


}
