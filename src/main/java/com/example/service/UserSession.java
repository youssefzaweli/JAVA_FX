package com.example.service;

import com.example.entity.User;

/**
 * Singleton holding the currently authenticated user for the session.
 */
public class UserSession {
    private static UserSession instance;
    private User currentUser;

    private UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) instance = new UserSession();
        return instance;
    }

    public User getCurrentUser() { return currentUser; }

    public void setCurrentUser(User user) { this.currentUser = user; }

    public boolean isLoggedIn() { return currentUser != null; }

    /** Delegates to User.isAdmin() which checks the Symfony roles JSON column */
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public void logout() { currentUser = null; }
}
