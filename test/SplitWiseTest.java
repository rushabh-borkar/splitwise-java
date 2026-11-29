import model.Expense;
import model.Split;
import model.SplitType;
import model.User;
import org.junit.jupiter.api.Test;
import service.BalanceTracking;
import service.ExpenseService;
import service.GroupService;
import service.UserService;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SplitWiseTest {

    private final User u1 = new User("u1", "Rushabh", "r@example.com");
    private final User u2 = new User("u2", "Abhi", "a@example.com");
    private final User u3 = new User("u3", "Rohit", "ro@example.com");

    @Test
    void userServiceStoresAndRetrievesUsers() {
        UserService service = new UserService();
        service.addUser(u1);
        service.addUser(u2);

        assertEquals(u1, service.getUser("u1"));
        assertEquals(u2, service.getUser("u2"));
        assertNull(service.getUser("u99"));
    }

    @Test
    void equalSplitUpdatesBalancesCorrectly() {
        BalanceTracking bt = new BalanceTracking();
        ExpenseService es = new ExpenseService(bt);

        Expense dinner = new Expense("e1", "Dinner", 900, u1, Arrays.asList(u1, u2, u3));
        es.addExpense(dinner);

        assertEquals(300.0, bt.getBalanceBetween(u1, u2), 1e-6);
        assertEquals(300.0, bt.getBalanceBetween(u1, u3), 1e-6);
        assertEquals(-300.0, bt.getBalanceBetween(u2, u1), 1e-6);
    }

    @Test
    void exactAndPercentageSplitsWorkAndValidateTotals() {
        BalanceTracking bt = new BalanceTracking();
        ExpenseService es = new ExpenseService(bt);

        Expense exact = new Expense("e1", "Groceries", 500, u1, SplitType.EXACT,
                Arrays.asList(new Split(u1, 200, false), new Split(u2, 300, false)));
        es.addExpense(exact);
        assertEquals(300.0, bt.getBalanceBetween(u1, u2), 1e-6);

        Expense pct = new Expense("e2", "Cab", 200, u2, SplitType.PERCENTAGE,
                Arrays.asList(new Split(u1, 25, true), new Split(u2, 75, true)));
        es.addExpense(pct);
        assertEquals(250.0, bt.getBalanceBetween(u1, u2), 1e-6);

        assertThrows(IllegalArgumentException.class, () ->
                new Expense("e3", "BadExact", 100, u1, SplitType.EXACT,
                        Arrays.asList(new Split(u1, 40, false), new Split(u2, 40, false))));

        assertThrows(IllegalArgumentException.class, () ->
                new Expense("e4", "BadPct", 100, u1, SplitType.PERCENTAGE,
                        Arrays.asList(new Split(u1, 60, true), new Split(u2, 30, true))));
    }

    @Test
    void settleUpAndSimplifyDebtsReduceBalances() {
        BalanceTracking bt = new BalanceTracking();
        ExpenseService es = new ExpenseService(bt);

        // u1 pays 300 for u1, u2, u3 -> u2 owes u1 100, u3 owes u1 100
        es.addExpense(new Expense("e1", "Lunch", 300, u1, Arrays.asList(u1, u2, u3)));
        // u2 pays 100 for u2, u3 -> u3 owes u2 50
        es.addExpense(new Expense("e2", "Coffee", 100, u2, Arrays.asList(u2, u3)));

        // Net: u1 is owed 200, u2 owes 50, u3 owes 150
        Map<User, Double> net = bt.getNetBalances();
        assertEquals(-200.0, net.get(u1), 1e-6);
        assertEquals(50.0, net.get(u2), 1e-6);
        assertEquals(150.0, net.get(u3), 1e-6);

        List<String> simplified = bt.simplifyDebts();
        assertEquals(2, simplified.size());

        // Settle u2 -> u1 by 50
        bt.settleUp(u2, u1, 50.0);
        assertEquals(0.0, bt.getNetBalances().getOrDefault(u2, 0.0), 1e-6);
    }

    @Test
    void groupServiceTracksGroupScopedBalancesAndValidatesMembers() {
        GroupService gs = new GroupService();
        gs.createGroup("g1", "Trip", Arrays.asList(u1, u2));

        Expense hotel = new Expense("e1", "Hotel", 1000, u1, Arrays.asList(u1, u2));
        gs.addGroupExpense("g1", hotel);

        assertEquals(500.0, gs.getGroupBalanceTracking("g1").getBalanceBetween(u1, u2), 1e-6);

        Expense invalid = new Expense("e2", "Snacks", 100, u1, Arrays.asList(u1, u3));
        assertThrows(IllegalArgumentException.class, () -> gs.addGroupExpense("g1", invalid));
    }
}
