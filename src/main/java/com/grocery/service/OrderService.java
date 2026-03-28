package com.grocery.service;

import com.grocery.dao.OrderDAO;
import com.grocery.dao.OrderItemDAO;
import com.grocery.model.CartItem;
import com.grocery.model.Order;
import com.grocery.model.OrderItem;
import com.grocery.model.Product;
import com.grocery.model.User;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * Executes business logic tied to complete Order checkout and item tracking.
 */
public class OrderService {

    private final OrderDAO orderDAO;
    private final OrderItemDAO orderItemDAO;
    private final CartService cartService;
    private final CacheManager cacheManager;

    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.orderItemDAO = new OrderItemDAO();
        this.cartService = new CartService();
        this.cacheManager = CacheManager.getInstance();
    }

    /**
     * Complete Order Checkout Process matching Cache and Data Storage requirements
     */
    public boolean placeOrder(int addressId) {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null) return false;

        List<CartItem> cartItems = cartService.getUserCart();
        if (cartItems.isEmpty()) return false;

        double totalAmount = cartService.calculateTotal();

        // Register Order Status
        Order newOrder = new Order();
        newOrder.setUserId(currentUser.getId());
        newOrder.setAddressId(addressId);
        newOrder.setTotalAmount(totalAmount);
        newOrder.setStatus("Pending");
        newOrder.setOrderDate(new Timestamp(System.currentTimeMillis()));

        boolean orderSaved = orderDAO.save(newOrder);
        
        if (orderSaved) {
            // Need ID to insert items, BaseDAO.save() automatically populates the ID into newOrder
            int orderId = newOrder.getId();

            for (CartItem cartItem : cartItems) {
                // Invalidate Cache and deduct Stock quantities correctly 
                Product currentProduct = cacheManager.getProduct(cartItem.getProductId());
                
                if (currentProduct != null) {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrderId(orderId);
                    orderItem.setProductId(currentProduct.getId());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setPriceAtPurchase(currentProduct.getPrice());

                    orderItemDAO.save(orderItem);

                    // Reduce Stock inside concurrent safe CacheManager
                    cacheManager.reduceStock(cartItem.getProductId(), cartItem.getQuantity());
                }
            }

            // Cleanup User Cache globally 
            cartService.clearCart();
            return true;
        }

        return false;
    }

    /**
     * Retrieve Order History
     */
    public List<Order> getOrderHistory() {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser != null) {
            return orderDAO.findByUserId(currentUser.getId());
        }
        return java.util.Collections.emptyList();
    }

    /**
     * Updates Order Status dynamically
     */
    public boolean updateOrderStatus(int orderId, String newStatus) {
        Optional<Order> orderOpt = orderDAO.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(newStatus);
            return orderDAO.update(order);
        }
        return false;
    }
}
