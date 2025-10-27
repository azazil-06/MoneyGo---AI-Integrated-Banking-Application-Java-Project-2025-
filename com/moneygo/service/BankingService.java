package com.moneygo.service;

import com.moneygo.model.Account;
import com.moneygo.model.Transaction;
import com.moneygo.util.FileHandler;
import com.moneygo.util.HashingUtility;

import java.util.List;
import java.util.Random;

public class BankingService {
    
    private List<Account> accounts;

    public BankingService() {
        this.accounts = FileHandler.loadAccounts();
        
        if (accounts.isEmpty()) {
            setupInitialAccounts();
        }
    }
    
    private void setupInitialAccounts() {
        System.out.println("Setting up initial team accounts...");
        String defaultPassHash = HashingUtility.hashPassword("pass123"); 
        
        addAccount("Arjun", "Arjun Prasad", defaultPassHash, 100000.00);
        addAccount("Kasi", "Kashinath R Krishna", defaultPassHash, 100000.00);
        addAccount("Kannan", "Kannan Ramanan", defaultPassHash, 6.00);
        addAccount("Jeevan", "Jeevan Krishnan", defaultPassHash, 9.00);
        addAccount("Devanandha", "Devanandha S", defaultPassHash, 10000.00);
        addAccount("Neehara", "Neehara Anil KK", defaultPassHash, 10001.00);
        
        FileHandler.saveAccounts(accounts);
    }
    
    private void addAccount(String accNum, String name, String hash, double balance) {
        Account newAcc = new Account(accNum, name, hash, balance);
        accounts.add(newAcc);
        FileHandler.appendTransaction(new Transaction(accNum, "N/A", balance, "SETUP"));
    }

    public Account authenticate(String accountNumber, String password) {
        String providedHash = HashingUtility.hashPassword(password);
        if (providedHash == null) {
            return null;
        }
        
        for (Account acc : accounts) {
            if (acc.getAccountNumber().equalsIgnoreCase(accountNumber) && acc.getHashedPassword().equals(providedHash)) {
                return acc;
            }
        }
        return null;
    }
    
    public Account createNewAccount(String username, String rawPassword) {
        if (findAccount(username) != null) {
            return null; 
        }
        
        if (rawPassword.length() < 4) {
             System.err.println("Password must be at least 4 characters.");
             return null;
        }
        
        String newHash = HashingUtility.hashPassword(rawPassword);
        Account newAccount = new Account(username, username + " Customer", newHash, 0.00); 
        
        this.accounts.add(newAccount);
        FileHandler.saveAccounts(this.accounts);
        FileHandler.appendTransaction(new Transaction(username, "N/A", 0.00, "SETUP_NEW"));
        
        return newAccount;
    }

    public void transferMoney(Account sender, String receiverAccountNumber, double amount) 
            throws InsufficientFundsException, IllegalArgumentException {

        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive.");
        }
        if (sender.getAccountNumber().equalsIgnoreCase(receiverAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer money to yourself.");
        }
        
        Account receiver = findAccount(receiverAccountNumber);
        if (receiver == null) {
            throw new IllegalArgumentException("Receiver account number not found.");
        }
        
        sender.withdraw(amount);

        receiver.deposit(amount);

        FileHandler.saveAccounts(this.accounts);

        FileHandler.appendTransaction(new Transaction(sender.getAccountNumber(), receiver.getAccountNumber(), amount, "TRANSFER_OUT"));
        FileHandler.appendTransaction(new Transaction(receiver.getAccountNumber(), sender.getAccountNumber(), amount, "TRANSFER_IN"));
        
        System.out.println("Transfer of ₹" + String.format("%.2f", amount) + " successful.");
    }

    public void withdrawMoney(Account account, double amount) throws InsufficientFundsException, IllegalArgumentException {
        if (amount <= 0) {
             throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        
        account.withdraw(amount);
        FileHandler.saveAccounts(this.accounts);
        FileHandler.appendTransaction(new Transaction(account.getAccountNumber(), "N/A", amount, "WITHDRAW"));
        
        System.out.println("Withdrawal of ₹" + String.format("%.2f", amount) + " successful.");
    }


    public Account findAccount(String accountNumber) {
        for (Account acc : accounts) {
            if (acc.getAccountNumber().equalsIgnoreCase(accountNumber)) {
                return acc;
            }
        }
        return null;
    }
    
    public List<Transaction> getTransactionHistory(String accountNumber) {
        return FileHandler.loadTransactionsForAccount(accountNumber);
    }
}