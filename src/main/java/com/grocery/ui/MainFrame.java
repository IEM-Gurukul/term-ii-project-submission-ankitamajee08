package com.grocery.ui;

import com.grocery.ui.panels.*;
import javax.swing.*;
import java.awt.*;

/**
 * Main application window utilizing a single JFrame with CardLayout.
 */
public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Super Eye Grocery E-Commerce");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // Set App Icon
        try {
            ImageIcon icon = new ImageIcon("assets/app_icon.png");
            setIconImage(icon.getImage());
        } catch (Exception e) {
            System.err.println("❌ Failed to load App Icon.");
        }

        // Setup CardLayout Container
        CardLayout cardLayout = new CardLayout();
        JPanel mainCardPanel = new JPanel(cardLayout);

        // Initialize Navigation Manager
        NavigationManager.getInstance().init(mainCardPanel, cardLayout);

        // Register Panels
        NavigationManager.getInstance().registerPanel("LoginPanel", new LoginPanel());
        NavigationManager.getInstance().registerPanel("HomePanel", new HomePanel());
        NavigationManager.getInstance().registerPanel("ProductListPanel", new ProductListPanel());
        NavigationManager.getInstance().registerPanel("ProductDetailPanel", new ProductDetailPanel());
        NavigationManager.getInstance().registerPanel("CartPanel", new CartPanel());
        NavigationManager.getInstance().registerPanel("CheckoutPanel", new CheckoutPanel());
        NavigationManager.getInstance().registerPanel("OrderTrackingPanel", new OrderTrackingPanel());

        // Add main container to JFrame
        add(mainCardPanel);

        // Start flow
        NavigationManager.getInstance().showPanel("LoginPanel");
    }
}
