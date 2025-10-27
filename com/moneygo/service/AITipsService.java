package com.moneygo.service;

import com.moneygo.model.Account;
import com.moneygo.model.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Enhanced service class that provides personalized financial tips and account analysis
 * using a simulated AI approach without external API calls.
 */
public class AITipsService {
    private static final Random random = new Random();
    private static final List<String> generalFinancialTips = new ArrayList<>();
    private static final List<String> savingsTips = new ArrayList<>();
    private static final List<String> spendingTips = new ArrayList<>();
    private static final List<String> investmentTips = new ArrayList<>();
    private static final List<String> budgetingTips = new ArrayList<>();
    private static final Map<String, List<String>> categoryTips = new HashMap<>();
    
    static {
        // Populate with pre-defined financial tips
        generalFinancialTips.add("Consider setting up an emergency fund with 3-6 months of expenses.");
        generalFinancialTips.add("Try the 50/30/20 rule: 50% for needs, 30% for wants, and 20% for savings.");
        generalFinancialTips.add("Review your subscriptions monthly to eliminate unused services.");
        generalFinancialTips.add("Automate your savings by setting up recurring transfers on payday.");
        generalFinancialTips.add("Pay off high-interest debt first to minimize interest payments.");
        generalFinancialTips.add("Track your expenses for a month to identify areas where you can cut back.");
        generalFinancialTips.add("Consider investing in low-cost index funds for long-term growth.");
        generalFinancialTips.add("Set specific financial goals with deadlines to stay motivated.");
        generalFinancialTips.add("Review your credit report annually for errors or fraudulent activity.");
        generalFinancialTips.add("Create a budget and stick to it to avoid overspending.");
        generalFinancialTips.add("Consider using cash for discretionary spending to be more mindful of purchases.");
        generalFinancialTips.add("Look for ways to increase your income through side hustles or skill development.");
        generalFinancialTips.add("Save for retirement early to take advantage of compound interest.");
        generalFinancialTips.add("Negotiate bills and subscriptions annually to get better rates.");
        generalFinancialTips.add("Avoid impulse purchases by implementing a 24-hour rule before buying non-essentials.");
        
        // Savings-specific tips
        savingsTips.add("Try the 'save first, spend later' approach by automatically transferring a portion of your income to savings.");
        savingsTips.add("Challenge yourself to a 'no-spend' week each month to boost your savings rate.");
        savingsTips.add("Consider high-yield savings accounts for your emergency fund to earn more interest.");
        savingsTips.add("Set up separate savings accounts for different financial goals to track progress better.");
        savingsTips.add("Use apps that round up purchases and save the difference to build savings effortlessly.");
        
        // Spending-specific tips
        spendingTips.add("Review your last 3 months of expenses to identify and eliminate unnecessary spending patterns.");
        spendingTips.add("Consider using cashback credit cards for regular purchases to earn rewards on necessary spending.");
        spendingTips.add("Try meal planning and grocery lists to reduce food waste and impulsive food purchases.");
        spendingTips.add("Look for free or low-cost alternatives for entertainment and leisure activities.");
        spendingTips.add("Before making a purchase, calculate how many hours you need to work to afford it.");
        
        // Investment tips
        investmentTips.add("Consider dollar-cost averaging to reduce the impact of market volatility on your investments.");
        investmentTips.add("Diversify your investment portfolio across different asset classes to manage risk.");
        investmentTips.add("Look into tax-advantaged investment accounts like IRAs or 401(k)s for retirement savings.");
        investmentTips.add("Rebalance your investment portfolio annually to maintain your desired asset allocation.");
        investmentTips.add("Consider robo-advisors for low-cost automated investment management if you're a beginner.");
        
        // Budgeting tips
        budgetingTips.add("Try zero-based budgeting where every dollar of income is assigned a specific purpose.");
        budgetingTips.add("Review and adjust your budget monthly to account for changing expenses and priorities.");
        budgetingTips.add("Use the envelope method for categories where you tend to overspend to enforce limits.");
        budgetingTips.add("Include occasional treats in your budget to make it sustainable long-term.");
        budgetingTips.add("Track your net worth monthly as a motivating measure of your financial progress.");
        
        // Organize tips by category for easier access
        categoryTips.put("general", generalFinancialTips);
        categoryTips.put("savings", savingsTips);
        categoryTips.put("spending", spendingTips);
        categoryTips.put("investment", investmentTips);
        categoryTips.put("budgeting", budgetingTips);
    }
    
