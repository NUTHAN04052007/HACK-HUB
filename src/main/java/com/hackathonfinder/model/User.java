package com.hackathonfinder.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * User entity representing a user in the system
 */
public class User {
    private Long id;
    private String name;
    private String email;
    private String googleId;
    private String profilePictureUrl;
    private UserRole role;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private Integer experienceYears;
    private List<String> programmingLanguages;

    // Constructors
    public User() {
        this.createdAt = LocalDateTime.now();
        this.role = UserRole.USER; // Default role
        this.programmingLanguages = new ArrayList<>();
        this.experienceYears = 0;
    }

    public User(String name, String email, String googleId) {
        this();
        this.name = name;
        this.email = email;
        this.googleId = googleId;
    }

    public User(String name, String email, String googleId, UserRole role) {
        this();
        this.name = name;
        this.email = email;
        this.googleId = googleId;
        this.role = role;
    }

    public User(String name, String email, String googleId, Integer experienceYears, List<String> programmingLanguages) {
        this();
        this.name = name;
        this.email = email;
        this.googleId = googleId;
        this.experienceYears = experienceYears;
        this.programmingLanguages = programmingLanguages != null ? new ArrayList<>(programmingLanguages) : new ArrayList<>();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGoogleId() {
        return googleId;
    }

    public void setGoogleId(String googleId) {
        this.googleId = googleId;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public List<String> getProgrammingLanguages() {
        return programmingLanguages;
    }

    public void setProgrammingLanguages(List<String> programmingLanguages) {
        this.programmingLanguages = programmingLanguages != null ? new ArrayList<>(programmingLanguages) : new ArrayList<>();
    }

    public void addProgrammingLanguage(String language) {
        if (language != null && !language.trim().isEmpty() && !this.programmingLanguages.contains(language)) {
            this.programmingLanguages.add(language);
        }
    }

    public void removeProgrammingLanguage(String language) {
        this.programmingLanguages.remove(language);
    }

    public boolean knowsLanguage(String language) {
        return this.programmingLanguages.contains(language);
    }

    // Convenience methods for role checking
    public boolean isCreator() {
        return role == UserRole.CREATOR;
    }

    public boolean isUser() {
        return role == UserRole.USER;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", googleId='" + googleId + '\'' +
                '}';
    }
}