package com.moneygo.app;

import com.moneygo.ui.MoneyGoSwingUI;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main class to launch the MoneyGo Swing UI application
 */
public class MoneyGoSwingApp {
    
    /**
     * Main method
     * @param args Command line arguments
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