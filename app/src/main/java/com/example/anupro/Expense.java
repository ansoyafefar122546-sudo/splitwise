package com.example.anupro;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an expense in the Splitwise app
 * Simple model class for beginners
 */
public class Expense {
    private String description;
    private double amount;
    private String paidBy; // Name of person who paid
    private List<String> sharedBy; // List of people who share this expense
    private String groupName; // Name of the group this expense belongs to

    public Expense(String description, double amount, String paidBy, List<String> sharedBy) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.sharedBy = sharedBy != null ? sharedBy : new ArrayList<>();
        this.groupName = ""; // Default to no group
    }

    public Expense(String description, double amount, String paidBy, List<String> sharedBy, String groupName) {
        this.description = description;
        this.amount = amount;
        this.paidBy = paidBy;
        this.sharedBy = sharedBy != null ? sharedBy : new ArrayList<>();
        this.groupName = groupName != null ? groupName : "";
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaidBy() {
        return paidBy;
    }

    public void setPaidBy(String paidBy) {
        this.paidBy = paidBy;
    }

    public List<String> getSharedBy() {
        return sharedBy;
    }

    public void setSharedBy(List<String> sharedBy) {
        this.sharedBy = sharedBy;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
}

