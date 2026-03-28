package com.grocery.ui.panels;

import com.grocery.ui.Refreshable;
import javax.swing.*;

public class ProductDetailPanel extends JPanel implements Refreshable {
    public ProductDetailPanel() {
        add(new JLabel("Product Detail Panel - Coming in Phase 5"));
    }

    @Override
    public void refresh() {
        System.out.println("Product Detail Panel opened.");
    }
}
