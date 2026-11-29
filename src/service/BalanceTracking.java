package service;

import model.Expense;
import model.Split;
import model.User;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Tracks net pairwise balances between users and supports settling up and debt simplification.
 * Convention: balances.get(creditor).get(debtor) > 0 means debtor owes creditor that amount.
 */
public class BalanceTracking {
    private static final double EPSILON = 1e-6;
    private final Map<User, Map<User, Double>> balances;

    public BalanceTracking() {
        this.balances = new HashMap<>();
    }

    /**
     * Updates pairwise balances for an expense using its computed splits
     * (works uniformly for EQUAL, EXACT, and PERCENTAGE splits).
     */
    public void updateBalance(Expense expense) {
        if (expense == null || expense.getPaidBy() == null || expense.getAmount() <= 0) {
            return;
        }
        List<Split> splits = expense.getSplits();
        if (splits == null || splits.isEmpty()) {
            return;
        }

        User paidBy = expense.getPaidBy();
        for (Split split : splits) {
            User participant = split.getUser();
            double share = split.getAmount();
            if (participant == null || participant.equals(paidBy) || share <= EPSILON) {
                continue;
            }
            addDelta(paidBy, participant, share);
            addDelta(participant, paidBy, -share);
        }
    }

    private void addDelta(User from, User to, double delta) {
        Map<User, Double> userBalances = balances.computeIfAbsent(from, k -> new HashMap<>());
        double updated = userBalances.getOrDefault(to, 0.0) + delta;
        if (Math.abs(updated) < EPSILON) {
            userBalances.remove(to);
            if (userBalances.isEmpty()) {
                balances.remove(from);
            }
        } else {
            userBalances.put(to, updated);
        }
    }

    /**
     * Returns how much {@code debtor} owes {@code creditor} (negative if creditor owes debtor).
     */
    public double getBalanceBetween(User creditor, User debtor) {
        Map<User, Double> creditorMap = balances.get(creditor);
        if (creditorMap == null) {
            return 0.0;
        }
        return creditorMap.getOrDefault(debtor, 0.0);
    }

    /**
     * Settles a debt between two users: {@code payer} pays {@code amount} to {@code receiver}.
     */
    public void settleUp(User payer, User receiver, double amount) {
        if (payer == null || receiver == null || payer.equals(receiver) || amount <= 0) {
            throw new IllegalArgumentException("Invalid settle-up parameters");
        }
        addDelta(receiver, payer, -amount);
        addDelta(payer, receiver, amount);
    }

    /**
     * Computes each user's net balance: positive = owes money, negative = is owed money.
     */
    public Map<User, Double> getNetBalances() {
        Map<User, Double> net = new HashMap<>();
        for (Map.Entry<User, Map<User, Double>> creditorEntry : balances.entrySet()) {
            User creditor = creditorEntry.getKey();
            for (Map.Entry<User, Double> debtorEntry : creditorEntry.getValue().entrySet()) {
                double amount = debtorEntry.getValue();
                if (amount > EPSILON) {
                    User debtor = debtorEntry.getKey();
                    net.merge(debtor, amount, Double::sum);
                    net.merge(creditor, -amount, Double::sum);
                }
            }
        }
        return net;
    }

    /**
     * Computes the minimum-transaction settlement plan across all users using greedy matching.
     * Returns human-readable settlement instructions (e.g. "Rohit pays Rushabh: 300.00").
     */
    public List<String> simplifyDebts() {
        Map<User, Double> net = getNetBalances();
        PriorityQueue<Map.Entry<User, Double>> debtors = new PriorityQueue<>(
                Comparator.comparingDouble((Map.Entry<User, Double> e) -> e.getValue()).reversed());
        PriorityQueue<Map.Entry<User, Double>> creditors = new PriorityQueue<>(
                Comparator.comparingDouble(Map.Entry::getValue));

        for (Map.Entry<User, Double> entry : net.entrySet()) {
            double val = entry.getValue();
            if (val > EPSILON) {
                debtors.offer(Map.entry(entry.getKey(), val));
            } else if (val < -EPSILON) {
                creditors.offer(Map.entry(entry.getKey(), val));
            }
        }

        List<String> settlements = new ArrayList<>();
        while (!debtors.isEmpty() && !creditors.isEmpty()) {
            Map.Entry<User, Double> debtor = debtors.poll();
            Map.Entry<User, Double> creditor = creditors.poll();

            double oweAmount = debtor.getValue();
            double owedAmount = -creditor.getValue();
            double transfer = Math.min(oweAmount, owedAmount);

            settlements.add(String.format("%s pays %s: %.2f",
                    debtor.getKey().getName(), creditor.getKey().getName(), transfer));

            double remainingDebt = oweAmount - transfer;
            double remainingCredit = owedAmount - transfer;

            if (remainingDebt > EPSILON) {
                debtors.offer(Map.entry(debtor.getKey(), remainingDebt));
            }
            if (remainingCredit > EPSILON) {
                creditors.offer(Map.entry(creditor.getKey(), -remainingCredit));
            }
        }
        return settlements;
    }

    /**
     * Prints all non-zero balances for a specific user.
     */
    public void showBalance(User user) {
        if (user == null) {
            return;
        }
        Map<User, Double> userBalances = balances.get(user);
        if (userBalances == null || userBalances.isEmpty()) {
            System.out.println("No balances for " + user.getName());
            return;
        }
        boolean printed = false;
        for (Map.Entry<User, Double> entry : userBalances.entrySet()) {
            double amount = entry.getValue();
            User other = entry.getKey();
            if (amount > EPSILON) {
                System.out.printf("%s owes %s: %.2f%n", other.getName(), user.getName(), amount);
                printed = true;
            } else if (amount < -EPSILON) {
                System.out.printf("%s owes %s: %.2f%n", user.getName(), other.getName(), -amount);
                printed = true;
            }
        }
        if (!printed) {
            System.out.println("No balances for " + user.getName());
        }
    }

    /**
     * Prints all non-zero pairwise balances across all users.
     */
    public void showBalances() {
        boolean any = false;
        for (Map.Entry<User, Map<User, Double>> creditorEntry : balances.entrySet()) {
            User creditor = creditorEntry.getKey();
            for (Map.Entry<User, Double> debtorEntry : creditorEntry.getValue().entrySet()) {
                double amount = debtorEntry.getValue();
                if (amount > EPSILON) {
                    System.out.printf("%s owes %s: %.2f%n",
                            debtorEntry.getKey().getName(), creditor.getName(), amount);
                    any = true;
                }
            }
        }
        if (!any) {
            System.out.println("No balances.");
        }
    }

    /**
     * Prints net balance per user (positive = owes money, negative = is owed).
     */
    public void showNetBalances() {
        Map<User, Double> net = getNetBalances();
        System.out.println("=== Net Balances ===");
        boolean any = false;
        for (Map.Entry<User, Double> entry : net.entrySet()) {
            double v = entry.getValue();
            if (Math.abs(v) < EPSILON) {
                continue;
            }
            if (v > 0) {
                System.out.printf("%s owes: %.2f%n", entry.getKey().getName(), v);
            } else {
                System.out.printf("%s is owed: %.2f%n", entry.getKey().getName(), -v);
            }
            any = true;
        }
        if (!any) {
            System.out.println("All settled up!");
        }
    }
}
