package ui;

import service.CategoryService;
import service.ExpenseService;
import service.UserService;

public class Main {
    public static void main(String[] args) {
        UserService userService = new UserService();
        CategoryService categoryService = new CategoryService();
        ExpenseService expenseService = new ExpenseService();

        ConsoleMenu menu = new ConsoleMenu(userService, categoryService, expenseService);
        menu.start();
    }
}
