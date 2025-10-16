package com.hackathonfinder.model;

import java.time.LocalDateTime;

/**
 * UserHackathon entity representing the relationship between users and hackathons
 */
public class UserHackathon {
    
    private Long id;
    
    private User user;
    
    private Hackathon hackathon;
    
    private Status status;
    
    private LocalDateTime savedAt;
    
    private LocalDateTime registeredAt;
    
    private LocalDateTime attendedAt;
    
    private Boolean reminderEnabled;
    
    private LocalDateTime reminderTime;

    public enum Status {
        SAVED,
        REGISTERED,
        ATTENDED,
        CANCELLED
    }

    // Constructors
    public UserHackathon() {
        this.reminderEnabled = false;
    }

    public UserHackathon(User user, Hackathon hackathon, Status status) {
        this();
        this.user = user;
        this.hackathon = hackathon;
        this.status = status;
        
        switch (status) {
            case SAVED:
                this.savedAt = LocalDateTime.now();
                break;
            case REGISTERED:
                this.registeredAt = LocalDateTime.now();
                break;
            case ATTENDED:
                this.attendedAt = LocalDateTime.now();
                break;
            case CANCELLED:
                // Cancelled - no timestamp set by default, keep fields as-is
                break;
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Hackathon getHackathon() {
        return hackathon;
    }

    public void setHackathon(Hackathon hackathon) {
        this.hackathon = hackathon;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getSavedAt() {
        return savedAt;
    }

    public void setSavedAt(LocalDateTime savedAt) {
        this.savedAt = savedAt;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public LocalDateTime getAttendedAt() {
        return attendedAt;
    }

    public void setAttendedAt(LocalDateTime attendedAt) {
        this.attendedAt = attendedAt;
    }

    public Boolean getReminderEnabled() {
        return reminderEnabled;
    }

    public void setReminderEnabled(Boolean reminderEnabled) {
        this.reminderEnabled = reminderEnabled;
    }

    public LocalDateTime getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(LocalDateTime reminderTime) {
        this.reminderTime = reminderTime;
    }

    @Override
    public String toString() {
        return "UserHackathon{" +
                "id=" + id +
                ", user=" + (user != null ? user.getName() : null) +
                ", hackathon=" + (hackathon != null ? hackathon.getTitle() : null) +
                ", status=" + status +
                '}';
    }
}