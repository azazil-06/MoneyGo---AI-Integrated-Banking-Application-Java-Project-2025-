package com.moneygo.app;

import com.moneygo.model.Account;
import com.moneygo.model.Transaction;
import com.moneygo.service.BankingService;
import com.moneygo.service.InsufficientFundsException;

import java.util.ArrayList;
import java.util.Random;

import java.util.List;
import java.util.Scanner;

public class MoneyGoApp {
    private static Scanner scanner = new Scanner(System.in);
    private static BankingService bankingService = new BankingService();
    private static Account loggedInAccount = null;
    private static Random random = new Random();
    private static List<String> financialTips = new ArrayList<>();
    
    static {
        // Populate with pre-defined financial tips
        financialTips.add("Consider setting up an emergency fund with 3-6 months of expenses.");
        financialTips.add("Try the 50/30/20 rule: 50% for needs, 30% for wants, and 20% for savings.");
        financialTips.add("Review your subscriptions monthly to eliminate unused services.");
        financialTips.add("Automate your savings by setting up recurring transfers on payday.");
        financialTips.add("Pay off high-interest debt first to minimize interest payments.");
        financialTips.add("Track your expenses for a month to identify areas where you can cut back.");
        financialTips.add("Consider investing in low-cost index funds for long-term growth.");
        financialTips.add("Set specific financial goals with deadlines to stay motivated.");
        financialTips.add("Review your credit report annually for errors or fraudulent activity.");
        financialTips.add("Create a budget and stick to it to avoid overspending.");
    }

    public static void main(String[] args) {
        System.out.println("--- Welcome to MoneyGo Banking Simulation ---");
        
        if (initialUserFlow()) {
            showCustomerTerminal();
        } else {
            System.out.println("Exiting application.");
        }
    }

    private static boolean initialUserFlow() {
        int choice = -1;
        while (choice != 3) {
            System.out.println("\n--- Select an Option ---");
            System.out.println("1. Existing User Login");
            System.out.println("2. Create New Account");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1:
                        return login();
                    case 2:
                        return createAccount();
                    case 3:
                        System.out.println("Goodbye!");
                        return false;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
        return false;
    }

    private static boolean login() {
        System.out.print("Enter Username (Account Number): ");
        String accNum = scanner.nextLine();
        
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        loggedInAccount = bankingService.authenticate(accNum, password);
        
        if (loggedInAccount != null) {
            System.out.println("\nLogin Successful. Welcome, " + loggedInAccount.getCustomerName() + "!");
            return true;
        }
        System.err.println("Login failed. Invalid username or password.");
        return false;
    }

    private static boolean createAccount() {
        System.out.println("\n--- New Account Creation ---");
        System.out.print("Choose a Username (must be unique): ");
        String username = scanner.nextLine();
        
        System.out.print("Choose a Password (4+ chars): ");
        String password = scanner.nextLine();

        loggedInAccount = bankingService.createNewAccount(username, password);
        
        if (loggedInAccount != null) {
            System.out.println("\nAccount Created Successfully. Welcome, " + loggedInAccount.getCustomerName() + "!");
            return true;
        }
        System.err.println("Account creation failed. Username might be taken or password too short.");
        return false;
    }

    private static void showCustomerTerminal() {
        int choice = -1;
        while (choice != 6) {
            System.out.println("\n--- Customer Terminal ---");
            System.out.println("1. Send Money (Transfer)");
            System.out.println("2. Withdraw Money");
            System.out.println("3. Get Balance");
            System.out.println("4. View Transaction History");
            System.out.println("5. Get AI Financial Tips");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1:
                        handleTransfer();
                        break;
                    case 2:
                        handleWithdraw();
                        break;
                    case 3:
                        viewBalance();
                        break;
                    case 4:
                        viewHistory();
                        break;
                    case 5:
                        showAIFinancialTips();
                        break;
                    case 6:
                        System.out.println("Thank you for using MoneyGo. Logging out.");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static void viewBalance() {
        Account currentAccount = bankingService.findAccount(loggedInAccount.getAccountNumber());
        if (currentAccount != null) {
            System.out.println("\n[BALANCE] Current Balance for " + currentAccount.getCustomerName() + 
                               ": ₹" + String.format("%.2f", currentAccount.getBalance()));
        }
    }

    private static void handleTransfer() {
        System.out.println("\n--- Send Money (Transfer) ---");
        System.out.print("Enter Receiver Username (Account Number): ");
        String receiverAccNum = scanner.nextLine();

        System.out.print("Enter Amount to Transfer: ");
        double amount;
        
        try {
            amount = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.err.println("Transfer failed: Invalid amount entered.");
            return;
        }

        try {
            bankingService.transferMoney(loggedInAccount, receiverAccNum, amount);
        } catch (InsufficientFundsException e) {
            System.err.println("Transfer failed: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Transfer failed: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred during transfer: " + e.getMessage());
        }
    }

    private static void handleWithdraw() {
        System.out.println("\n--- Withdraw Money ---");
        System.out.print("Enter Amount to Withdraw: ");
        double amount;
        
        try {
            amount = Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.err.println("Withdrawal failed: Invalid amount entered.");
            return;
        }

        try {
            bankingService.withdrawMoney(loggedInAccount, amount);
        } catch (InsufficientFundsException e) {
            System.err.println("Withdrawal failed: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Withdrawal failed: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred during withdrawal: " + e.getMessage());
        }
    }
    
    private static void viewHistory() {
        System.out.println("\n--- Transaction History ---");
        List<Transaction> history = bankingService.getTransactionHistory(loggedInAccount.getAccountNumber());
        
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        // --- CHANGE APPLIED HERE ---
        history.forEach(t -> System.out.println(t.getDisplayForUser(loggedInAccount.getAccountNumber())));
    }
    
    private static void showAIFinancialTips() {
        System.out.println("\n--- AI Financial Tips ---");
        System.out.println("Here are 3 personalized financial tips for you:");
        
        // Get 3 random tips from our list
        List<String> selectedTips = new ArrayList<>();
        List<Integer> usedIndexes = new ArrayList<>();
        
        int tipCount = Math.min(3, financialTips.size());
        
        for (int i = 0; i < tipCount; i++) {
            int index;
            do {
                index = random.nextInt(financialTips.size());
            } while (usedIndexes.contains(index));
            
            usedIndexes.add(index);
            selectedTips.add(financialTips.get(index));
        }
        
        // Display the tips
        for (int i = 0; i < selectedTips.size(); i++) {
            System.out.println((i + 1) + ". " + selectedTips.get(i));
        }
        
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }
}