package com.grocery.dao;

import com.grocery.model.OrderItem;
import java.util.List;

public class OrderItemDAO extends BaseDAO<OrderItem> {

    public OrderItemDAO() {
        super(OrderItem.class);
    }

    /**
     * Finds items strictly tied to a user order.
     */
    public List<OrderItem> findByOrderId(int orderId) {
        String sql = "SELECT * FROM " + tableName + " WHERE order_id = ?";
        return getList(sql, orderId);
    }
}