    /**
     * Returns a random financial tip from the general list.
     * @return A financial tip as a String
     */
    public String getRandomTip() {
        int index = random.nextInt(generalFinancialTips.size());
        return generalFinancialTips.get(index);
    }
    
    /**
     * Returns multiple random financial tips from the general list.
     * @param count Number of tips to return
     * @return List of financial tips
     */
    public List<String> getMultipleTips(int count) {
        return getMultipleTipsFromCategory("general", count);
    }
    
    /**
     * Returns multiple random financial tips from a specific category.
     * @param category The category of tips to retrieve
     * @param count Number of tips to return
     * @return List of financial tips from the specified category
     */
    public List<String> getMultipleTipsFromCategory(String category, int count) {
        List<String> tipsSource = categoryTips.getOrDefault(category.toLowerCase(), generalFinancialTips);
        List<String> selectedTips = new ArrayList<>();
        List<Integer> usedIndexes = new ArrayList<>();
        
        // Ensure we don't request more tips than available
        int tipCount = Math.min(count, tipsSource.size());
        
        for (int i = 0; i < tipCount; i++) {
            int index;
            do {
                index = random.nextInt(tipsSource.size());
            } while (usedIndexes.contains(index));
            
            usedIndexes.add(index);
            selectedTips.add(tipsSource.get(index));
        }
        
        return selectedTips;
    }
    
    /**
     * Analyzes an account and provides personalized financial advice based on balance and transactions.
     * This simulates AI analysis without actually using machine learning.
     * 
     * @param account The account to analyze
     * @param transactions Recent transactions for the account (can be null)
     * @return Personalized financial advice
     */
    public String getPersonalizedAdvice(Account account, List<Transaction> transactions) {
        double balance = account.getBalance();
        StringBuilder advice = new StringBuilder();
        
        advice.append("Hello ").append(account.getCustomerName()).append(", ");
        advice.append("based on my analysis of your financial situation, here's my personalized advice:\n\n");
        
        // Balance-based advice
        if (balance < 500) {
            advice.append("🚨 Low Balance Alert: Your current balance of $").append(String.format("%.2f", balance))
                  .append(" is below the recommended minimum. Consider adding funds to avoid potential fees and ensure you can cover unexpected expenses.\n\n");
            advice.append("Tip: ").append(getMultipleTipsFromCategory("savings", 1).get(0)).append("\n\n");
        } else if (balance > 10000) {
            advice.append("💰 Excess Cash Alert: Your balance of $").append(String.format("%.2f", balance))
                  .append(" might be earning minimal interest. Consider investing a portion for potential higher returns.\n\n");
            advice.append("Tip: ").append(getMultipleTipsFromCategory("investment", 1).get(0)).append("\n\n");
        } else {
            advice.append("✅ Your current balance of $").append(String.format("%.2f", balance))
                  .append(" is in a healthy range. Keep up the good work!\n\n");
            advice.append("Tip: ").append(getMultipleTipsFromCategory("general", 1).get(0)).append("\n\n");
        }
        
        // Add a random budgeting tip
        advice.append("Budgeting Insight: ").append(getMultipleTipsFromCategory("budgeting", 1).get(0)).append("\n\n");
        
        // Transaction analysis (if available)
        if (transactions != null && !transactions.isEmpty()) {
            advice.append("Based on your recent transaction history, I notice you could optimize your spending patterns. ")
                  .append(getMultipleTipsFromCategory("spending", 1).get(0));
        }
        
        return advice.toString();
    }
    
    /**
     * Generates a financial health score based on account information.
     * This is a simulated score between 0-100.
     * 
     * @param account The account to analyze
     * @return A financial health score between 0-100
     */
    public int getFinancialHealthScore(Account account) {
        // This is a simplified simulation - a real implementation would use more factors
        double balance = account.getBalance();
        
        // Base score between 50-80
        int baseScore = 50 + random.nextInt(31);
        
        // Adjust based on balance
        if (balance < 100) {
            baseScore -= 20;
        } else if (balance < 500) {
            baseScore -= 10;
        } else if (balance > 5000) {
            baseScore += 10;
        } else if (balance > 10000) {
            baseScore += 15;
        }
        
        // Ensure score is between 0-100
        return Math.max(0, Math.min(100, baseScore));
    }
}