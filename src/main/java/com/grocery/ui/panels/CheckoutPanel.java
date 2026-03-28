package com.grocery.ui.panels;

import com.grocery.dao.AddressDAO;
import com.grocery.model.Address;
import com.grocery.model.User;
import com.grocery.service.CartService;
import com.grocery.service.OrderService;
import com.grocery.service.UserSession;
import com.grocery.ui.NavigationManager;
import com.grocery.ui.Refreshable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

public class CheckoutPanel extends JPanel implements Refreshable {

    private final AddressDAO addressDAO;
    private final OrderService orderService;
    private final CartService cartService;
    
    private final JPanel addressContainer;
    private final JLabel totalLabel;
    private int selectedAddressId = -1;

    public CheckoutPanel() {
        this.addressDAO = new AddressDAO();
        this.orderService = new OrderService();
        this.cartService = new CartService();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Checkout");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(46, 125, 50));

        JButton backBtn = new JButton("Back to Cart");
        backBtn.addActionListener(e -> NavigationManager.getInstance().showPanel("CartPanel"));

        header.add(title, BorderLayout.WEST);
        header.add(backBtn, BorderLayout.EAST);

        // Main Content
        JPanel mainContent = new JPanel(new GridLayout(1, 2, 20, 0));
        mainContent.setBackground(new Color(245, 245, 245));
        mainContent.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Left side: Address Selection
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY), "Shipping Address",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14)));

        addressContainer = new JPanel();
        addressContainer.setLayout(new BoxLayout(addressContainer, BoxLayout.Y_AXIS));
        addressContainer.setBackground(Color.WHITE);
        
        JScrollPane addressScroll = new JScrollPane(addressContainer);
        addressScroll.setBorder(null);

        JButton addAddressBtn = new JButton("+ Add New Address");
        addAddressBtn.addActionListener(e -> showAddAddressDialog());

        leftPanel.add(addressScroll, BorderLayout.CENTER);
        leftPanel.add(addAddressBtn, BorderLayout.SOUTH);

        // Right side: Payment & Summary
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel paymentTitle = new JLabel("Payment Method");
        paymentTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JRadioButton codBtn = new JRadioButton("Cash on Delivery", true);
        JRadioButton cardBtn = new JRadioButton("Credit/Debit Card (Simulated)");
        ButtonGroup bg = new ButtonGroup();
        bg.add(codBtn);
        bg.add(cardBtn);

        totalLabel = new JLabel("Total Payable: ₹0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(new Color(46, 125, 50));

        JButton placeOrderBtn = new JButton("Place Order");
        placeOrderBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        placeOrderBtn.setBackground(new Color(76, 175, 80));
        placeOrderBtn.setForeground(Color.WHITE);
        placeOrderBtn.setPreferredSize(new Dimension(200, 50));
        placeOrderBtn.addActionListener(e -> handlePlaceOrder());

        rightPanel.add(paymentTitle);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(codBtn);
        rightPanel.add(cardBtn);
        rightPanel.add(Box.createVerticalGlue());
        rightPanel.add(totalLabel);
        rightPanel.add(Box.createVerticalStrut(20));
        rightPanel.add(placeOrderBtn);

        mainContent.add(leftPanel);
        mainContent.add(rightPanel);

        add(header, BorderLayout.NORTH);
        add(mainContent, BorderLayout.CENTER);
    }

    private void loadAddresses() {
        addressContainer.removeAll();
        User user = UserSession.getInstance().getCurrentUser();
        if (user == null) return;

        List<Address> addresses = addressDAO.findByUserId(user.getId());
        ButtonGroup group = new ButtonGroup();

        if (addresses.isEmpty()) {
            addressContainer.add(new JLabel("No addresses found. Please add one."));
        } else {
            for (Address addr : addresses) {
                JRadioButton rb = new JRadioButton(addr.getStreet() + ", " + addr.getCity() + " - " + addr.getZipCode());
                rb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                rb.setBackground(Color.WHITE);
                rb.addActionListener(e -> selectedAddressId = addr.getId());
                group.add(rb);
                addressContainer.add(rb);
                
                if (addr.isDefault() || selectedAddressId == addr.getId()) {
                    rb.setSelected(true);
                    selectedAddressId = addr.getId();
                }
            }
        }
        addressContainer.revalidate();
        addressContainer.repaint();
    }

    private void showAddAddressDialog() {
        JTextField streetF = new JTextField();
        JTextField cityF = new JTextField();
        JTextField zipF = new JTextField();
        JCheckBox defaultCB = new JCheckBox("Set as default");

        Object[] message = {
                "Street:", streetF,
                "City:", cityF,
                "Zip Code:", zipF,
                defaultCB
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Add New Address", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            User user = UserSession.getInstance().getCurrentUser();
            Address addr = new Address();
            addr.setUserId(user.getId());
            addr.setStreet(streetF.getText());
            addr.setCity(cityF.getText());
            addr.setZipCode(zipF.getText());
            addr.setDefault(defaultCB.isSelected());

            if (addr.isDefault()) {
                addressDAO.resetDefaultAddress(user.getId());
            }
            
            addressDAO.save(addr);
            loadAddresses();
        }
    }

    private void handlePlaceOrder() {
        if (selectedAddressId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a shipping address.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = orderService.placeOrder(selectedAddressId);
        if (success) {
            JOptionPane.showMessageDialog(this, "Order placed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            NavigationManager.getInstance().showPanel("OrderTrackingPanel");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to place order. Check stock or cart.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void refresh() {
        loadAddresses();
        totalLabel.setText(String.format("Total Payable: ₹%.2f", cartService.calculateTotal()));
    }
}
