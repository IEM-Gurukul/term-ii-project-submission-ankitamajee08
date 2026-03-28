package com.grocery.ui.components;

import com.grocery.model.Product;
import com.grocery.service.CartService;
import com.grocery.ui.NavigationManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class ProductCard extends JPanel {

    private final Product product;
    private final CartService cartService;

    public ProductCard(Product product) {
        this.product = product;
        this.cartService = new CartService();

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));
        setPreferredSize(new Dimension(220, 280));

        // Top: Image Loading
        JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(200, 140));
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(245, 245, 245));

        if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
            try {
                ImageIcon icon = new ImageIcon(product.getImagePath());
                // Scale image to fit the label area while maintaining ratio
                Image img = icon.getImage();
                Image scaledImg = img.getScaledInstance(180, 120, Image.SCALE_SMOOTH);
                imgLabel.setIcon(new ImageIcon(scaledImg));
            } catch (Exception e) {
                imgLabel.setText("📷");
                imgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));
            }
        } else {
            imgLabel.setText("🛒");
            imgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 50));
        }

        // Middle: Details wrapper
        JPanel detailsPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        detailsPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(product.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setForeground(new Color(51, 51, 51));

        JLabel priceLabel = new JLabel(String.format("₹%.2f", product.getPrice()));
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        priceLabel.setForeground(new Color(76, 175, 80)); // Primary Green

        JLabel stockLabel = new JLabel(product.getStockQuantity() > 0 ? "In Stock: " + product.getStockQuantity() : "Out of Stock");
        stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        stockLabel.setForeground(product.getStockQuantity() > 0 ? Color.GRAY : Color.RED);

        detailsPanel.add(nameLabel);
        detailsPanel.add(priceLabel);
        detailsPanel.add(stockLabel);

        // Bottom: Button
        JButton addButton = new JButton("Add to Cart");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.setEnabled(product.getStockQuantity() > 0);
        
        addButton.addActionListener(e -> {
            boolean success = cartService.addToCart(product, 1);
            if (success) {
                JOptionPane.showMessageDialog(this, product.getName() + " added to Cart!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add item or insufficient stock.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(imgLabel, BorderLayout.NORTH);
        add(detailsPanel, BorderLayout.CENTER);
        add(addButton, BorderLayout.SOUTH);
    }
}
