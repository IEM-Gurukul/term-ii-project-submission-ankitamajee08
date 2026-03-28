package com.grocery.dao;

import com.grocery.model.CartItem;
import java.util.List;
import java.util.Optional;

public class CartItemDAO extends BaseDAO<CartItem> {

    public CartItemDAO() {
        super(CartItem.class);
    }

    /**
     * Finds cart items belonging to a specific user.
     */
    public List<CartItem> findByUserId(int userId) {
        String sql = "SELECT * FROM " + tableName + " WHERE user_id = ?";
        return getList(sql, userId);
    }

    /**
     * Checks if a user already has a specific product in their cart.
     */
    public Optional<CartItem> findByUserAndProduct(int userId, int productId) {
        String sql = "SELECT * FROM " + tableName + " WHERE user_id = ? AND product_id = ?";
        return getOne(sql, userId, productId);
    }

    /**
     * Clear completely user cart by ID (e.g. after order checkout).
     */
    public boolean deleteByUserId(int userId) {
        String sql = "DELETE FROM " + tableName + " WHERE user_id = ?";
        return executeUpdate(sql, userId) > 0;
    }
}
