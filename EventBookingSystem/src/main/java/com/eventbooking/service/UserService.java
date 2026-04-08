package com.eventbooking.service;

import com.eventbooking.dao.UserDAO;
import com.eventbooking.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for User-related business logic.
 */
public class UserService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Registers a new user with role USER.
     * @return the new user with assigned ID, or empty if email already exists
     */
    public Optional<User> register(String name, String email, String password) {
        if (name  == null || name.isBlank())     throw new IllegalArgumentException("Name cannot be empty.");
        if (email == null || email.isBlank())    throw new IllegalArgumentException("Email cannot be empty.");
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (!email.contains("@"))               throw new IllegalArgumentException("Invalid email format.");

        if (userDAO.emailExists(email)) {
            return Optional.empty(); // email taken
        }

        User user = new User(0, name.trim(), email.trim().toLowerCase(), password, "USER");
        int id = userDAO.save(user);
        if (id > 0) {
            user.setId(id);
            return Optional.of(user);
        }
        return Optional.empty();
    }

    /**
     * Authenticates a user by email and password.
     * @return the authenticated User, or empty if credentials are invalid
     */
    public Optional<User> login(String email, String password) {
        if (email == null || password == null) return Optional.empty();
        return userDAO.findByEmail(email.trim().toLowerCase())
                      .filter(u -> u.getPassword().equals(password));
    }

    /**
     * Returns all registered users (admin use).
     */
    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    /**
     * Finds a user by ID.
     */
    public Optional<User> getUserById(int id) {
        return userDAO.findById(id);
    }
}
