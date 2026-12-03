package com.shopfusion.dao;

import com.shopfusion.model.UserAddress;

import java.util.List;

public interface AddressDAO {

    List<UserAddress> findAddressesByUserId(Long userId);

    UserAddress findAddressByIdAndUserId(Long addressId, Long userId);

    Long createAddress(UserAddress address);
}
