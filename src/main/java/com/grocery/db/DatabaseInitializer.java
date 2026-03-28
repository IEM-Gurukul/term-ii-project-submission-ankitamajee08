package com.grocery.db;

import com.grocery.util.DBConnection;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

/**
 * Executes the database schema creation queries on startup.
 */
public class DatabaseInitializer {

    public static void initialize() {
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "phone TEXT," +
                "password_hash TEXT NOT NULL," +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ");";

        String createAddressesTable = "CREATE TABLE IF NOT EXISTS addresses (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "street TEXT NOT NULL," +
                "city TEXT NOT NULL," +
                "zip_code TEXT NOT NULL," +
                "is_default INTEGER DEFAULT 0," + // 0 is false, 1 is true
                "FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE" +
                ");";

        String createCategoriesTable = "CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "icon_path TEXT" +
                ");";

        String createProductsTable = "CREATE TABLE IF NOT EXISTS products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "category_id INTEGER NOT NULL," +
                "name TEXT NOT NULL," +
                "description TEXT," +
                "price REAL NOT NULL," +
                "stock_quantity INTEGER NOT NULL," +
                "image_path TEXT," +
                "FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE RESTRICT" +
                ");";

        String createOrdersTable = "CREATE TABLE IF NOT EXISTS orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "address_id INTEGER NOT NULL," +
                "total_amount REAL NOT NULL," +
                "status TEXT NOT NULL," + // 'Pending', 'Packed', 'Shipped', 'Delivered'
                "order_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE," +
                "FOREIGN KEY (address_id) REFERENCES addresses (id) ON DELETE RESTRICT" +
                ");";

        String createOrderItemsTable = "CREATE TABLE IF NOT EXISTS order_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "order_id INTEGER NOT NULL," +
                "product_id INTEGER NOT NULL," +
                "quantity INTEGER NOT NULL," +
                "price_at_purchase REAL NOT NULL," +
                "FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE," +
                "FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE RESTRICT" +
                ");";

        String createCartTable = "CREATE TABLE IF NOT EXISTS cart (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "product_id INTEGER NOT NULL," +
                "quantity INTEGER NOT NULL," +
                "FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE," +
                "FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE" +
                ");";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Execute all table creation statements
            stmt.execute(createUsersTable);
            stmt.execute(createAddressesTable);
            stmt.execute(createCategoriesTable);
            stmt.execute(createProductsTable);
            stmt.execute(createOrdersTable);
            stmt.execute(createOrderItemsTable);
            stmt.execute(createCartTable);
            
            System.out.println("✅ Database schema initialized successfully.");

            // Insert Dummy Data for Demo if empty
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM categories");
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("🌱 Seeding initial dummy products...");
                stmt.execute("INSERT INTO categories (name, icon_path) VALUES ('Fruits', 'fruit.png'), ('Vegetables', 'veg.png'), ('Dairy', 'milk.png')");
                
                stmt.execute("INSERT INTO products (category_id, name, description, price, stock_quantity, image_path) VALUES (1, 'Apple', 'Fresh red apple', 120.00, 100, 'assets/apple.png')");
                stmt.execute("INSERT INTO products (category_id, name, description, price, stock_quantity, image_path) VALUES (1, 'Banana', 'Organic bananas', 40.00, 150, 'assets/banana.png')");
                stmt.execute("INSERT INTO products (category_id, name, description, price, stock_quantity, image_path) VALUES (2, 'Carrot', 'Crunchy carrots', 60.00, 80, 'assets/carrot.png')");
                stmt.execute("INSERT INTO products (category_id, name, description, price, stock_quantity, image_path) VALUES (2, 'Broccoli', 'Green healthy broccoli', 80.00, 60, 'assets/broccoli.png')");
                stmt.execute("INSERT INTO products (category_id, name, description, price, stock_quantity, image_path) VALUES (3, 'Milk', 'Whole milk 1L', 65.00, 40, 'assets/milk.png')");
                stmt.execute("INSERT INTO products (category_id, name, description, price, stock_quantity, image_path) VALUES (3, 'Cheese', 'Cheddar cheese block', 250.00, 30, 'assets/cheese.png')");
            }

        } catch (SQLException e) {
            System.err.println("❌ Database schema initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
