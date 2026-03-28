package com.grocery.dao;

import com.grocery.model.Product;
import java.util.List;

public class ProductDAO extends BaseDAO<Product> {

    public ProductDAO() {
        super(Product.class);
    }

    /**
     * Finds products by their assigned category.
     * @param categoryId ID of the category.
     */
    public List<Product> findByCategoryId(int categoryId) {
        String sql = "SELECT * FROM " + tableName + " WHERE category_id = ?";
        return getList(sql, categoryId);
    }
}
