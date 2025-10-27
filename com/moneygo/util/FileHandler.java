package com.moneygo.util;

import com.moneygo.model.Account;
import com.moneygo.model.Transaction;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    
    private static final String ACCOUNT_FILE = "accounts.txt";
    private static final String LOG_FILE = "transactions.log";

    public static List<Account> loadAccounts() {
        List<Account> accounts = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ACCOUNT_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\" + Account.DELIMITER);

                if (parts.length == 4) {
                    try {
                        String accNum = parts[0];
                        String name = parts[1];
                        String hash = parts[2];
                        double balance = Double.parseDouble(parts[3]);
                        
                        accounts.add(new Account(accNum, name, hash, balance));
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping malformed account balance line: " + line);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("INFO: Account data file not found. Starting with empty data.");
        } catch (IOException e) {
            System.err.println("FATAL ERROR loading accounts: " + e.getMessage());
        }
        return accounts;
    }

    public static void saveAccounts(List<Account> accounts) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ACCOUNT_FILE, false))) {
            for (Account acc : accounts) {
                bw.write(acc.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("FATAL ERROR saving accounts: " + e.getMessage());
        }
    }

    public static void appendTransaction(Transaction transaction) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            bw.write(transaction.toString());
            bw.newLine();
        } catch (IOException e) {
            System.err.println("FATAL ERROR appending transaction log: " + e.getMessage());
        }
    }

    public static List<Transaction> loadTransactionsForAccount(String accountNumber) {
        List<Transaction> history = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(LOG_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    Transaction t = Transaction.fromFileString(line);
                    if (t.getAccountNumber().equals(accountNumber) || t.getReceiverAccount().equals(accountNumber)) {
                         history.add(t);
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Skipping malformed log line: " + line);
                }
            }
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
            System.err.println("FATAL ERROR loading transaction history: " + e.getMessage());
        }
        return history;
    }
}