package com.grocery.service;

import com.grocery.dao.UserDAO;
import com.grocery.model.User;
import com.grocery.util.SecurityUtil;

import java.sql.Timestamp;
import java.util.Optional;

/**
 * Handles Business Logic for Authentication. 
 */
public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Attempts to log in a user correctly hashing the password.
     */
    public boolean login(String email, String rawPassword) {
        Optional<User> userOpt = userDAO.findByEmail(email);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String hashedInput = SecurityUtil.hashPassword(rawPassword);

            if (user.getPasswordHash().equals(hashedInput)) {
                // Keep session globally 
                UserSession.getInstance().login(user);
                return true;
            }
        }
        return false;
    }

    /**
     * Registers a given user saving the entity inside the DB using BaseDAO
     */
    public boolean register(String name, String email, String phone, String rawPassword) {
        // Validation handled somewhat on UI level, check unique constraint gracefully
        Optional<User> existing = userDAO.findByEmail(email);
        if (existing.isPresent()) {
            return false; // Email already in use
        }

        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPhone(phone);
        // Securely hash password
        newUser.setPasswordHash(SecurityUtil.hashPassword(rawPassword));
        newUser.setCreatedAt(new Timestamp(System.currentTimeMillis()));

        return userDAO.save(newUser);
    }

    /**
     * Fake Forgot Password Simulation 
     */
    public boolean resetPassword(String email, String newPassword) {
        Optional<User> userOpt = userDAO.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPasswordHash(SecurityUtil.hashPassword(newPassword));
            return userDAO.update(user);
        }
        return false;
    }

    public void logout() {
        UserSession.getInstance().logout();
    }
}
