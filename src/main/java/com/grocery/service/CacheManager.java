package com.grocery.service;

import com.grocery.dao.ProductDAO;
import com.grocery.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Super Eye Cache: High-performance In-Memory Cache for Products.
 * Implemented as a Singleton.
 */
public class CacheManager {

    private static CacheManager instance;
    private final ProductDAO productDAO;

    // Concurrent storage for thread-safe operations
    private final ConcurrentHashMap<Integer, Product> productMap;
    
    // Quick iteration list for UI binding
    private final List<Product> productList;

    private CacheManager() {
        productDAO = new ProductDAO();
        productMap = new ConcurrentHashMap<>();
        productList = new ArrayList<>();
        preloadCache();
    }

    public static synchronized CacheManager getInstance() {
        if (instance == null) {
            instance = new CacheManager();
        }
        return instance;
    }

    /**
     * Preloads all products into the cache during startup to ensure near-zero latency UI.
     */
    private void preloadCache() {
        System.out.println("🔄 Loading Super Eye Cache...");
        List<Product> products = productDAO.findAll();
        for (Product p : products) {
            productMap.put(p.getId(), p);
            productList.add(p);
        }
        System.out.println("✅ Super Eye Cache loaded with " + products.size() + " products.");
    }

    /**
     * Fetches a product by ID. 
     * Uses Cache first. Falls back to DB (and updates cache) if missing.
     */
    public Product getProduct(int id) {
        if (productMap.containsKey(id)) {
            return productMap.get(id);
        }
        
        // Cache miss -> Fetch from DB
        return productDAO.findById(id).map(p -> {
            productMap.put(p.getId(), p);
            productList.add(p);
            return p;
        }).orElse(null);
    }

    /**
     * Returns all pre-cached products for rapid UI rendering.
     * @return A thread-safe copy of the product list to avoid ConcurrentModificationException on UI.
     */
    public List<Product> getAllProducts() {
        return new ArrayList<>(productList);
    }

    /**
     * Real-time search filter directly from cache (NO DB calls).
     * @param query The search text.
     */
    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts();
        }
        String lowerQuery = query.toLowerCase();
        return productList.stream()
                .filter(p -> p.getName().toLowerCase().contains(lowerQuery) || 
                             (p.getDescription() != null && p.getDescription().toLowerCase().contains(lowerQuery)))
                .collect(Collectors.toList());
    }

    /**
     * Filters products directly from cache by Category ID.
     */
    public List<Product> getProductsByCategory(int categoryId) {
        return productList.stream()
                .filter(p -> p.getCategoryId() == categoryId)
                .collect(Collectors.toList());
    }

    /**
     * Invalidates or updates specific items in the cache. 
     * Used after checkout or stock changes.
     */
    public void updateProductInCache(Product updatedProduct) {
        if (updatedProduct != null) {
            // Update Map
            productMap.put(updatedProduct.getId(), updatedProduct);
            
            // Update List (Find and Replace)
            for (int i = 0; i < productList.size(); i++) {
                if (productList.get(i).getId() == updatedProduct.getId()) {
                    productList.set(i, updatedProduct);
                    break;
                }
            }
        }
    }

    /**
     * Updates product stock directly through the cache and synchronizes with DB.
     */
    public synchronized boolean reduceStock(int productId, int quantityToReduce) {
        Product p = getProduct(productId);
        if (p != null && p.getStockQuantity() >= quantityToReduce) {
            p.setStockQuantity(p.getStockQuantity() - quantityToReduce);
            boolean dbUpdated = productDAO.update(p); // Sync to DB
            if (dbUpdated) {
                updateProductInCache(p); // Sync Cache
                return true;
            }
        }
        return false;
    }
}
