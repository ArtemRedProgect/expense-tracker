package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense {
    private int id;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String description;
    private int categoryId;
    private int userId;

    public Expense() {
    }

    public Expense(BigDecimal amount, LocalDate expenseDate, String description, int categoryId, int userId) {
        this.amount = amount;
        this.expenseDate = expenseDate;
        this.description = description;
        this.categoryId = categoryId;
        this.userId = userId;
    }

    public Expense(int id, BigDecimal amount, LocalDate expenseDate, String description, int categoryId, int userId) {
        this.id = id;
        this.amount = amount;
        this.expenseDate = expenseDate;
        this.description = description;
        this.categoryId = categoryId;
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "Expense{" +
                "id=" + id +
                ", amount=" + amount +
                ", expenseDate=" + expenseDate +
                ", description='" + description + '\'' +
                ", categoryId=" + categoryId +
                ", userId=" + userId +
                '}';
    }
}
