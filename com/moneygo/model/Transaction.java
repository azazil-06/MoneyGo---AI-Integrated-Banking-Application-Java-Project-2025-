package com.moneygo.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class Transaction {
    
    private final Date timestamp;
    private final String senderAccount;
    private final String receiverAccount;
    private final double amount;
    private final String type;

    public static final String DELIMITER = "|";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Transaction(String senderAccount, String receiverAccount, double amount, String type) {
        this.timestamp = new Date();
        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.type = type;
    }
    
    public Transaction(String accountNumber, String type, double amount, Date timestamp) {
        this.timestamp = timestamp;
        this.senderAccount = accountNumber;
        this.receiverAccount = "";
        this.amount = amount;
        this.type = type;
    }
    
    private Transaction(Date timestamp, String senderAccount, String receiverAccount, double amount, String type) {
        this.timestamp = timestamp;
        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.type = type;
    }

    public static Transaction fromFileString(String line) {
        String[] parts = line.split("\\" + DELIMITER);
        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid transaction log format.");
        }
        
        Date time = new Date(); // Simplified for compatibility
        String sender = parts[1];
        String receiver = parts[2];
        double amount = Double.parseDouble(parts[3]);
        String type = parts[4];
        
        return new Transaction(time, sender, receiver, amount, type);
    }

    @Override
    public String toString() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(timestamp) + DELIMITER + 
               senderAccount + DELIMITER + 
               receiverAccount + DELIMITER + 
               String.format("%.2f", amount) + DELIMITER + 
               type;
    }

    /**
     * Generates a display string specific to the user viewing the history.
     */
    public String getDisplayForUser(String loggedInAccountNum) {
        String time = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(timestamp);
        
        if (type.equals("TRANSFER_OUT")) {
            // Logged-in user was the sender
            return String.format("%s | SENT ₹%.2f to %s", time, amount, receiverAccount);
        } 
        
        if (type.equals("TRANSFER_IN")) {
            // Logged-in user was the receiver
            return String.format("%s | RECEIVED ₹%.2f from %s", time, amount, senderAccount);
        }

        if (type.equals("WITHDRAW")) {
             // Withdrawal transaction
             return String.format("%s | WITHDREW ₹%.2f", time, amount);
        }
        
        // SETUP or other misc.
        return String.format("%s | System Action: ₹%.2f (Type: %s)", time, amount, type);
    }
    
    public String getAccountNumber() {
        return senderAccount;
    }

    public String getReceiverAccount() {
        return receiverAccount;
    }
    
    public Date getTimestamp() {
        return timestamp;
    }
    
    public String getType() {
        return type;
    }
    
    public double getAmount() {
        return amount;
    }
}