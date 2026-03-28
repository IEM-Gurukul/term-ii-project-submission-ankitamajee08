package com.grocery.ui.panels;

import com.grocery.dao.CategoryDAO;
import com.grocery.model.Category;
import com.grocery.model.Product;
import com.grocery.service.CacheManager;
import com.grocery.ui.NavigationManager;
import com.grocery.ui.Refreshable;
import com.grocery.ui.components.ProductCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ProductListPanel extends JPanel implements Refreshable {

    private final CategoryDAO categoryDAO;
    private final CacheManager cacheManager;
    private final JPanel productGrid;
    private final JPanel categoryBar;

    public ProductListPanel() {
        this.categoryDAO = new CategoryDAO();
        this.cacheManager = CacheManager.getInstance();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Top Navigation
        JPanel topContainer = new JPanel(new BorderLayout());
        
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Categories & Products");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(46, 125, 50));

        JButton backBtn = new JButton("Back to Home");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> NavigationManager.getInstance().showPanel("HomePanel"));

        header.add(title, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        // Categories Bar
        categoryBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        categoryBar.setBackground(new Color(245, 245, 245));

        topContainer.add(header, BorderLayout.NORTH);
        topContainer.add(categoryBar, BorderLayout.SOUTH);

        // Center Product Grid
        productGrid = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        productGrid.setBackground(new Color(245, 245, 245));

        JScrollPane scrollPane = new JScrollPane(productGrid);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadCategories() {
        categoryBar.removeAll();
        
        JButton allBtn = new JButton("All Products");
        allBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        allBtn.setForeground(Color.WHITE);
        allBtn.setBackground(new Color(76, 175, 80));
        allBtn.setFocusPainted(false);
        allBtn.addActionListener(e -> loadProducts(0));
        categoryBar.add(allBtn);

        List<Category> categories = categoryDAO.findAll();
        for (Category c : categories) {
            JButton catBtn = new JButton(c.getName());
            catBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            catBtn.setBackground(Color.WHITE);
            catBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            catBtn.addActionListener(e -> loadProducts(c.getId()));
            categoryBar.add(catBtn);
        }
        
        categoryBar.revalidate();
        categoryBar.repaint();
    }

    private void loadProducts(int categoryId) {
        productGrid.removeAll();
        
        List<Product> products;
        if (categoryId == 0) {
            products = cacheManager.getAllProducts();
        } else {
            products = cacheManager.getProductsByCategory(categoryId);
        }

        if (products.isEmpty()) {
            JLabel emptyLabel = new JLabel("No items available in this category.");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
            productGrid.add(emptyLabel);
        } else {
            for (Product p : products) {
                productGrid.add(new ProductCard(p));
            }
        }

        productGrid.revalidate();
        productGrid.repaint();
    }

    @Override
    public void refresh() {
        loadCategories();
        loadProducts(0); // Show all initially
    }
}
