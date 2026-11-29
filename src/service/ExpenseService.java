package service;

import model.Expense;
import model.Split;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExpenseService {
    private final List<Expense> expenses;
    private final BalanceTracking balanceTracking;

    public ExpenseService() {
        this(new BalanceTracking());
    }

    public ExpenseService(BalanceTracking balanceTracking) {
        this.expenses = new ArrayList<>();
        this.balanceTracking = balanceTracking;
    }

    public void addExpense(Expense expense) {
        if (expense == null) {
            throw new IllegalArgumentException("Expense cannot be null");
        }
        expenses.add(expense);
        if (balanceTracking != null) {
            balanceTracking.updateBalance(expense);
        }
    }

    public List<Expense> getExpenses() {
        return Collections.unmodifiableList(expenses);
    }

    public void showSplit(Expense expense) {
        if (expense == null) {
            return;
        }
        System.out.println("Expense: " + expense);
        for (Split split : expense.getSplits()) {
            System.out.printf("  %s -> %.2f%n", split.getUser().getName(), split.getAmount());
        }
    }
}
