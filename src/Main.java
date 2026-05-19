import model.User;
import model.Expense;
import service.UserService;
import service.ExpenseService;

import java.util.List;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {

        // User Service
        UserService service = new UserService();

        // Create Users
        User u1 = new User("u1", "Rushabh", "rushabh45@gmail.com");
        User u2 = new User("u2", "Abhi", "abhi45@gmail.com");
        User u3 = new User("u3", "Rohit", "rohit45@gmail.com");

        // Add Users
        service.addUser(u1);
        service.addUser(u2);
        service.addUser(u3);

        // Show Users
        service.showAll();

        // Create Participants List
        List<User> participants = new ArrayList<>();

        participants.add(u1);
        participants.add(u2);
        participants.add(u3);

        // Expense Service
        ExpenseService expenseService = new ExpenseService();

        // Create Expense
        Expense e1 = new Expense(
                "e1",
                "Dinner",
                900,
                u1,
                participants
        );

        // Add Expense
        expenseService.addExpense(e1);

        // Print Expense
        expenseService.showSplit(e1);

    }
}