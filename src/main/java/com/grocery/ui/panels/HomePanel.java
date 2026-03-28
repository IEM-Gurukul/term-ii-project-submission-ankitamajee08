package com.grocery.ui.panels;

import com.grocery.model.Product;
import com.grocery.service.CacheManager;
import com.grocery.ui.NavigationManager;
import com.grocery.ui.Refreshable;
import com.grocery.ui.components.ProductCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class HomePanel extends JPanel implements Refreshable {

    private final CacheManager cacheManager;
    private final JPanel productGrid;
    private final JTextField searchBar;

    public HomePanel() {
        this.cacheManager = CacheManager.getInstance();
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Top Navigation Bar
        JPanel navBar = createNavBar();
        
        // Search Banner
        JPanel bannerPanel = new JPanel();
        bannerPanel.setLayout(new BoxLayout(bannerPanel, BoxLayout.Y_AXIS));
        bannerPanel.setBackground(new Color(76, 175, 80)); // Primary
        bannerPanel.setBorder(new EmptyBorder(30, 0, 30, 0));

        JLabel bannerTitle = new JLabel("What are you looking for today?");
        bannerTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        bannerTitle.setForeground(Color.WHITE);
        bannerTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        searchBar = new JTextField(30);
        searchBar.setMaximumSize(new Dimension(500, 40));
        searchBar.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        searchBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2, true),
                new EmptyBorder(5, 10, 5, 10)
        ));

        // The DocumentListener provides instant search directly from the high-performance memory cache.
        searchBar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updateSearch(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateSearch(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateSearch(); }
        });

        bannerPanel.add(bannerTitle);
        bannerPanel.add(Box.createVerticalStrut(15));
        bannerPanel.add(searchBar);

        // Center Content (Categories & Products Grid)
        productGrid = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20)); // Flow layout accommodates custom ProductCard dimensions
        productGrid.setBackground(new Color(245, 245, 245));

        // Wrapper to allow scrolling in the center
        JScrollPane scrollPane = new JScrollPane(productGrid);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(navBar, BorderLayout.NORTH);
        add(bannerPanel, BorderLayout.CENTER);
        
        // Since banner replaces CENTER, we'll shift the banner into NORTH
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(navBar, BorderLayout.NORTH);
        topContainer.add(bannerPanel, BorderLayout.CENTER);
        
        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createNavBar() {
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(Color.WHITE);
        navBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel logo = new JLabel("🛒 Super Eye");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(new Color(46, 125, 50)); // Secondary

        JPanel rightMenu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightMenu.setBackground(Color.WHITE);

        JButton cartBtn = createNavButton("Cart");
        cartBtn.addActionListener(e -> NavigationManager.getInstance().showPanel("CartPanel"));

        JButton ordersBtn = createNavButton("Orders");
        ordersBtn.addActionListener(e -> NavigationManager.getInstance().showPanel("OrderTrackingPanel"));

        JButton logoutBtn = createNavButton("Logout");
        logoutBtn.addActionListener(e -> NavigationManager.getInstance().showPanel("LoginPanel"));

        rightMenu.add(cartBtn);
        rightMenu.add(ordersBtn);
        rightMenu.add(logoutBtn);

        navBar.add(logo, BorderLayout.WEST);
        navBar.add(rightMenu, BorderLayout.EAST);
        
        return navBar;
    }
    
    // DRY helper
    private JButton createNavButton(String name) {
        JButton btn = new JButton(name);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.DARK_GRAY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void updateSearch() {
        String query = searchBar.getText();
        List<Product> results = cacheManager.searchProducts(query);
        populateProductGrid(results);
    }

    /**
     * Loads product cards safely.
     */
    private void populateProductGrid(List<Product> products) {
        productGrid.removeAll();

        if (products.isEmpty()) {
            JLabel noResults = new JLabel("No products found.");
            noResults.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            productGrid.add(noResults);
        } else {
            for (Product p : products) {
                productGrid.add(new ProductCard(p));
            }
        }

        // Trigger Repaint
        productGrid.revalidate();
        productGrid.repaint();
    }

    @Override
    public void refresh() {
        // Reset search bar on entrance, load everything
        searchBar.setText("");
        populateProductGrid(cacheManager.getAllProducts());
    }
}
