package com.example.anupro;

/**
 * Represents a person/friend in the Splitwise app
 * Simple model class for beginners
 */
public class Person {
    private String name;
    private double balance; // Positive = owes money, Negative = is owed money

    public Person(String name) {
        this.name = name;
        this.balance = 0.0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void addBalance(double amount) {
        this.balance += amount;
    }
}

