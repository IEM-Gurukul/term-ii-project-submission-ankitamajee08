package com.grocery.ui.panels;

import com.grocery.model.CartItem;
import com.grocery.model.Product;
import com.grocery.service.CacheManager;
import com.grocery.service.CartService;
import com.grocery.ui.NavigationManager;
import com.grocery.ui.Refreshable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.List;

public class CartPanel extends JPanel implements Refreshable {

    private final CartService cartService;
    private final CacheManager cacheManager;
    private final JPanel itemsContainer;
    private final JLabel totalLabel;

    public CartPanel() {
        this.cartService = new CartService();
        this.cacheManager = CacheManager.getInstance();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Top Navigation
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Shopping Cart");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(46, 125, 50));

        JButton backBtn = new JButton("Back to Store");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> NavigationManager.getInstance().showPanel("HomePanel"));

        header.add(title, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        // Center: Scrollable list of items
        itemsContainer = new JPanel();
        itemsContainer.setLayout(new BoxLayout(itemsContainer, BoxLayout.Y_AXIS));
        itemsContainer.setBackground(new Color(245, 245, 245));
        itemsContainer.setBorder(new EmptyBorder(10, 20, 10, 20));

        JScrollPane scrollPane = new JScrollPane(itemsContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Right side: Order Summary
        JPanel summaryPanel = new JPanel();
        summaryPanel.setLayout(new BoxLayout(summaryPanel, BoxLayout.Y_AXIS));
        summaryPanel.setPreferredSize(new Dimension(300, 0));
        summaryPanel.setBackground(Color.WHITE);
        summaryPanel.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel summaryTitle = new JLabel("Order Summary");
        summaryTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        summaryTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        totalLabel = new JLabel("Total: ₹0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(new Color(46, 125, 50));
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton checkoutBtn = new JButton("Proceed to Checkout");
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        checkoutBtn.setMaximumSize(new Dimension(260, 45));
        checkoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkoutBtn.addActionListener(e -> {
            if (cartService.getUserCart().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Empty cart cannot checkout.", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            } else {
                NavigationManager.getInstance().showPanel("CheckoutPanel");
            }
        });

        summaryPanel.add(summaryTitle);
        summaryPanel.add(Box.createVerticalStrut(20));
        summaryPanel.add(totalLabel);
        summaryPanel.add(Box.createVerticalStrut(30));
        summaryPanel.add(checkoutBtn);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(summaryPanel, BorderLayout.EAST);
    }

    private void loadCartItems() {
        itemsContainer.removeAll();
        List<CartItem> cartItems = cartService.getUserCart();

        if (cartItems.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(new Color(245, 245, 245));
            JLabel emptyLabel = new JLabel("Your cart is empty.");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 18));
            emptyPanel.add(emptyLabel);
            itemsContainer.add(emptyPanel);
        } else {
            for (CartItem item : cartItems) {
                itemsContainer.add(createCartItemCard(item));
                itemsContainer.add(Box.createVerticalStrut(10));
            }
        }

        totalLabel.setText(String.format("Total: ₹%.2f", cartService.calculateTotal()));
        
        itemsContainer.revalidate();
        itemsContainer.repaint();
    }

    private JPanel createCartItemCard(CartItem item) {
        Product p = cacheManager.getProduct(item.getProductId());
        
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(800, 100));

        // Left info
        JLabel nameLabel = new JLabel(p != null ? p.getName() : "Unknown Product");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel priceLabel = new JLabel(String.format("₹%.2f", p != null ? p.getPrice() : 0.0));
        priceLabel.setForeground(Color.GRAY);

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setBackground(Color.WHITE);
        info.add(nameLabel);
        info.add(priceLabel);

        // Center: Quantity control
        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        qtyPanel.setBackground(Color.WHITE);

        JButton minusBtn = new JButton("-");
        minusBtn.setMargin(new Insets(0, 5, 0, 5));
        minusBtn.addActionListener(e -> {
            cartService.updateQuantity(item.getId(), item.getQuantity() - 1);
            loadCartItems();
        });

        JLabel qtyLabel = new JLabel(String.valueOf(item.getQuantity()));
        qtyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JButton plusBtn = new JButton("+");
        plusBtn.setMargin(new Insets(0, 5, 0, 5));
        plusBtn.addActionListener(e -> {
            cartService.updateQuantity(item.getId(), item.getQuantity() + 1);
            loadCartItems();
        });

        qtyPanel.add(minusBtn);
        qtyPanel.add(qtyLabel);
        qtyPanel.add(plusBtn);

        // Right: Remove & Subtotal
        double subtotal = p != null ? p.getPrice() * item.getQuantity() : 0.0;
        JLabel subTotalLabel = new JLabel(String.format("₹%.2f", subtotal));
        subTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        subTotalLabel.setForeground(new Color(46, 125, 50));

        JButton removeBtn = new JButton("Remove");
        removeBtn.setForeground(Color.RED);
        removeBtn.setContentAreaFilled(false);
        removeBtn.setBorderPainted(false);
        removeBtn.addActionListener(e -> {
            cartService.removeFromCart(item.getId());
            loadCartItems();
        });

        JPanel rightPanel = new JPanel(new BorderLayout(10, 0));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.add(subTotalLabel, BorderLayout.CENTER);
        rightPanel.add(removeBtn, BorderLayout.EAST);

        card.add(info, BorderLayout.WEST);
        card.add(qtyPanel, BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);

        return card;
    }

    @Override
    public void refresh() {
        loadCartItems();
    }
}
