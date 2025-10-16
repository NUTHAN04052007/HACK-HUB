package com.hackathonfinder.model;

/**
 * Enum defining different user roles in the HackHub system
 */
public enum UserRole {
    /**
     * Regular user who can browse hackathons, save favorites, and track progress
     */
    USER("User", "Can browse hackathons, save favorites, and track progress"),
    
    /**
     * Creator who can create hackathons, manage events, and view analytics
     */
    CREATOR("Creator", "Can create hackathons, manage events, and view analytics");
    
    private final String displayName;
    private final String description;
    
    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if this role has permission to create hackathons
     */
    public boolean canCreateHackathons() {
        return this == CREATOR;
    }
    
    /**
     * Check if this role has permission to manage events
     */
    public boolean canManageEvents() {
        return this == CREATOR;
    }
    
    /**
     * Check if this role has permission to view analytics
     */
    public boolean canViewAnalytics() {
        return this == CREATOR;
    }
    
    /**
     * Check if this role has permission to browse hackathons
     */
    public boolean canBrowseHackathons() {
        return true; // Both roles can browse
    }
    
    /**
     * Check if this role has permission to save favorites
     */
    public boolean canSaveFavorites() {
        return true; // Both roles can save favorites
    }
    
    /**
     * Check if this role has permission to track progress
     */
    public boolean canTrackProgress() {
        return true; // Both roles can track progress
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}