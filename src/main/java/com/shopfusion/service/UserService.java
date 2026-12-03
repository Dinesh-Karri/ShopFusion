package com.shopfusion.service;

import com.shopfusion.model.User;

public interface UserService {

    AuthResult login(String email, String password);

    AuthResult register(String name, String email, String phone, String password, String confirmPassword);

    AuthResult loginWithGoogle(String email, String name);

    User findById(Long id);

    User findByEmail(String email);
}
