package com.grocery.dao;

import com.grocery.model.Order;
import java.util.List;

public class OrderDAO extends BaseDAO<Order> {

    public OrderDAO() {
        super(Order.class);
    }

    /**
     * Retrieve all orders belonging to a specific user.
     * @param userId the user id
     */
    public List<Order> findByUserId(int userId) {
        String sql = "SELECT * FROM " + tableName + " WHERE user_id = ? ORDER BY order_date DESC";
        return getList(sql, userId);
    }
}
