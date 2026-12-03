package com.shopfusion.service;

import com.shopfusion.model.Order;
import com.shopfusion.model.UserAddress;

import java.util.List;

public interface CheckoutService {

    List<UserAddress> getUserAddresses(Long userId);

    UserAddress saveUserAddress(UserAddress address);

    CheckoutResult placeOrder(Long userId, Long addressId, UserAddress newAddress);

    Order getOrderConfirmation(String orderNumber, Long userId);
}
