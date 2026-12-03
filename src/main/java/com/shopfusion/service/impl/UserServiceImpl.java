package com.shopfusion.service.impl;

import com.shopfusion.dao.UserDAO;
import com.shopfusion.dao.impl.UserDAOImpl;
import com.shopfusion.model.User;
import com.shopfusion.service.AuthResult;
import com.shopfusion.service.UserService;
import com.shopfusion.util.PasswordUtil;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.regex.Pattern;

public class UserServiceImpl implements UserService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[+0-9\\s\\-()]{7,15}$"
    );

    private final UserDAO userDAO;

    public UserServiceImpl() {
        this.userDAO = new UserDAOImpl();
    }

    public UserServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public AuthResult login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return AuthResult.failure("Please enter both email and password.");
        }

        String cleanEmail = email.trim().toLowerCase();
        User user = userDAO.findByEmail(cleanEmail);

        if (user == null) {
            return AuthResult.failure("Invalid email or password.");
        }

        if (user.isBlocked()) {
            return AuthResult.failure("Your account has been suspended. Please contact customer support.");
        }

        if (!user.isActive()) {
            return AuthResult.failure("Your account is currently inactive. Please contact customer support.");
        }

        boolean passwordMatches = PasswordUtil.checkPassword(password, user.getPasswordHash());
        if (!passwordMatches) {
            return AuthResult.failure("Invalid email or password.");
        }

        userDAO.updateLastLogin(user.getId());
        return AuthResult.success(user.sanitize());
    }

    @Override
    public AuthResult register(String name, String email, String phone, String password, String confirmPassword) {
        // Name validation
        if (name == null || name.trim().isBlank()) {
            return AuthResult.failure("Full name is required.");
        }
        String cleanName = name.trim();
        if (cleanName.length() < 2 || cleanName.length() > 100) {
            return AuthResult.failure("Name must be between 2 and 100 characters.");
        }

        // Email validation
        if (email == null || email.trim().isBlank()) {
            return AuthResult.failure("Email address is required.");
        }
        String cleanEmail = email.trim().toLowerCase();
        if (cleanEmail.length() > 150 || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            return AuthResult.failure("Please provide a valid email address.");
        }

        // Phone validation (optional)
        String cleanPhone = null;
        if (phone != null && !phone.trim().isBlank()) {
            cleanPhone = phone.trim();
            if (!PHONE_PATTERN.matcher(cleanPhone).matches()) {
                return AuthResult.failure("Please provide a valid phone number (7 to 15 digits).");
            }
        }

        // Password validation
        if (password == null || password.length() < 6) {
            return AuthResult.failure("Password must be at least 6 characters long.");
        }
        if (password.length() > 72) {
            return AuthResult.failure("Password cannot exceed 72 characters.");
        }

        if (confirmPassword == null || !password.equals(confirmPassword)) {
            return AuthResult.failure("Passwords do not match.");
        }

        // Uniqueness check
        if (userDAO.existsByEmail(cleanEmail)) {
            return AuthResult.failure("An account with this email address already exists.");
        }

        // Hash password with BCrypt
        String passwordHash = PasswordUtil.hashPassword(password);

        User newUser = new User();
        newUser.setName(cleanName);
        newUser.setEmail(cleanEmail);
        newUser.setPhone(cleanPhone);
        newUser.setPasswordHash(passwordHash);
        newUser.setRole("CUSTOMER");
        newUser.setStatus("ACTIVE");

        Long generatedId = userDAO.createUser(newUser);
        if (generatedId == null) {
            return AuthResult.failure("Account registration failed due to an internal error. Please try again.");
        }

        newUser.setId(generatedId);
        return AuthResult.success(newUser.sanitize());
    }

    @Override
    public AuthResult loginWithGoogle(String email, String name) {
        if (email == null || email.trim().isBlank()) {
            return AuthResult.failure("Google account email is required.");
        }

        String cleanEmail = email.trim().toLowerCase();
        if (cleanEmail.length() > 150 || !EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            return AuthResult.failure("Please enter a valid Google email address.");
        }

        User existing = userDAO.findByEmail(cleanEmail);
        if (existing != null) {
            if (existing.isBlocked()) {
                return AuthResult.failure("Your account has been suspended. Please contact customer support.");
            }
            if (!existing.isActive()) {
                return AuthResult.failure("Your account is currently inactive. Please contact customer support.");
            }
            userDAO.updateLastLogin(existing.getId());
            return AuthResult.success(existing.sanitize());
        }

        String resolvedName = (name != null) ? name.trim() : "";
        if (resolvedName.length() < 2) {
            String localPart = cleanEmail.substring(0, cleanEmail.indexOf('@'));
            resolvedName = localPart.replace('.', ' ').replace('_', ' ').trim();
            if (resolvedName.length() < 2) {
                resolvedName = "Google User";
            } else {
                resolvedName = Character.toUpperCase(resolvedName.charAt(0)) + resolvedName.substring(1);
            }
        }
        if (resolvedName.length() > 100) {
            resolvedName = resolvedName.substring(0, 100);
        }

        byte[] randomBytes = new byte[24];
        new SecureRandom().nextBytes(randomBytes);
        String randomSecret = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        User newUser = new User();
        newUser.setName(resolvedName);
        newUser.setEmail(cleanEmail);
        newUser.setPhone(null);
        newUser.setPasswordHash(PasswordUtil.hashPassword(randomSecret));
        newUser.setRole("CUSTOMER");
        newUser.setStatus("ACTIVE");

        Long generatedId = userDAO.createUser(newUser);
        if (generatedId == null) {
            return AuthResult.failure("Could not complete Google Sign-In. Please try again.");
        }

        newUser.setId(generatedId);
        userDAO.updateLastLogin(generatedId);
        return AuthResult.success(newUser.sanitize());
    }

    @Override
    public User findById(Long id) {
        User user = userDAO.findById(id);
        return user != null ? user.sanitize() : null;
    }

    @Override
    public User findByEmail(String email) {
        User user = userDAO.findByEmail(email);
        return user != null ? user.sanitize() : null;
    }
}
