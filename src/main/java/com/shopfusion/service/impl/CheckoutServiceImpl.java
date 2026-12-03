package com.shopfusion.service.impl;

import com.shopfusion.dao.AddressDAO;
import com.shopfusion.dao.CartDAO;
import com.shopfusion.dao.OrderDAO;
import com.shopfusion.dao.impl.AddressDAOImpl;
import com.shopfusion.dao.impl.CartDAOImpl;
import com.shopfusion.dao.impl.OrderDAOImpl;
import com.shopfusion.model.*;
import com.shopfusion.service.CheckoutResult;
import com.shopfusion.service.CheckoutService;
import com.shopfusion.util.DBConnection;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CheckoutServiceImpl implements CheckoutService {

    private final AddressDAO addressDAO;
    private final CartDAO cartDAO;
    private final OrderDAO orderDAO;
    private final SecureRandom random = new SecureRandom();

    public CheckoutServiceImpl() {
        this.addressDAO = new AddressDAOImpl();
        this.cartDAO = new CartDAOImpl();
        this.orderDAO = new OrderDAOImpl();
    }

    public CheckoutServiceImpl(AddressDAO addressDAO, CartDAO cartDAO, OrderDAO orderDAO) {
        this.addressDAO = addressDAO;
        this.cartDAO = cartDAO;
        this.orderDAO = orderDAO;
    }

    @Override
    public List<UserAddress> getUserAddresses(Long userId) {
        if (userId == null || userId <= 0) {
            return List.of();
        }
        return addressDAO.findAddressesByUserId(userId);
    }

    @Override
    public UserAddress saveUserAddress(UserAddress address) {
        if (address == null || address.getUserId() == null) {
            return null;
        }
        Long id = addressDAO.createAddress(address);
        if (id != null) {
            address.setId(id);
            return address;
        }
        return null;
    }

    @Override
    public CheckoutResult placeOrder(Long userId, Long addressId, UserAddress newAddress) {
        if (userId == null || userId <= 0) {
            return CheckoutResult.failure("Authentication required to place an order.");
        }

        // 1. Resolve Delivery Address
        UserAddress selectedAddress = null;
        if (addressId != null && addressId > 0) {
            selectedAddress = addressDAO.findAddressByIdAndUserId(addressId, userId);
            if (selectedAddress == null) {
                return CheckoutResult.failure("The selected delivery address is invalid or does not belong to your account.");
            }
        } else if (newAddress != null) {
            String validationError = validateAddress(newAddress);
            if (validationError != null) {
                return CheckoutResult.failure(validationError);
            }
            newAddress.setUserId(userId);
            Long newAddrId = addressDAO.createAddress(newAddress);
            if (newAddrId == null) {
                return CheckoutResult.failure("Failed to save shipping address. Please check your information and try again.");
            }
            newAddress.setId(newAddrId);
            selectedAddress = newAddress;
        } else {
            return CheckoutResult.failure("Please select or enter a shipping address.");
        }

        // 2. Execute Transaction
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Re-read active cart
            Cart cart = cartDAO.findActiveCartByUserId(userId);
            if (cart == null || !"ACTIVE".equalsIgnoreCase(cart.getStatus())) {
                conn.rollback();
                return CheckoutResult.failure("No active shopping cart found. It may have already been ordered.");
            }

            List<CartItem> cartItems = cartDAO.getCartItemsWithDetails(cart.getId());
            if (cartItems == null || cartItems.isEmpty()) {
                conn.rollback();
                return CheckoutResult.failure("Your shopping bag is empty. Please add items before checking out.");
            }

            // Validate inventory and compute server-authoritative totals
            BigDecimal subtotal = BigDecimal.ZERO;

            for (CartItem item : cartItems) {
                if (item.getVariantId() == null || item.getQuantity() <= 0) {
                    conn.rollback();
                    return CheckoutResult.failure("Cart contains an invalid item.");
                }

                // Row-level lock on inventory to prevent concurrency race conditions
                int availableStock = orderDAO.lockAndGetAvailableStock(conn, item.getVariantId());
                if (availableStock < 0) {
                    conn.rollback();
                    return CheckoutResult.failure("Inventory record not found for '" + item.getProductName() + "'.");
                }

                if (availableStock < item.getQuantity()) {
                    conn.rollback();
                    return CheckoutResult.failure("Insufficient stock for '" + item.getProductName() +
                            "'. Available: " + Math.max(0, availableStock) + ", Requested: " + item.getQuantity() + ".");
                }

                ProductVariant variant = cartDAO.findVariantWithInventory(item.getVariantId());
                if (variant == null || !"ACTIVE".equalsIgnoreCase(variant.getStatus())) {
                    conn.rollback();
                    return CheckoutResult.failure("Item '" + item.getProductName() + "' is no longer available.");
                }

                BigDecimal currentUnitPrice = (variant.getDiscountPrice() != null && variant.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0)
                        ? variant.getDiscountPrice()
                        : variant.getPrice();

                BigDecimal lineTotal = currentUnitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
                subtotal = subtotal.add(lineTotal);
            }

            BigDecimal shipping = BigDecimal.ZERO;
            BigDecimal tax = BigDecimal.ZERO;
            BigDecimal discount = BigDecimal.ZERO;
            BigDecimal totalAmount = subtotal.add(shipping).add(tax).subtract(discount);

            // Generate unique order number
            String orderNumber = generateUniqueOrderNumber(conn);

            // Create Order record
            Order order = new Order();
            order.setOrderNumber(orderNumber);
            order.setUserId(userId);
            order.setSubtotal(subtotal);
            order.setShippingAmount(shipping);
            order.setTaxAmount(tax);
            order.setDiscountAmount(discount);
            order.setTotalAmount(totalAmount);
            order.setOrderStatus("PLACED");
            order.setPaymentStatus("PENDING");

            Long orderId = orderDAO.createOrder(conn, order);
            if (orderId == null) {
                conn.rollback();
                return CheckoutResult.failure("Unable to create order. Please try again.");
            }

            // Create Order Items, Deduct Inventory, Record Movements
            for (CartItem item : cartItems) {
                ProductVariant variant = cartDAO.findVariantWithInventory(item.getVariantId());
                BigDecimal currentUnitPrice = (variant.getDiscountPrice() != null && variant.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0)
                        ? variant.getDiscountPrice()
                        : variant.getPrice();
                BigDecimal lineTotal = currentUnitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(orderId);
                orderItem.setVariantId(item.getVariantId());
                orderItem.setProductName(item.getProductName() != null ? item.getProductName() : "Product");
                orderItem.setSku(item.getSku() != null ? item.getSku() : variant.getSku());
                orderItem.setQuantity(item.getQuantity());
                orderItem.setUnitPrice(currentUnitPrice);
                orderItem.setDiscountAmount(BigDecimal.ZERO);
                orderItem.setTotalPrice(lineTotal);

                boolean itemSaved = orderDAO.createOrderItem(conn, orderItem);
                if (!itemSaved) {
                    conn.rollback();
                    return CheckoutResult.failure("Failed to save order item details.");
                }

                // Inventory reduction
                boolean deducted = orderDAO.deductInventory(conn, item.getVariantId(), item.getQuantity());
                if (!deducted) {
                    conn.rollback();
                    return CheckoutResult.failure("Inventory deduction failed for '" + item.getProductName() + "'.");
                }

                // Inventory movement audit record
                boolean movementLogged = orderDAO.recordInventoryMovement(
                        conn,
                        item.getVariantId(),
                        "SALE",
                        item.getQuantity(),
                        "ORDER",
                        orderId,
                        "Order placement #" + orderNumber
                );
                if (!movementLogged) {
                    conn.rollback();
                    return CheckoutResult.failure("Failed to record inventory audit record.");
                }
            }

            // Create immutable Order Address Snapshot
            OrderAddress orderAddress = OrderAddress.fromUserAddress(selectedAddress, orderId);
            boolean addressSaved = orderDAO.createOrderAddress(conn, orderAddress);
            if (!addressSaved) {
                conn.rollback();
                return CheckoutResult.failure("Failed to save order delivery address snapshot.");
            }

            // Mark active cart as ORDERED
            boolean cartOrdered = orderDAO.markCartOrdered(conn, cart.getId());
            if (!cartOrdered) {
                conn.rollback();
                return CheckoutResult.failure("Failed to update cart status.");
            }

            // Commit the entire atomic transaction
            conn.commit();

            order.setShippingAddress(orderAddress);
            return CheckoutResult.success(order);

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            e.printStackTrace();
            return CheckoutResult.failure("An error occurred during order processing. No changes were made. Please try again.");
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }
    }

    @Override
    public Order getOrderConfirmation(String orderNumber, Long userId) {
        if (orderNumber == null || userId == null) {
            return null;
        }

        Order order = orderDAO.findOrderByOrderNumber(orderNumber, userId);
        if (order != null) {
            List<OrderItem> items = orderDAO.findOrderItemsWithDetails(order.getId());
            order.setItems(items);

            OrderAddress address = orderDAO.findOrderAddress(order.getId());
            order.setShippingAddress(address);
        }
        return order;
    }

    private String generateUniqueOrderNumber(Connection conn) throws SQLException {
        for (int i = 0; i < 10; i++) {
            long ts = System.currentTimeMillis();
            int suffix = 1000 + random.nextInt(9000);
            String candidate = "SF-" + ts + "-" + suffix;
            if (!orderDAO.orderNumberExists(conn, candidate)) {
                return candidate;
            }
        }
        return "SF-" + System.currentTimeMillis() + "-" + System.nanoTime() % 10000;
    }

    private String validateAddress(UserAddress addr) {
        if (addr.getFullName() == null || addr.getFullName().trim().length() < 2) {
            return "Please provide a valid recipient full name.";
        }
        if (addr.getPhone() == null || addr.getPhone().trim().length() < 7) {
            return "Please provide a valid phone number (at least 7 digits).";
        }
        if (addr.getAddressLine1() == null || addr.getAddressLine1().trim().isBlank()) {
            return "Address line 1 is required.";
        }
        if (addr.getCity() == null || addr.getCity().trim().isBlank()) {
            return "City is required.";
        }
        if (addr.getState() == null || addr.getState().trim().isBlank()) {
            return "State is required.";
        }
        if (addr.getPincode() == null || addr.getPincode().trim().length() < 5) {
            return "Please provide a valid postal code / PIN code.";
        }
        return null;
    }
}
