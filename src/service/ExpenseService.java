package service;
import model.User;
import model.Expense;

import java.lang.reflect.Array;
import java.util.List;
import java.util.ArrayList;

public class ExpenseService {
        List<Expense> expenses;
        public ExpenseService()
        {
            expenses = new ArrayList<>();//creates actual empty storage.
        }

    public void addExpense(Expense expense)
    {
        expenses.add(expense);
    }
    public void showSplit(Expense expense)
    {
        double totalAmount = expense.getAmount();
        int size       = expense.getParticipants().size();

        double splitAmount = totalAmount / size;

        for(int i = 0;i<expense.getParticipants().size();i++)
        {
            expense.getParticipants().get(i);
            User user  =  expense.getParticipants().get(i);
            System.out.println(user.getName() + " " + splitAmount);
        }

    }




}
