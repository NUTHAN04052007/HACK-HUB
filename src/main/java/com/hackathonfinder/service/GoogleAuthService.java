package com.hackathonfinder.service;

import com.hackathonfinder.model.User;
import com.hackathonfinder.model.UserRole;
import java.util.concurrent.CompletableFuture;

/**
 * Service for handling authentication (simplified version)
 * Note: Google OAuth functionality is disabled to avoid dependency issues
 */
public class GoogleAuthService {
    
    private User currentUser;
    private DatabaseService databaseService;
    
    public GoogleAuthService(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }
    
    /**
     * Authenticate user (simplified version - Google OAuth disabled)
     * @return CompletableFuture containing the authenticated user
     */
    public CompletableFuture<User> authenticateUser() {
        return CompletableFuture.supplyAsync(() -> {
            // For now, return a default user since Google OAuth is disabled
            return authenticateWithCredentials("Demo User", "demo@example.com");
        });
    }
    
    /**
     * Authenticate user with manual credentials
     */
    public User authenticateWithCredentials(String name, String email) {
        return authenticateWithCredentials(name, email, UserRole.USER);
    }
    
    /**
     * Authenticate user with manual credentials and specific role
     */
    public User authenticateWithCredentials(String name, String email, UserRole role) {
        try {
            User user = new User(name, email, null, role);
            
            // Check if user exists in database
            if (databaseService != null) {
                User existingUser = databaseService.findUserByEmail(email);
                if (existingUser != null) {
                    this.currentUser = existingUser;
                } else {
                    this.currentUser = databaseService.saveUser(user);
                }
            } else {
                // If no database service, just use the user object
                this.currentUser = user;
            }
            
            return currentUser;
            
        } catch (Exception e) {
            // Fallback to creating user without database
            this.currentUser = new User(name, email, null, role);
            return currentUser;
        }
    }
    
    /**
     * Authenticate as a creator
     */
    public User authenticateAsCreator(String name, String email) {
        return authenticateWithCredentials(name, email, UserRole.CREATOR);
    }
    
    /**
     * Authenticate as a regular user
     */
    public User authenticateAsUser(String name, String email) {
        return authenticateWithCredentials(name, email, UserRole.USER);
    }
    
    /**
     * Verify ID token (simplified - always returns null since Google OAuth is disabled)
     */
    public User verifyIdToken(String idTokenString) {
        // Google OAuth functionality disabled
        return null;
    }
    
    /**
     * Get the currently authenticated user
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Check if user is authenticated
     */
    public boolean isAuthenticated() {
        return currentUser != null;
    }
    
    /**
     * Check if current user is a creator
     */
    public boolean isCreator() {
        return isAuthenticated() && currentUser.isCreator();
    }
    
    /**
     * Check if current user is a regular user
     */
    public boolean isUser() {
        return isAuthenticated() && currentUser.isUser();
    }
    
    /**
     * Check if current user has permission to create hackathons
     */
    public boolean canCreateHackathons() {
        return isAuthenticated() && currentUser.getRole().canCreateHackathons();
    }
    
    /**
     * Check if current user has permission to browse hackathons
     */
    public boolean canBrowseHackathons() {
        return isAuthenticated() && currentUser.getRole().canBrowseHackathons();
    }
    
    /**
     * Validate user role for specific action
     */
    public boolean validateRole(UserRole requiredRole) {
        return isAuthenticated() && currentUser.getRole() == requiredRole;
    }
    
    /**
     * Logout the current user
     */
    public void logout() {
        this.currentUser = null;
    }
    
    /**
     * Get authorization URL (simplified - returns placeholder since Google OAuth is disabled)
     */
    public String getAuthorizationUrl() {
        return "http://localhost:8888/auth/google";
    }
}