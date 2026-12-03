package com.shopfusion.dao;

import com.shopfusion.model.User;

public interface UserDAO {

    User findByEmail(String email);

    User findById(Long id);

    Long createUser(User user);

    boolean existsByEmail(String email);

    boolean updateLastLogin(Long userId);
}
