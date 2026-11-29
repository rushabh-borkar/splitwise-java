package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a group of users who share expenses together.
 */
public class Group {
    private final String groupId;
    private final String name;
    private final List<User> members;
    private final List<Expense> expenses;

    public Group(String groupId, String name, List<User> members) {
        if (groupId == null || groupId.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Group ID and name cannot be blank");
        }
        this.groupId = groupId;
        this.name = name;
        this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
        this.expenses = new ArrayList<>();
    }

    public String getGroupId() {
        return groupId;
    }

    public String getName() {
        return name;
    }

    public List<User> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Expense> getExpenses() {
        return Collections.unmodifiableList(expenses);
    }

    public void addMember(User user) {
        if (user != null && !members.contains(user)) {
            members.add(user);
        }
    }

    public boolean hasMember(User user) {
        return user != null && members.contains(user);
    }

    public void addExpense(Expense expense) {
        if (expense != null) {
            expenses.add(expense);
        }
    }

    @Override
    public String toString() {
        return String.format("Group[%s: %s, members=%d, expenses=%d]",
                groupId, name, members.size(), expenses.size());
    }
}
