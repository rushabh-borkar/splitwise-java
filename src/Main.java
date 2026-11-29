import model.Expense;
import model.Split;
import model.SplitType;
import model.User;
import service.BalanceTracking;
import service.ExpenseService;
import service.GroupService;
import service.UserService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final UserService userService = new UserService();
    private static final BalanceTracking balanceTracking = new BalanceTracking();
    private static final ExpenseService expenseService = new ExpenseService(balanceTracking);
    private static final GroupService groupService = new GroupService(balanceTracking);

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            runDemo();
            return;
        }
        runInteractiveMenu();
    }

    private static void runInteractiveMenu() {
        System.out.println("=================================");
        System.out.println("   Welcome to SplitWise CLI!");
        System.out.println("=================================");

        while (true) {
            printMenu();
            String choice = readLine("Choose an option: ");
            try {
                switch (choice) {
                    case "1" -> addUser();
                    case "2" -> userService.showAll();
                    case "3" -> addExpense();
                    case "4" -> balanceTracking.showBalances();
                    case "5" -> showUserBalance();
                    case "6" -> balanceTracking.showNetBalances();
                    case "7" -> showSimplifiedDebts();
                    case "8" -> settleUp();
                    case "9" -> createGroup();
                    case "10" -> addGroupExpense();
                    case "11" -> showGroupBalances();
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1.  Add User");
        System.out.println("2.  Show All Users");
        System.out.println("3.  Add Expense (EQUAL / EXACT / PERCENTAGE)");
        System.out.println("4.  Show All Pairwise Balances");
        System.out.println("5.  Show Balance for a User");
        System.out.println("6.  Show Net Balances");
        System.out.println("7.  Show Simplified Debt Plan");
        System.out.println("8.  Settle Up");
        System.out.println("9.  Create Group");
        System.out.println("10. Add Group Expense");
        System.out.println("11. Show Group Balances");
        System.out.println("0.  Exit");
    }

    private static void addUser() {
        String id = readLine("User ID: ");
        String name = readLine("Name: ");
        String email = readLine("Email: ");
        if (id.isBlank() || name.isBlank()) {
            throw new IllegalArgumentException("User ID and name cannot be blank.");
        }
        userService.addUser(new User(id, name, email));
        System.out.println("User added: " + name);
    }

    private static void addExpense() {
        Expense expense = readExpenseFromInput();
        expenseService.addExpense(expense);
        expenseService.showSplit(expense);
    }

    private static void showUserBalance() {
        User user = requireUser(readLine("User ID: "));
        balanceTracking.showBalance(user);
    }

    private static void showSimplifiedDebts() {
        List<String> plan = balanceTracking.simplifyDebts();
        System.out.println("=== Simplified Debt Plan ===");
        if (plan.isEmpty()) {
            System.out.println("All settled up!");
        } else {
            plan.forEach(System.out::println);
        }
    }

    private static void settleUp() {
        User payer = requireUser(readLine("Payer User ID: "));
        User receiver = requireUser(readLine("Receiver User ID: "));
        double amount = readDouble("Amount to settle: ");
        balanceTracking.settleUp(payer, receiver, amount);
        System.out.printf("%s paid %.2f to %s.%n", payer.getName(), amount, receiver.getName());
    }

    private static void createGroup() {
        String groupId = readLine("Group ID: ");
        String name = readLine("Group Name: ");
        List<User> members = readUsersList("Enter member User IDs (comma-separated): ");
        groupService.createGroup(groupId, name, members);
        System.out.println("Group created: " + name);
    }

    private static void addGroupExpense() {
        String groupId = readLine("Group ID: ");
        Expense expense = readExpenseFromInput();
        groupService.addGroupExpense(groupId, expense);
        expenseService.showSplit(expense);
    }

    private static void showGroupBalances() {
        String groupId = readLine("Group ID: ");
        groupService.showGroupBalances(groupId);
    }

    private static Expense readExpenseFromInput() {
        String expenseId = readLine("Expense ID: ");
        String description = readLine("Description: ");
        double amount = readDouble("Total Amount: ");
        User paidBy = requireUser(readLine("Paid By (User ID): "));
        SplitType splitType = readSplitType();
        List<User> participants = readUsersList("Participant User IDs (comma-separated): ");

        if (splitType == SplitType.EQUAL) {
            return new Expense(expenseId, description, amount, paidBy, participants);
        }

        List<Split> splits = new ArrayList<>();
        boolean isPercentage = (splitType == SplitType.PERCENTAGE);
        String unit = isPercentage ? "%" : "amount";
        for (User participant : participants) {
            double val = readDouble("Enter " + unit + " for " + participant.getName() + ": ");
            splits.add(new Split(participant, val, isPercentage));
        }
        return new Expense(expenseId, description, amount, paidBy, splitType, splits);
    }

    private static SplitType readSplitType() {
        String raw = readLine("Split Type (EQUAL / EXACT / PERCENTAGE): ").trim().toUpperCase();
        try {
            return SplitType.valueOf(raw);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid split type. Choose EQUAL, EXACT, or PERCENTAGE.");
        }
    }

    private static List<User> readUsersList(String prompt) {
        String raw = readLine(prompt);
        String[] ids = raw.split(",");
        List<User> users = new ArrayList<>();
        for (String id : ids) {
            String trimmed = id.trim();
            if (!trimmed.isEmpty()) {
                users.add(requireUser(trimmed));
            }
        }
        if (users.isEmpty()) {
            throw new IllegalArgumentException("At least one valid user ID is required.");
        }
        return users;
    }

    private static User requireUser(String userId) {
        User user = userService.getUser(userId.trim());
        if (user == null) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        return user;
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static double readDouble(String prompt) {
        String raw = readLine(prompt);
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number: " + raw);
        }
    }

    private static void runDemo() {
        User rushabh = new User("u1", "Rushabh", "rushabh45@gmail.com");
        User abhi = new User("u2", "Abhi", "abhi45@gmail.com");
        User rohit = new User("u3", "Rohit", "rohit45@gmail.com");
        userService.addUser(rushabh);
        userService.addUser(abhi);
        userService.addUser(rohit);

        Expense dinner = new Expense("e1", "Dinner", 900, rushabh, Arrays.asList(rushabh, abhi, rohit));
        expenseService.addExpense(dinner);
        expenseService.showSplit(dinner);
        balanceTracking.showBalances();
    }
}
