package com.grocery.ui.panels;

import com.grocery.service.UserService;
import com.grocery.ui.NavigationManager;
import com.grocery.ui.Refreshable;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginPanel extends JPanel implements Refreshable {

    private final UserService userService;

    public LoginPanel() {
        this.userService = new UserService();
        
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 245, 245));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(40, 50, 40, 50)
        ));

        // Title
        JLabel titleLabel = new JLabel("Welcome Back!");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(new Color(51, 51, 51));

        // Email Field
        JTextField emailField = new JTextField(20);
        emailField.setMaximumSize(new Dimension(300, 40));
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emailField.setBorder(BorderFactory.createTitledBorder("Email Address"));

        // Password Field
        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setMaximumSize(new Dimension(300, 40));
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));

        // Buttons
        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton registerBtn = new JButton("Create Account");
        registerBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        registerBtn.setForeground(new Color(76, 175, 80));
        registerBtn.setContentAreaFilled(false);
        registerBtn.setBorderPainted(false);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton forgotPasswordBtn = new JButton("Forgot Password?");
        forgotPasswordBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotPasswordBtn.setForeground(Color.GRAY);
        forgotPasswordBtn.setContentAreaFilled(false);
        forgotPasswordBtn.setBorderPainted(false);
        forgotPasswordBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgotPasswordBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Action Listeners
        loginBtn.addActionListener(e -> {
            boolean success = userService.login(emailField.getText(), new String(passwordField.getPassword()));
            if (success) {
                NavigationManager.getInstance().showPanel("HomePanel");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        registerBtn.addActionListener(e -> handleRegistration());

        forgotPasswordBtn.addActionListener(e -> {
            String email = JOptionPane.showInputDialog(this, "Enter Recovery Email:");
            if (email != null && !email.trim().isEmpty()) {
                String newPass = JOptionPane.showInputDialog(this, "Enter New Password:");
                if (newPass != null && !newPass.trim().isEmpty()) {
                    boolean success = userService.resetPassword(email, newPass);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Password reset successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Email not found.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(30));
        card.add(emailField);
        card.add(Box.createVerticalStrut(20));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(30));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(15));
        card.add(registerBtn);
        card.add(forgotPasswordBtn);

        add(card);
    }

    private void handleRegistration() {
        JTextField nameF = new JTextField();
        JTextField emailF = new JTextField();
        JTextField phoneF = new JTextField();
        JPasswordField passF = new JPasswordField();

        Object[] message = {
                "Name:", nameF,
                "Email:", emailF,
                "Phone:", phoneF,
                "Password:", passF
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Register Account", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            boolean success = userService.register(nameF.getText(), emailF.getText(), phoneF.getText(), new String(passF.getPassword()));
            if (success) {
                JOptionPane.showMessageDialog(this, "Registration successful. Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed. Email might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void refresh() {
        // Clear fields on refresh if needed
    }
}
