package com.grocery.service;

import com.grocery.dao.CartItemDAO;
import com.grocery.model.CartItem;
import com.grocery.model.Product;
import com.grocery.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Handles Cart logic interacting with Database and CacheManager globally.
 */
public class CartService {

    private final CartItemDAO cartItemDAO;
    private final CacheManager cacheManager;

    public CartService() {
        this.cartItemDAO = new CartItemDAO();
        this.cacheManager = CacheManager.getInstance();
    }

    /**
     * Add product to cart dynamically checking existence
     */
    public boolean addToCart(Product product, int quantityToAdd) {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null) return false;

        // Check if stock is sufficient
        if (product.getStockQuantity() < quantityToAdd) {
            return false;
        }

        Optional<CartItem> existingItemOpt = cartItemDAO.findByUserAndProduct(currentUser.getId(), product.getId());

        if (existingItemOpt.isPresent()) {
            CartItem item = existingItemOpt.get();
            int newQty = item.getQuantity() + quantityToAdd;
            
            // Re-verify against available stock
            if (newQty > product.getStockQuantity()) {
                return false;
            }
            item.setQuantity(newQty);
            return cartItemDAO.update(item);
        } else {
            CartItem newItem = new CartItem();
            newItem.setUserId(currentUser.getId());
            newItem.setProductId(product.getId());
            newItem.setQuantity(quantityToAdd);
            return cartItemDAO.save(newItem);
        }
    }

    /**
     * Delete cart Item from persistence
     */
    public boolean removeFromCart(int cartItemId) {
        return cartItemDAO.deleteById(cartItemId);
    }

    /**
     * Modifies item quantity manually
     */
    public boolean updateQuantity(int cartItemId, int newQuantity) {
        Optional<CartItem> itemOpt = cartItemDAO.findById(cartItemId);
        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            if (newQuantity <= 0) {
                return removeFromCart(cartItemId);
            }
            
            // Check stock using cache
            Product product = cacheManager.getProduct(item.getProductId());
            if (product != null && product.getStockQuantity() >= newQuantity) {
                item.setQuantity(newQuantity);
                return cartItemDAO.update(item);
            }
        }
        return false;
    }

    /**
     * Retrieves User Cart
     */
    public List<CartItem> getUserCart() {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null) return java.util.Collections.emptyList();
        
        return cartItemDAO.findByUserId(currentUser.getId());
    }

    /**
     * Dynamically calculation combining Cache + Database 
     */
    public double calculateTotal() {
        List<CartItem> items = getUserCart();
        double total = 0.0;
        
        for (CartItem item : items) {
            Product product = cacheManager.getProduct(item.getProductId());
            if (product != null) {
                total += (product.getPrice() * item.getQuantity());
            }
        }
        return total;
    }

    /**
     * Clean successfully finished orders Cart
     */
    public void clearCart() {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser != null) {
            cartItemDAO.deleteByUserId(currentUser.getId());
        }
    }
}
