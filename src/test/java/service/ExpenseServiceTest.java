package service;

import dao.CategoryDao;
import dao.ExpenseDao;
import dao.UserDao;
import model.Category;
import model.Expense;
import model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseDao expenseDao;

    @Mock
    private UserDao userDao;

    @Mock
    private CategoryDao categoryDao;

    @InjectMocks
    private ExpenseService expenseService;

    @Test
    void addExpense_withinBudget_returnsNullAndSaves() throws SQLException {
        LocalDate date = LocalDate.of(2026, 12, 2);
        when(userDao.findById(1)).thenReturn(new User(1, "Artem"));
        when(categoryDao.findById(1)).thenReturn(new Category(1, "Продукты", new BigDecimal("10000")));
        when(expenseDao.getTotalByCategoryAndMonth(1, 2026, 12)).thenReturn(new BigDecimal("4500"));

        String warning = expenseService.addExpense(
                new BigDecimal("1500"), date, "Обед", 1, 1
        );

        assertNull(warning);
        verify(expenseDao, times(1)).save(any(Expense.class));
    }

    @Test
    void addExpense_exceedsBudget_returnsWarning() throws SQLException {
        LocalDate date = LocalDate.of(2026, 12, 2);
        when(userDao.findById(1)).thenReturn(new User(1, "Artem"));
        when(categoryDao.findById(1)).thenReturn(new Category(1, "Продукты", new BigDecimal("10000")));
        when(expenseDao.getTotalByCategoryAndMonth(1, 2026, 12)).thenReturn(new BigDecimal("11500"));

        String warning = expenseService.addExpense(
                new BigDecimal("1500"), date, "Закупка на неделю", 1, 1
        );

        assertNotNull(warning);
        assertTrue(warning.contains("Превышен месячный бюджет"));
        assertTrue(warning.contains("1500"));
        verify(expenseDao, times(1)).save(any(Expense.class));
    }

    @Test
    void addExpense_noBudgetSet_returnsNullWithoutCheckingTotal() throws SQLException {
        LocalDate date = LocalDate.of(2026, 12, 2);
        when(userDao.findById(1)).thenReturn(new User(1, "Artem"));
        when(categoryDao.findById(2)).thenReturn(new Category(2, "Транспорт", null));

        String warning = expenseService.addExpense(
                new BigDecimal("500"), date, "Метро", 2, 1
        );

        assertNull(warning);
        verify(expenseDao, times(1)).save(any(Expense.class));
        verify(expenseDao, never()).getTotalByCategoryAndMonth(anyInt(), anyInt(), anyInt());
    }

    @Test
    void addExpense_negativeAmount_throwsExceptionAndNeverSaves() throws SQLException {
        LocalDate date = LocalDate.of(2026, 12, 2);

        assertThrows(IllegalArgumentException.class, () ->
                expenseService.addExpense(new BigDecimal("-100"), date, "Ошибка", 1, 1)
        );

        verify(expenseDao, never()).save(any());
    }

    @Test
    void addExpense_userNotFound_throwsExceptionAndNeverSaves() throws SQLException {
        LocalDate date = LocalDate.of(2026, 12, 2);
        when(userDao.findById(99)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () ->
                expenseService.addExpense(new BigDecimal("500"), date, "Кофе", 1, 99)
        );

        verify(expenseDao, never()).save(any());
    }

    @Test
    void getExpensesByDateRange_startAfterEnd_throwsException() {
        LocalDate start = LocalDate.of(2026, 12, 10);
        LocalDate end = LocalDate.of(2026, 12, 1);

        assertThrows(IllegalArgumentException.class, () ->
                expenseService.getExpensesByDateRange(start, end)
        );

        verifyNoInteractions(expenseDao);
    }
}
