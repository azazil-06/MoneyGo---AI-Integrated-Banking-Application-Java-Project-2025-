package com.moneygo.model;

import com.moneygo.service.InsufficientFundsException;
import java.io.Serializable;

public class Account implements Serializable {
    
    private final String accountNumber;
    private final String customerName;
    private final String hashedPassword;
    private double balance;

    public static final String DELIMITER = "|"; 

    public Account(String accountNumber, String customerName, String hashedPassword, double balance) {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.hashedPassword = hashedPassword;
        this.balance = balance;
    }

    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (this.balance < amount) {
            throw new InsufficientFundsException(
                "Insufficient funds. Current balance: $" + String.format("%.2f", this.balance)
            );
        }
        this.balance -= amount;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        this.balance += amount;
    }

    @Override
    public String toString() {
        return accountNumber + DELIMITER + 
               customerName + DELIMITER + 
               hashedPassword + DELIMITER + 
               String.format("%.2f", balance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public double getBalance() {
        return balance;
    }
}