package com.grocery.dao;

import com.grocery.model.User;
import java.util.Optional;

public class UserDAO extends BaseDAO<User> {

    public UserDAO() {
        super(User.class);
    }

    /**
     * Custom query to find a user by their email address.
     * @param email The email to search for.
     * @return Optional containing the User if found, empty otherwise.
     */
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM " + tableName + " WHERE email = ?";
        return getOne(sql, email);
    }
}
