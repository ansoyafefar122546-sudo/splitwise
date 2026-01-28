package com.example.anupro;

import java.util.ArrayList;
import java.util.List;

/**
 * DataManager class to share data between activities
 * Uses Singleton pattern for beginners to understand
 */
public class DataManager {
    private static DataManager instance;
    private List<Person> friends;
    private List<Expense> expenses;
    private List<Group> groups;

    // Private constructor to prevent instantiation
    private DataManager() {
        friends = new ArrayList<>();
        expenses = new ArrayList<>();
        groups = new ArrayList<>();
    }

    // Get the single instance of DataManager
    public static synchronized DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    // Friends methods
    public List<Person> getFriends() {
        return friends;
    }

    public void addFriend(Person friend) {
        friends.add(friend);
    }

    public void removeFriend(Person friend) {
        friends.remove(friend);
    }

    public Person getFriendByName(String name) {
        for (Person friend : friends) {
            if (friend.getName().equalsIgnoreCase(name)) {
                return friend;
            }
        }
        return null;
    }

    // Expenses methods
    public List<Expense> getExpenses() {
        return expenses;
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
        calculateBalances();
    }

    public void removeExpense(Expense expense) {
        expenses.remove(expense);
        // Recalculate all balances
        resetBalances();
        calculateBalances();
    }

    // Calculate balances based on all expenses
    private void calculateBalances() {
        // Reset all balances first
        resetBalances();

        // Recalculate based on all expenses
        for (Expense expense : expenses) {
            double amount = expense.getAmount();
            String paidBy = expense.getPaidBy();
            List<String> sharedBy = expense.getSharedBy();

            if (sharedBy.isEmpty()) {
                continue;
            }

            double splitAmount = amount / sharedBy.size();

            for (Person friend : friends) {
                String friendName = friend.getName();

                if (friendName.equalsIgnoreCase(paidBy)) {
                    // Person who paid gets money back from others
                    friend.addBalance(-amount + splitAmount);
                } else if (sharedBy.contains(friendName)) {
                    // Other sharers owe their share
                    friend.addBalance(splitAmount);
                }
            }
        }
    }

    // Reset all friend balances to zero
    private void resetBalances() {
        for (Person friend : friends) {
            friend.setBalance(0.0);
        }
    }

    // Get friend count
    public int getFriendCount() {
        return friends.size();
    }

    // Get expense count
    public int getExpenseCount() {
        return expenses.size();
    }

    // Groups methods
    public List<Group> getGroups() {
        return groups;
    }

    public void addGroup(Group group) {
        groups.add(group);
    }

    public void removeGroup(Group group) {
        // Remove all expenses in this group first
        List<Expense> expensesToRemove = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getGroupName().equals(group.getName())) {
                expensesToRemove.add(expense);
            }
        }
        for (Expense expense : expensesToRemove) {
            removeExpense(expense);
        }
        groups.remove(group);
    }

    public Group getGroupByName(String name) {
        for (Group group : groups) {
            if (group.getName().equalsIgnoreCase(name)) {
                return group;
            }
        }
        return null;
    }

    // Get expenses by group
    public List<Expense> getExpensesByGroup(String groupName) {
        List<Expense> groupExpenses = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getGroupName().equals(groupName)) {
                groupExpenses.add(expense);
            }
        }
        return groupExpenses;
    }

    // Get group count
    public int getGroupCount() {
        return groups.size();
    }
}

