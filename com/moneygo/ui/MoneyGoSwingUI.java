package com.moneygo.ui;

import com.moneygo.model.Account;
import com.moneygo.model.Transaction;
import com.moneygo.service.AITipsService;
import com.moneygo.service.BankingService;
import com.moneygo.service.InsufficientFundsException;
import com.moneygo.util.FileHandler;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 * Swing-based UI for the MoneyGo application
 */
public class MoneyGoSwingUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private BankingService bankingService;
    private AITipsService aiTipsService;
    private Account currentAccount;
    private List<Transaction> recentTransactions;
    
    // UI Components
    private JPanel mainPanel;
    private JPanel loginPanel;
    private JPanel dashboardPanel;
    private JPanel aiTipsPanel;
    private JPanel accountOverviewPanel;
    private JPanel transactionsPanel;
    private JPanel actionsPanel;
    private JPanel spendingGraphPanel;
    private JPanel budgetPanel;
    
    // Theme colors
    private final Color DARK_BG = new Color(33, 37, 41);
    private final Color DARK_PANEL_BG = new Color(52, 58, 64);
    private final Color LIGHT_BG = new Color(248, 249, 250);
    private final Color LIGHT_PANEL_BG = new Color(255, 255, 255);
    
    private final Color ACCENT_COLOR = new Color(0, 123, 255);
    private final Color ACCENT_COLOR_SECONDARY = new Color(102, 16, 242);
    private final Color SUCCESS_COLOR = new Color(40, 167, 69);
    private final Color DANGER_COLOR = new Color(220, 53, 69);
    private final Color WARNING_COLOR = new Color(255, 193, 7);
    private final Color TEXT_COLOR = new Color(33, 37, 41);
    private final Color TEXT_LIGHT_COLOR = new Color(248, 249, 250);
    
    // Current theme flag
    private boolean darkModeEnabled = false;
    
    // Colors for the spending graph
    private final Color[] GRAPH_COLORS = {
        new Color(0, 123, 255),
        new Color(255, 99, 132),
        new Color(54, 162, 235),
        new Color(255, 206, 86),
        new Color(153, 102, 255)
    };
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton createAccountButton;
    
    private JLabel balanceLabel;
    private JLabel accountNumberLabel;
    private JLabel customerNameLabel;
    private JLabel healthScoreLabel;
    private JProgressBar healthScoreBar;
    
    private JTextArea aiAdviceArea;
    private JButton refreshAdviceButton;
    
    private JTextField amountField;
    private JButton depositButton;
    private JButton withdrawButton;
    private JButton logoutButton;
    private JToggleButton darkModeToggle;
    
    private JTextArea transactionsArea;
    private JComboBox<String> transactionFilterCombo;
    private JTextField searchTransactionField;
    
    /**
     * Constructor
     */
    public MoneyGoSwingUI() {
        bankingService = new BankingService();
        aiTipsService = new AITipsService();
        recentTransactions = new ArrayList<>();
        
        setupUI();
    }
    
    /**
     * Set up the UI components
     */
    private void setupUI() {
        setTitle("MoneyGo - Smart Banking");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        
        mainPanel = new JPanel(new CardLayout());
        
        // Create login panel
        createLoginPanel();
        
        // Create dashboard panel
        createDashboardPanel();
        
        // Add panels to main panel
        mainPanel.add(loginPanel, "login");
        mainPanel.add(dashboardPanel, "dashboard");
        
        // Show login panel initially
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        cl.show(mainPanel, "login");
        
        add(mainPanel);
    }
    

    
    /**
     * Create the login panel
     */
    private void createLoginPanel() {
        loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));
        loginPanel.setBorder(new EmptyBorder(50, 50, 50, 50));
        loginPanel.setBackground(Color.WHITE);
        
        // App title with gradient panel
        JPanel titlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, ACCENT_COLOR, w, h, new Color(0, 183, 255));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, w, h, 15, 15);
            }
        };
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setMaximumSize(new Dimension(400, 120));
        titlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // App title
        JLabel titleLabel = new JLabel("MoneyGo");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 42));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Smart Banking with AI Insights");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 18));
        subtitleLabel.setForeground(Color.WHITE);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        titlePanel.add(Box.createVerticalStrut(20));
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);
        titlePanel.add(Box.createVerticalStrut(20));
        
        // Username field
        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        usernamePanel.setBackground(Color.WHITE);
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setForeground(Color.BLACK);
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        usernameField = new JTextField(20);
        usernamePanel.add(usernameLabel);
        usernamePanel.add(usernameField);
        
        // Password field
        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        passwordPanel.setBackground(Color.WHITE);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(Color.BLACK);
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));
        passwordField = new JPasswordField(20);
        passwordPanel.add(passwordLabel);
        passwordPanel.add(passwordField);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.WHITE);
        loginButton = new JButton("Login");
        loginButton.setBackground(ACCENT_COLOR);
        loginButton.setForeground(Color.BLACK);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        createAccountButton = new JButton("Create Account");
        createAccountButton.setBackground(ACCENT_COLOR);
        createAccountButton.setForeground(Color.BLACK);
        createAccountButton.setFont(new Font("Arial", Font.BOLD, 14));
        
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login();
            }
        });
        
        createAccountButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createAccount();
            }
        });
        
        buttonPanel.add(loginButton);
        buttonPanel.add(createAccountButton);
        
        // Style the buttons
        loginButton.setBackground(new Color(0, 123, 255));
        loginButton.setForeground(Color.BLACK);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        
        createAccountButton.setBackground(new Color(40, 167, 69));
        createAccountButton.setForeground(Color.BLACK);
        createAccountButton.setFont(new Font("Arial", Font.BOLD, 14));
        createAccountButton.setFocusPainted(false);
        
        // Add components to login panel
        loginPanel.add(Box.createVerticalGlue());
        loginPanel.add(titlePanel);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        loginPanel.add(usernamePanel);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        loginPanel.add(passwordPanel);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        loginPanel.add(buttonPanel);
        loginPanel.add(Box.createVerticalGlue());
    }
    
    /**
     * Create the dashboard panel
     */
    private void createDashboardPanel() {
        dashboardPanel = new JPanel(new BorderLayout());
        dashboardPanel.setBackground(darkModeEnabled ? DARK_BG : LIGHT_BG);
        
        // Header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ACCENT_COLOR);
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        JLabel appLabel = new JLabel("MoneyGo Dashboard");
        appLabel.setFont(new Font("Arial", Font.BOLD, 24));
        appLabel.setForeground(Color.WHITE);
        
        // Right side panel for buttons
        JPanel headerButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        headerButtonsPanel.setOpaque(false);
        
        // Dark mode toggle
        darkModeToggle = new JToggleButton(darkModeEnabled ? "Light Mode" : "Dark Mode");
        darkModeToggle.setFont(new Font("Arial", Font.BOLD, 12));
        darkModeToggle.setFocusPainted(false);
        darkModeToggle.setSelected(darkModeEnabled);
        darkModeToggle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleDarkMode();
            }
        });
        
        logoutButton = new JButton("Logout");
        logoutButton.setBackground(DANGER_COLOR);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        
        headerButtonsPanel.add(darkModeToggle);
        headerButtonsPanel.add(logoutButton);
        
        headerPanel.add(appLabel, BorderLayout.WEST);
        headerPanel.add(headerButtonsPanel, BorderLayout.EAST);
        
        // Content panel
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        contentPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        // Left panel - Account overview and actions
        JPanel leftPanel = new JPanel(new BorderLayout());
        
        // Account overview panel
        createAccountOverviewPanel();
        
        // Actions panel
        createActionsPanel();
        
        leftPanel.add(accountOverviewPanel, BorderLayout.CENTER);
        leftPanel.add(actionsPanel, BorderLayout.SOUTH);
        
        // Right panel - AI Tips, Spending Graph and Transactions
        JPanel rightPanel = new JPanel(new BorderLayout());
        
        // AI Tips panel
        createAITipsPanel();
        
        // Create spending graph panel
        createSpendingGraphPanel();
        
        // Transactions panel
        createTransactionsPanel();
        
        // Create budget panel
        createBudgetPanel();
        
        // Add panels to a tabbed pane for better organization
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("AI Advisor", aiTipsPanel);
        tabbedPane.addTab("Spending Analysis", spendingGraphPanel);
        tabbedPane.addTab("Budget Tracker", budgetPanel);
        tabbedPane.addTab("Transactions", transactionsPanel);
        
        rightPanel.add(tabbedPane, BorderLayout.CENTER);
        
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        
        // Add components to dashboard panel
        dashboardPanel.add(headerPanel, BorderLayout.NORTH);
        dashboardPanel.add(contentPanel, BorderLayout.CENTER);
    }
    
    /**
     * Create the account overview panel
     */
    private void createAccountOverviewPanel() {
        accountOverviewPanel = new JPanel();
        accountOverviewPanel.setLayout(new BoxLayout(accountOverviewPanel, BoxLayout.Y_AXIS));
        TitledBorder titledBorder = BorderFactory.createTitledBorder("Account Overview");
        titledBorder.setTitleColor(Color.BLACK);
        accountOverviewPanel.setBorder(titledBorder);
        accountOverviewPanel.setBackground(Color.WHITE);
        
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        infoPanel.setBackground(Color.WHITE);
        
        accountNumberLabel = new JLabel("Account Number: 018563");
        accountNumberLabel.setForeground(Color.BLACK);
        accountNumberLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        customerNameLabel = new JLabel("Customer Name: Arjun Prasad");
        customerNameLabel.setForeground(Color.BLACK);
        customerNameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        balanceLabel = new JLabel("Balance: ");
        balanceLabel.setForeground(Color.BLACK);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        infoPanel.add(accountNumberLabel);
        infoPanel.add(customerNameLabel);
        infoPanel.add(balanceLabel);
        
        JPanel healthPanel = new JPanel(new BorderLayout(5, 5));
        healthPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        healthPanel.setBackground(Color.WHITE);
        
        healthScoreLabel = new JLabel("Financial Health Score: 0");
        healthScoreLabel.setForeground(Color.BLACK);
        healthScoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        healthScoreBar = new JProgressBar(0, 100);
        healthScoreBar.setStringPainted(true);
        healthScoreBar.setPreferredSize(new Dimension(healthScoreBar.getPreferredSize().width, 10)); // Make health bar smaller
        healthScoreBar.setMaximumSize(new Dimension(300, 10)); // Limit maximum width
        healthScoreBar.setForeground(ACCENT_COLOR);
        healthScoreBar.setFont(new Font("Arial", Font.BOLD, 12));
        
        healthPanel.add(healthScoreLabel, BorderLayout.NORTH);
        healthPanel.add(healthScoreBar, BorderLayout.CENTER);
        
        accountOverviewPanel.add(infoPanel);
        accountOverviewPanel.add(healthPanel);
    }
    
    /**
     * Create the actions panel
     */
    private JTextField transferAccountField;
    private JButton transferButton;
    
    private void createActionsPanel() {
        actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        TitledBorder titledBorder = BorderFactory.createTitledBorder("Actions");
        titledBorder.setTitleColor(Color.BLACK);
        actionsPanel.setBorder(titledBorder);
        actionsPanel.setBackground(Color.WHITE);
        
        JPanel amountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        amountPanel.setBackground(Color.WHITE);
        JLabel amountLabel = new JLabel("Amount: (in Rs)");
        amountLabel.setForeground(Color.BLACK);
        amountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        amountField = new JTextField(10);
        amountField.setFont(new Font("Arial", Font.PLAIN, 14));
        amountField.setForeground(Color.BLACK);
        amountPanel.add(amountLabel);
        amountPanel.add(amountField);
        
        JPanel transferPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        transferPanel.setBackground(Color.WHITE);
        JLabel transferLabel = new JLabel("Transfer to Account:");
        transferLabel.setForeground(Color.BLACK);
        transferLabel.setFont(new Font("Arial", Font.BOLD, 14));
        transferAccountField = new JTextField(15);
        transferAccountField.setFont(new Font("Arial", Font.PLAIN, 14));
        transferAccountField.setForeground(Color.BLACK);
        transferPanel.add(transferLabel);
        transferPanel.add(transferAccountField);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);
        
        depositButton = new JButton("Deposit");
        depositButton.setBackground(new Color(40, 167, 69));
        depositButton.setForeground(Color.BLACK);
        depositButton.setFont(new Font("Arial", Font.BOLD, 14));
        depositButton.setFocusPainted(false);
        
        withdrawButton = new JButton("Withdraw");
        withdrawButton.setBackground(new Color(220, 53, 69));
        withdrawButton.setForeground(Color.BLACK);
        withdrawButton.setFont(new Font("Arial", Font.BOLD, 14));
        withdrawButton.setFocusPainted(false);
        
        transferButton = new JButton("Transfer");
        transferButton.setBackground(new Color(0, 123, 255));
        transferButton.setForeground(Color.BLACK);
        transferButton.setFont(new Font("Arial", Font.BOLD, 14));
        transferButton.setFocusPainted(false);
        
        depositButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deposit();
            }
        });
        
        withdrawButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                withdraw();
            }
        });
        
        transferButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                transfer();
            }
        });
        
        buttonPanel.add(depositButton);
        buttonPanel.add(withdrawButton);
        buttonPanel.add(transferButton);
        
        actionsPanel.add(amountPanel);
        actionsPanel.add(transferPanel);
        actionsPanel.add(buttonPanel);
    }
    
    /**
     * Create the AI tips panel
     */
    private void createAITipsPanel() {
        aiTipsPanel = new JPanel(new BorderLayout());
        aiTipsPanel.setBorder(BorderFactory.createTitledBorder("AI Financial Advisor"));
        aiTipsPanel.setBackground(Color.WHITE);
        
        aiAdviceArea = new JTextArea(8, 30);
        aiAdviceArea.setEditable(false);
        aiAdviceArea.setLineWrap(true);
        aiAdviceArea.setWrapStyleWord(true);
        aiAdviceArea.setBackground(Color.WHITE);
        aiAdviceArea.setForeground(Color.BLACK);
        aiAdviceArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        aiAdviceArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(aiAdviceArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        refreshAdviceButton = new JButton("Get New Advice");
        refreshAdviceButton.setBackground(ACCENT_COLOR);
        refreshAdviceButton.setForeground(Color.BLUE);
        refreshAdviceButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshAdviceButton.setFocusPainted(false);
        refreshAdviceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateAIAdvice();
            }
        });
        
        aiTipsPanel.add(scrollPane, BorderLayout.CENTER);
        aiTipsPanel.add(refreshAdviceButton, BorderLayout.SOUTH);
    }
    
    /**
     * Create the spending graph panel
     */
    private void createSpendingGraphPanel() {
        spendingGraphPanel = new JPanel(new BorderLayout());
        spendingGraphPanel.setBorder(BorderFactory.createTitledBorder("Monthly Spending Analysis"));
        
        // Create a custom panel for the graph
        JPanel graphPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int width = getWidth();
                int height = getHeight();
                int padding = 50;
                
                // Draw axes
                g2d.setColor(Color.BLACK);
                g2d.drawLine(padding, height - padding, width - padding, height - padding); // X-axis
                g2d.drawLine(padding, height - padding, padding, padding); // Y-axis
                
                // Draw labels
                String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun"};
                int xAxisLength = width - 2 * padding;
                int barWidth = xAxisLength / months.length - 10;
                
                // Draw fake data - spending categories
                String[] categories = {"Food", "Transport", "Entertainment", "Bills", "Shopping"};
                double[][] data = {
                    {500, 450, 600, 550, 700, 650},   // Food
                    {300, 350, 250, 400, 350, 300},   // Transport
                    {200, 250, 300, 150, 200, 350},   // Entertainment
                    {400, 400, 400, 400, 400, 400},   // Bills
                    {150, 200, 250, 300, 150, 200}    // Shopping
                };
                
                // Find max value for scaling
                double maxValue = 0;
                for (int i = 0; i < months.length; i++) {
                    double monthTotal = 0;
                    for (int j = 0; j < categories.length; j++) {
                        monthTotal += data[j][i];
                    }
                    maxValue = Math.max(maxValue, monthTotal);
                }
                
                // Draw bars
                for (int i = 0; i < months.length; i++) {
                    int x = padding + i * (xAxisLength / months.length) + 5;
                    double currentHeight = 0;
                    
                    // Draw stacked bar segments
                    for (int j = 0; j < categories.length; j++) {
                        double value = data[j][i];
                        int barHeight = (int)((value / maxValue) * (height - 2 * padding));
                        
                        g2d.setColor(GRAPH_COLORS[j % GRAPH_COLORS.length]);
                        g2d.fillRect(x, (int)(height - padding - currentHeight - barHeight), barWidth, barHeight);
                        g2d.setColor(Color.BLACK);
                        g2d.drawRect(x, (int)(height - padding - currentHeight - barHeight), barWidth, barHeight);
                        
                        currentHeight += barHeight;
                    }
                    
                    // Draw month labels
                    g2d.setColor(Color.BLACK);
                    g2d.drawString(months[i], x + barWidth/2 - 10, height - padding + 20);
                }
                
                // Draw legend
                int legendX = width - 150;
                int legendY = 50;
                
                for (int i = 0; i < categories.length; i++) {
                    g2d.setColor(GRAPH_COLORS[i % GRAPH_COLORS.length]);
                    g2d.fillRect(legendX, legendY + i * 20, 15, 15);
                    g2d.setColor(Color.BLACK);
                    g2d.drawRect(legendX, legendY + i * 20, 15, 15);
                    g2d.drawString(categories[i], legendX + 20, legendY + i * 20 + 12);
                }
                
                // Draw title
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                g2d.drawString("Monthly Spending Breakdown", width/2 - 100, 30);
            }
        };
        
        graphPanel.setPreferredSize(new Dimension(600, 400));
        spendingGraphPanel.add(graphPanel, BorderLayout.CENTER);
        
        // Add a note
        JLabel noteLabel = new JLabel("Note: This graph shows your spending patterns over the last 6 months");
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        spendingGraphPanel.add(noteLabel, BorderLayout.SOUTH);
    }
    
    /**
     * Create the transactions panel
     */
    private void createTransactionsPanel() {
        transactionsPanel = new JPanel(new BorderLayout());
        transactionsPanel.setBorder(BorderFactory.createTitledBorder("Recent Transactions"));
        
        // Top panel with title and controls
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setBackground(darkModeEnabled ? DARK_PANEL_BG : LIGHT_PANEL_BG);
        
        JLabel filterLabel = new JLabel("Filter:");
        filterLabel.setForeground(darkModeEnabled ? TEXT_LIGHT_COLOR : TEXT_COLOR);
        
        transactionFilterCombo = new JComboBox<>(new String[]{"All", "Deposits", "Withdrawals", "Transfers"});
        transactionFilterCombo.addActionListener(e -> filterTransactions());
        
        searchTransactionField = new JTextField(15);
        searchTransactionField.setToolTipText("Search transactions");
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> filterTransactions());
        
        topPanel.add(filterLabel);
        topPanel.add(transactionFilterCombo);
        topPanel.add(searchTransactionField);
        topPanel.add(searchButton);
        
        // Transaction list with improved styling
        transactionsArea = new JTextArea();
        transactionsArea.setEditable(false);
        transactionsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        transactionsArea.setBackground(darkModeEnabled ? new Color(45, 45, 45) : Color.WHITE);
        transactionsArea.setForeground(darkModeEnabled ? TEXT_LIGHT_COLOR : TEXT_COLOR);
        
        JScrollPane scrollPane = new JScrollPane(transactionsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        // Add sort buttons
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortPanel.setBackground(darkModeEnabled ? DARK_PANEL_BG : LIGHT_PANEL_BG);
        
        JButton sortDateButton = new JButton("Sort by Date");
        sortDateButton.addActionListener(e -> sortTransactionsByDate());
        
        JButton sortAmountButton = new JButton("Sort by Amount");
        sortAmountButton.addActionListener(e -> sortTransactionsByAmount());
        
        sortPanel.add(sortDateButton);
        sortPanel.add(sortAmountButton);
        
        transactionsPanel.add(topPanel, BorderLayout.NORTH);
        transactionsPanel.add(scrollPane, BorderLayout.CENTER);
        transactionsPanel.add(sortPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Filter transactions based on selected criteria
     */
    private void filterTransactions() {
        String filterType = (String) transactionFilterCombo.getSelectedItem();
        String searchText = searchTransactionField.getText().toLowerCase();
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        
        for (Transaction transaction : recentTransactions) {
            // Apply type filter
            if (!filterType.equals("All")) {
                if (filterType.equals("Deposits") && !transaction.getType().equals("DEPOSIT")) {
                    continue;
                } else if (filterType.equals("Withdrawals") && !transaction.getType().equals("WITHDRAW")) {
                    continue;
                } else if (filterType.equals("Transfers") && !transaction.getType().equals("TRANSFER")) {
                    continue;
                }
            }
            
            // Apply search filter
            String transactionStr = dateFormat.format(transaction.getTimestamp()) + 
                                   " | " + transaction.getType() + 
                                   " | $" + String.format("%.2f", Math.abs(transaction.getAmount()));
            
            if (!searchText.isEmpty() && !transactionStr.toLowerCase().contains(searchText)) {
                continue;
            }
            
            // Add to display
            sb.append(transactionStr).append("\n");
        }
        
        transactionsArea.setText(sb.toString());
    }
    
    /**
     * Sort transactions by date
     */
    private void sortTransactionsByDate() {
        recentTransactions.sort((t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()));
        updateTransactions();
    }
    
    /**
     * Sort transactions by amount
     */
    private void sortTransactionsByAmount() {
        recentTransactions.sort((t1, t2) -> Double.compare(Math.abs(t2.getAmount()), Math.abs(t1.getAmount())));
        updateTransactions();
    }
    
    /**
     * Login action
     */
    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password", "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        currentAccount = bankingService.authenticate(username, password);
        
        if (currentAccount != null) {
            // Login successful
            updateDashboard();
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "dashboard");
        } else {
            // Login failed
            JOptionPane.showMessageDialog(this, "Invalid username or password", "Login Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Create account action
     */
    private void createAccount() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password", "Account Creation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters long", "Account Creation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        currentAccount = bankingService.createNewAccount(username, password);
        
        if (currentAccount != null) {
            // Account creation successful
            JOptionPane.showMessageDialog(this, "Account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            updateDashboard();
            CardLayout cl = (CardLayout) mainPanel.getLayout();
            cl.show(mainPanel, "dashboard");
        } else {
            // Account creation failed
            JOptionPane.showMessageDialog(this, "Failed to create account. Username may already exist.", "Account Creation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Transfer money action
     */
    private void transfer() {
        if (currentAccount == null) {
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountField.getText());
            String receiverAccount = transferAccountField.getText();
            
            if (receiverAccount.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a receiver account number", "Transfer Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            boolean success = false;
            
            try {
                // Use the BankingService to handle the transfer properly
                bankingService.transferMoney(currentAccount, receiverAccount, amount);
                success = true;
            } catch (InsufficientFundsException e) {
                JOptionPane.showMessageDialog(this, "Insufficient funds for this transfer", "Transfer Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Transfer Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                // Handle any other exceptions
                success = false;
            }
            
            if (success) {
                JOptionPane.showMessageDialog(this, "Transfer successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                amountField.setText("");
                transferAccountField.setText("");
                updateDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Transfer failed. Please check the account number and try again.", "Transfer Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Logout action
     */
    private void logout() {
        currentAccount = null;
        recentTransactions.clear();
        usernameField.setText("");
        passwordField.setText("");
        
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        cl.show(mainPanel, "login");
    }
    
    /**
     * Toggle dark mode
     */
    private void toggleDarkMode() {
        darkModeEnabled = !darkModeEnabled;
        darkModeToggle.setText(darkModeEnabled ? "Light Mode" : "Dark Mode");
        
        // Update UI colors
        updateUIColors();
        
        // Refresh the UI
        SwingUtilities.updateComponentTreeUI(this);
    }
    
    /**
     * Update UI colors based on current theme
     */
    private void updateUIColors() {
        // Update main panels
        dashboardPanel.setBackground(darkModeEnabled ? DARK_BG : LIGHT_BG);
        loginPanel.setBackground(darkModeEnabled ? DARK_BG : LIGHT_BG);
        
        // Update text colors
        Color textColor = darkModeEnabled ? TEXT_LIGHT_COLOR : TEXT_COLOR;
        
        // Update all components with new theme
        updateComponentColors(this, darkModeEnabled);
    }
    
    /**
     * Recursively update component colors
     */
    private void updateComponentColors(Component component, boolean darkMode) {
        if (component instanceof JPanel) {
            component.setBackground(darkMode ? DARK_PANEL_BG : LIGHT_PANEL_BG);
        }
        
        if (component instanceof JLabel) {
            component.setForeground(darkMode ? TEXT_LIGHT_COLOR : TEXT_COLOR);
        }
        
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                updateComponentColors(child, darkMode);
            }
        }
    }
    
    /**
     * Deposit action
     */
    private void deposit() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter a positive amount", "Deposit Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            currentAccount.deposit(amount);
            
            // Add transaction
            Transaction transaction = new Transaction(currentAccount.getAccountNumber(), "DEPOSIT", amount, new Date());
            recentTransactions.add(0, transaction); // Add to beginning of list
            
            // Update UI
            updateDashboard();
            amountField.setText("");
            
            JOptionPane.showMessageDialog(this, "Deposit successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount", "Deposit Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Withdraw action
     */
    private void withdraw() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter a positive amount", "Withdrawal Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                currentAccount.withdraw(amount);
                
                // Add transaction
                Transaction transaction = new Transaction(currentAccount.getAccountNumber(), "WITHDRAWAL", -amount, new Date());
                recentTransactions.add(0, transaction); // Add to beginning of list
                
                // Update UI
                updateDashboard();
                amountField.setText("");
                
                JOptionPane.showMessageDialog(this, "Withdrawal successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (InsufficientFundsException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Withdrawal Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount", "Withdrawal Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Update the dashboard with current account information
     */
    private void updateDashboard() {
        if (currentAccount != null) {
            // Update account overview
            accountNumberLabel.setText("Account Number: " + currentAccount.getAccountNumber());
            customerNameLabel.setText("Customer Name: " + currentAccount.getCustomerName());
            balanceLabel.setText("Balance: $" + String.format("%.2f", currentAccount.getBalance()));
            
            // Update health score
            int healthScore = aiTipsService.getFinancialHealthScore(currentAccount);
            healthScoreLabel.setText("Financial Health Score: " + healthScore);
            healthScoreBar.setValue(healthScore);
            
            // Set color based on score
            if (healthScore < 40) {
                healthScoreBar.setForeground(Color.RED);
            } else if (healthScore < 70) {
                healthScoreBar.setForeground(Color.ORANGE);
            } else {
                healthScoreBar.setForeground(Color.GREEN);
            }
            
            // Load transactions from file system
            recentTransactions = FileHandler.loadTransactionsForAccount(currentAccount.getAccountNumber());
            
            // Update AI advice
            updateAIAdvice();
            
            // Update transactions
            updateTransactions();
        }
    }
    
    /**
     * Update the AI advice
     */
    private void updateAIAdvice() {
        if (currentAccount != null) {
            String advice = aiTipsService.getPersonalizedAdvice(currentAccount, recentTransactions);
            aiAdviceArea.setText(advice);
        }
    }
    
    /**
     * Create budget panel
     */
    private void createBudgetPanel() {
        budgetPanel = new JPanel(new BorderLayout());
        budgetPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        budgetPanel.setBackground(darkModeEnabled ? DARK_PANEL_BG : LIGHT_PANEL_BG);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(darkModeEnabled ? DARK_PANEL_BG : LIGHT_PANEL_BG);
        topPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        JLabel titleLabel = new JLabel("Budget Tracker");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(darkModeEnabled ? TEXT_LIGHT_COLOR : TEXT_COLOR);
        
        JButton addBudgetButton = new JButton("Add Budget Category");
        addBudgetButton.setBackground(SUCCESS_COLOR);
        addBudgetButton.setForeground(Color.WHITE);
        addBudgetButton.setFocusPainted(false);
        addBudgetButton.addActionListener(e -> addBudgetCategory());
        
        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(addBudgetButton, BorderLayout.EAST);
        
        // Budget categories panel
        JPanel categoriesPanel = new JPanel();
        categoriesPanel.setLayout(new BoxLayout(categoriesPanel, BoxLayout.Y_AXIS));
        categoriesPanel.setBackground(darkModeEnabled ? DARK_PANEL_BG : LIGHT_PANEL_BG);
        
        // Sample budget categories
        addBudgetCategoryToPanel(categoriesPanel, "Groceries", 500.0, 320.50);
        addBudgetCategoryToPanel(categoriesPanel, "Entertainment", 200.0, 150.75);
        addBudgetCategoryToPanel(categoriesPanel, "Transportation", 300.0, 275.0);
        addBudgetCategoryToPanel(categoriesPanel, "Utilities", 400.0, 350.0);
        
        JScrollPane scrollPane = new JScrollPane(categoriesPanel);
        scrollPane.setBorder(null);
        
        budgetPanel.add(topPanel, BorderLayout.NORTH);
        budgetPanel.add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Add a budget category to the panel
     */
    private void addBudgetCategoryToPanel(JPanel panel, String category, double limit, double spent) {
        JPanel categoryPanel = new JPanel(new BorderLayout());
        categoryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                new EmptyBorder(10, 5, 10, 5)));
        categoryPanel.setBackground(darkModeEnabled ? DARK_PANEL_BG : LIGHT_PANEL_BG);
        categoryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        
        JLabel categoryLabel = new JLabel(category);
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        categoryLabel.setForeground(darkModeEnabled ? TEXT_LIGHT_COLOR : TEXT_COLOR);
        
        JLabel amountLabel = new JLabel(String.format("$%.2f / $%.2f", spent, limit));
        amountLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        amountLabel.setForeground(darkModeEnabled ? TEXT_LIGHT_COLOR : TEXT_COLOR);
        
        leftPanel.add(categoryLabel, BorderLayout.NORTH);
        leftPanel.add(amountLabel, BorderLayout.SOUTH);
        
        // Progress bar
        JProgressBar progressBar = new JProgressBar(0, 100);
        int percentage = (int) ((spent / limit) * 100);
        progressBar.setValue(percentage);
        progressBar.setStringPainted(true);
        progressBar.setString(percentage + "%");
        
        // Set color based on percentage
        if (percentage < 50) {
            progressBar.setForeground(SUCCESS_COLOR);
        } else if (percentage < 80) {
            progressBar.setForeground(WARNING_COLOR);
        } else {
            progressBar.setForeground(DANGER_COLOR);
        }
        
        categoryPanel.add(leftPanel, BorderLayout.WEST);
        categoryPanel.add(progressBar, BorderLayout.CENTER);
        
        panel.add(categoryPanel);
    }
    
    /**
     * Add a new budget category
     */
    private void addBudgetCategory() {
        String category = JOptionPane.showInputDialog(this, "Enter budget category name:");
        if (category == null || category.trim().isEmpty()) {
            return;
        }
        
        String limitStr = JOptionPane.showInputDialog(this, "Enter budget limit:");
        if (limitStr == null || limitStr.trim().isEmpty()) {
            return;
        }
        
        try {
            double limit = Double.parseDouble(limitStr);
            // In a real app, you would save this to a database
            JOptionPane.showMessageDialog(this, "Budget category added successfully!");
            // For demo purposes, we would need to refresh the UI here
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for the budget limit.", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Update the transactions list
     */
    private void updateTransactions() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        
        for (Transaction transaction : recentTransactions) {
            sb.append(dateFormat.format(transaction.getTimestamp()))
              .append(" | ")
              .append(transaction.getType())
              .append(" | $")
              .append(String.format("%.2f", Math.abs(transaction.getAmount())))
              .append("\n");
        }
        
        transactionsArea.setText(sb.toString());
    }
    
    /**
     * Main method to start the application
     */
    public static void main(String[] args) {
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MoneyGoSwingUI ui = new MoneyGoSwingUI();
                ui.setVisible(true);
            }
        });
    }
}