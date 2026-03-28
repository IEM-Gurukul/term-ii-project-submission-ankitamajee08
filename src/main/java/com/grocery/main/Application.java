package com.grocery.main;

import com.formdev.flatlaf.FlatLightLaf;
import com.grocery.db.DatabaseInitializer;
import com.grocery.service.CacheManager;
import com.grocery.ui.MainFrame;

import javax.swing.*;

public class Application {

    public static void main(String[] args) {
        System.out.println("🚀 Starting Application...");

        try {
            // Apply Modern FlatLaf theme
            UIManager.setLookAndFeel(new FlatLightLaf());

            // Customize specific visual properties to match strict modern UI/UX Design specifications
            // Primary: #4CAF50, Secondary: #2E7D32, Background: #F5F5F5
            UIManager.put("Button.arc", 15); // Rounded buttons
            UIManager.put("Component.arc", 15);
            UIManager.put("Panel.background", new java.awt.Color(245, 245, 245)); // #F5F5F5
            UIManager.put("Button.background", new java.awt.Color(76, 175, 80));  // #4CAF50
            UIManager.put("Button.foreground", java.awt.Color.WHITE);
            UIManager.put("Button.hoverBackground", new java.awt.Color(46, 125, 50)); // #2E7D32

        } catch (UnsupportedLookAndFeelException e) {
            System.err.println("❌ Failed to initialize FlatLaf theme.");
        }

        // Run heavy initialization tasks off the EDT
        SwingWorker<Void, Void> initWorker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                try {
                    // Phase 1: Initialize Schema
                    DatabaseInitializer.initialize();

                    // Phase 3: Preload Cache System securely 
                    CacheManager.getInstance();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                return null;
            }

            @Override
            protected void done() {
                // Once background is finished, safely start the Swing UI matching single CardLayout specification
                SwingUtilities.invokeLater(() -> {
                    MainFrame mainFrame = new MainFrame();
                    mainFrame.setVisible(true);
                    System.out.println("✅ UI rendering completed. App is alive.");
                });
            }
        };

        // Start initialization sequence
        initWorker.execute();
    }
}
