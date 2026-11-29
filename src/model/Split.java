package model;

/**
 * Represents a single user's share in an expense.
 * For EXACT splits, {@code amount} is provided directly.
 * For PERCENTAGE splits, {@code percent} is provided and {@code amount} is computed.
 * For EQUAL splits, {@code amount} is computed from the total and participant count.
 */
public class Split {
    private final User user;
    private double amount;
    private final double percent;

    public Split(User user) {
        this(user, 0.0, 0.0);
    }

    public Split(User user, double value, boolean isPercentage) {
        this(user, isPercentage ? 0.0 : value, isPercentage ? value : 0.0);
    }

    private Split(User user, double amount, double percent) {
        if (user == null) {
            throw new IllegalArgumentException("Split user cannot be null");
        }
        this.user = user;
        this.amount = amount;
        this.percent = percent;
    }

    public User getUser() {
        return user;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getPercent() {
        return percent;
    }

    @Override
    public String toString() {
        return String.format("%s: %.2f", user.getName(), amount);
    }
}
