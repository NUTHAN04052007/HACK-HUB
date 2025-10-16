package com.hackathonfinder.model;

import java.time.LocalDateTime;

/**
 * HackathonResult entity representing the result of a user's participation in a hackathon
 */
public class HackathonResult {
    
    private Long id;
    
    private User user;
    
    private Hackathon hackathon;
    
    private Result result;
    
    private Integer position;
    
    private String teamName;
    
    private String projectName;
    
    private String projectDescription;
    
    private String prizeWon;
    
    private Integer pointsEarned;
    
    private LocalDateTime resultDate;
    
    private LocalDateTime createdAt;

    public enum Result {
        WIN,
        LOSE,
        PARTICIPATED,
        DISQUALIFIED
    }

    // Constructors
    public HackathonResult() {
        this.createdAt = LocalDateTime.now();
        this.resultDate = LocalDateTime.now();
    }

    public HackathonResult(User user, Hackathon hackathon, Result result) {
        this();
        this.user = user;
        this.hackathon = hackathon;
        this.result = result;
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

    public Result getResult() {
        return result;
    }

    public void setResult(Result result) {
        this.result = result;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public String getPrizeWon() {
        return prizeWon;
    }

    public void setPrizeWon(String prizeWon) {
        this.prizeWon = prizeWon;
    }

    public Integer getPointsEarned() {
        return pointsEarned;
    }

    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }

    public LocalDateTime getResultDate() {
        return resultDate;
    }

    public void setResultDate(LocalDateTime resultDate) {
        this.resultDate = resultDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "HackathonResult{" +
                "id=" + id +
                ", user=" + (user != null ? user.getName() : null) +
                ", hackathon=" + (hackathon != null ? hackathon.getTitle() : null) +
                ", result=" + result +
                ", position=" + position +
                '}';
    }
}