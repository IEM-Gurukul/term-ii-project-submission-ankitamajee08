package com.grocery.ui.panels;

import com.grocery.dao.OrderItemDAO;
import com.grocery.model.Order;
import com.grocery.model.OrderItem;
import com.grocery.model.Product;
import com.grocery.service.CacheManager;
import com.grocery.service.OrderService;
import com.grocery.ui.NavigationManager;
import com.grocery.ui.Refreshable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.List;

public class OrderTrackingPanel extends JPanel implements Refreshable {

    private final OrderService orderService;
    private final OrderItemDAO orderItemDAO;
    private final CacheManager cacheManager;
    private final JPanel ordersListContainer;

    public OrderTrackingPanel() {
        this.orderService = new OrderService();
        this.orderItemDAO = new OrderItemDAO();
        this.cacheManager = CacheManager.getInstance();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("My Orders / Tracking");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(46, 125, 50));

        JButton backBtn = new JButton("Back to Home");
        backBtn.addActionListener(e -> NavigationManager.getInstance().showPanel("HomePanel"));

        header.add(title, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        // Orders List
        ordersListContainer = new JPanel();
        ordersListContainer.setLayout(new BoxLayout(ordersListContainer, BoxLayout.Y_AXIS));
        ordersListContainer.setBackground(new Color(245, 245, 245));
        ordersListContainer.setBorder(new EmptyBorder(20, 40, 20, 40));

        JScrollPane scrollPane = new JScrollPane(ordersListContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadOrders() {
        ordersListContainer.removeAll();
        List<Order> orders = orderService.getOrderHistory();

        if (orders.isEmpty()) {
            JLabel noOrders = new JLabel("You have no past orders.");
            noOrders.setFont(new Font("Segoe UI", Font.ITALIC, 18));
            noOrders.setAlignmentX(Component.CENTER_ALIGNMENT);
            ordersListContainer.add(noOrders);
        } else {
            for (Order o : orders) {
                ordersListContainer.add(createOrderCard(o));
                ordersListContainer.add(Box.createVerticalStrut(20));
            }
        }

        ordersListContainer.revalidate();
        ordersListContainer.repaint();
    }

    private JPanel createOrderCard(Order order) {
        JPanel card = new JPanel(new BorderLayout(20, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(230, 230, 230), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));
        card.setMaximumSize(new Dimension(900, 200));

        // Top info: ID, Date, Amount
        JPanel topInfo = new JPanel(new GridLayout(1, 3));
        topInfo.setBackground(Color.WHITE);
        
        JLabel orderIdLabel = new JLabel("Order #" + order.getId());
        orderIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel dateLabel = new JLabel(order.getOrderDate().toString());
        dateLabel.setForeground(Color.GRAY);
        
        JLabel totalLabel = new JLabel("Total: ₹" + String.format("%.2f", order.getTotalAmount()));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLabel.setForeground(new Color(46, 125, 50));

        topInfo.add(orderIdLabel);
        topInfo.add(dateLabel);
        topInfo.add(totalLabel);

        // Middle: Item List summary
        List<OrderItem> items = orderItemDAO.findByOrderId(order.getId());
        StringBuilder itemSummary = new StringBuilder("Items: ");
        for (int i = 0; i < items.size(); i++) {
            Product p = cacheManager.getProduct(items.get(i).getProductId());
            itemSummary.append(p != null ? p.getName() : "Product").append(" (x").append(items.get(i).getQuantity()).append(")");
            if (i < items.size() - 1) itemSummary.append(", ");
        }
        JLabel itemsLabel = new JLabel(itemSummary.toString());
        itemsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        itemsLabel.setForeground(new Color(100, 100, 100));

        // Status & Tracker Timeline UI Simulation
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        statusPanel.setBackground(Color.WHITE);
        
        JLabel statusLabel = new JLabel(order.getStatus().toUpperCase());
        statusLabel.setOpaque(true);
        statusLabel.setBackground(getStatusColor(order.getStatus()));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBorder(new EmptyBorder(5, 10, 5, 10));
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Progress Bar Simulation for tracking
        JProgressBar progress = new JProgressBar(0, 4);
        progress.setValue(getStatusStep(order.getStatus()));
        progress.setPreferredSize(new Dimension(200, 10));
        progress.setForeground(new Color(76, 175, 80));

        statusPanel.add(new JLabel("Status:"));
        statusPanel.add(statusLabel);
        statusPanel.add(Box.createHorizontalStrut(20));
        statusPanel.add(new JLabel("Tracking:"));
        statusPanel.add(progress);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.add(topInfo);
        content.add(Box.createVerticalStrut(10));
        content.add(itemsLabel);
        content.add(Box.createVerticalStrut(15));
        content.add(statusPanel);

        card.add(content, BorderLayout.CENTER);

        return card;
    }

    private Color getStatusColor(String status) {
        switch (status) {
            case "Pending": return Color.ORANGE;
            case "Packed": return Color.BLUE;
            case "Shipped": return Color.CYAN.darker();
            case "Delivered": return new Color(46, 125, 50);
            default: return Color.GRAY;
        }
    }

    private int getStatusStep(String status) {
        switch (status) {
            case "Pending": return 1;
            case "Packed": return 2;
            case "Shipped": return 3;
            case "Delivered": return 4;
            default: return 0;
        }
    }

    @Override
    public void refresh() {
        loadOrders();
    }
}
