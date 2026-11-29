package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents an expense paid by one user and split among participants
 * using EQUAL, EXACT, or PERCENTAGE rules.
 */
public class Expense {
    private static final double EPSILON = 1e-6;

    private final String expenseId;
    private final String description;
    private final double amount;
    private final User paidBy;
    private final SplitType splitType;
    private final List<User> participants;
    private final List<Split> splits;

    /**
     * Convenience constructor for an EQUAL split among participants.
     */
    public Expense(String expenseId, String description, double amount, User paidBy, List<User> participants) {
        this(expenseId, description, amount, paidBy, SplitType.EQUAL, toEqualSplits(participants));
    }

    /**
     * Full constructor supporting EQUAL, EXACT, and PERCENTAGE splits.
     */
    public Expense(String expenseId, String description, double amount, User paidBy,
                   SplitType splitType, List<Split> splits) {
        if (expenseId == null || expenseId.isBlank()) {
            throw new IllegalArgumentException("Expense ID cannot be blank");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Expense amount must be positive");
        }
        if (paidBy == null) {
            throw new IllegalArgumentException("PaidBy user cannot be null");
        }
        if (splitType == null) {
            throw new IllegalArgumentException("SplitType cannot be null");
        }
        if (splits == null || splits.isEmpty()) {
            throw new IllegalArgumentException("Expense must have at least one split/participant");
        }

        this.expenseId = expenseId;
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.splitType = splitType;
        this.splits = new ArrayList<>(splits);
        this.participants = new ArrayList<>(splits.size());
        for (Split split : this.splits) {
            this.participants.add(split.getUser());
        }

        validateAndComputeSplits();
    }

    private static List<Split> toEqualSplits(List<User> participants) {
        if (participants == null) {
            return Collections.emptyList();
        }
        List<Split> list = new ArrayList<>(participants.size());
        for (User user : participants) {
            list.add(new Split(user));
        }
        return list;
    }

    private void validateAndComputeSplits() {
        switch (splitType) {
            case EQUAL -> {
                double share = amount / splits.size();
                for (Split split : splits) {
                    split.setAmount(share);
                }
            }
            case EXACT -> {
                double sum = 0.0;
                for (Split split : splits) {
                    if (split.getAmount() < 0) {
                        throw new IllegalArgumentException("Exact split amount cannot be negative");
                    }
                    sum += split.getAmount();
                }
                if (Math.abs(sum - amount) > EPSILON) {
                    throw new IllegalArgumentException(
                            String.format("Exact splits (%.2f) must sum to total amount (%.2f)", sum, amount));
                }
            }
            case PERCENTAGE -> {
                double totalPercent = 0.0;
                for (Split split : splits) {
                    if (split.getPercent() < 0) {
                        throw new IllegalArgumentException("Percentage split cannot be negative");
                    }
                    totalPercent += split.getPercent();
                    split.setAmount(amount * split.getPercent() / 100.0);
                }
                if (Math.abs(totalPercent - 100.0) > EPSILON) {
                    throw new IllegalArgumentException(
                            String.format("Percentage splits (%.2f%%) must sum to 100%%", totalPercent));
                }
            }
        }
    }

    public String getExpenseId() {
        return expenseId;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public User getPaidBy() {
        return paidBy;
    }

    public SplitType getSplitType() {
        return splitType;
    }

    public List<User> getParticipants() {
        return Collections.unmodifiableList(participants);
    }

    public List<Split> getSplits() {
        return Collections.unmodifiableList(splits);
    }

    @Override
    public String toString() {
        return String.format("%s (%s) %.2f paid by %s [%s]",
                expenseId, description, amount, paidBy.getName(), splitType);
    }
}
