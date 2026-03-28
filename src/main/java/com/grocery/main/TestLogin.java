package com.grocery.main;

import com.grocery.dao.UserDAO;
import com.grocery.model.User;
import com.grocery.service.UserService;
import com.grocery.util.SecurityUtil;

import java.util.Optional;

public class TestLogin {
    public static void main(String[] args) {
        try {
            UserService service = new UserService();
            System.out.println("Attempting password reset for suman@gmail.com to '123456'");
            boolean success = service.resetPassword("suman@gmail.com", "123456");
            System.out.println("Reset success: " + success);
            
            UserDAO dao = new UserDAO();
            System.out.println("Finding all users after reset:");
            for (User u : dao.findAll()) {
                System.out.println("ID: " + u.getId() + ", Email: " + u.getEmail() + ", Hash: " + u.getPasswordHash());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
