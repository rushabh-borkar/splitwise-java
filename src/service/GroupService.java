package service;

import model.Expense;
import model.Group;
import model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages groups, their members, and group-scoped expenses & balances.
 */
public class GroupService {
    private final Map<String, Group> groups;
    private final Map<String, BalanceTracking> groupBalances;
    private final BalanceTracking globalBalanceTracking;

    public GroupService() {
        this(null);
    }

    public GroupService(BalanceTracking globalBalanceTracking) {
        this.groups = new HashMap<>();
        this.groupBalances = new HashMap<>();
        this.globalBalanceTracking = globalBalanceTracking;
    }

    public Group createGroup(String groupId, String name, List<User> members) {
        Group group = new Group(groupId, name, members);
        groups.put(groupId, group);
        groupBalances.put(groupId, new BalanceTracking());
        return group;
    }

    public Group getGroup(String groupId) {
        return groups.get(groupId);
    }

    public void addMember(String groupId, User user) {
        Group group = requireGroup(groupId);
        group.addMember(user);
    }

    public void addGroupExpense(String groupId, Expense expense) {
        Group group = requireGroup(groupId);
        if (expense == null) {
            throw new IllegalArgumentException("Expense cannot be null");
        }
        if (!group.hasMember(expense.getPaidBy())) {
            throw new IllegalArgumentException("Payer must be a member of group " + group.getName());
        }
        for (User participant : expense.getParticipants()) {
            if (!group.hasMember(participant)) {
                throw new IllegalArgumentException(
                        participant.getName() + " is not a member of group " + group.getName());
            }
        }

        group.addExpense(expense);
        groupBalances.get(groupId).updateBalance(expense);
        if (globalBalanceTracking != null) {
            globalBalanceTracking.updateBalance(expense);
        }
    }

    public BalanceTracking getGroupBalanceTracking(String groupId) {
        requireGroup(groupId);
        return groupBalances.get(groupId);
    }

    public void showGroupBalances(String groupId) {
        Group group = requireGroup(groupId);
        System.out.println("=== Group Balances: " + group.getName() + " ===");
        groupBalances.get(groupId).showBalances();
    }

    public void showAllGroups() {
        for (Group group : groups.values()) {
            System.out.println(group);
        }
    }

    private Group requireGroup(String groupId) {
        Group group = groups.get(groupId);
        if (group == null) {
            throw new IllegalArgumentException("Group not found: " + groupId);
        }
        return group;
    }
}
