package com.grocery.dao;

import com.grocery.model.Address;

import java.util.List;
import java.util.Optional;

public class AddressDAO extends BaseDAO<Address> {

    public AddressDAO() {
        super(Address.class);
    }

    /**
     * Finds addresses belonging to a specific user.
     */
    public List<Address> findByUserId(int userId) {
        String sql = "SELECT * FROM " + tableName + " WHERE user_id = ?";
        return getList(sql, userId);
    }

    /**
     * Gets default address dynamically.
     */
    public Optional<Address> findDefaultByUserId(int userId) {
        String sql = "SELECT * FROM " + tableName + " WHERE user_id = ? AND is_default = 1";
        return getOne(sql, userId);
    }

    /**
     * Resets default address.
     */
    public void resetDefaultAddress(int userId) {
        String sql = "UPDATE " + tableName + " SET is_default = 0 WHERE user_id = ?";
        executeUpdate(sql, userId);
    }
}
