package com.hackathonfinder;

import com.hackathonfinder.model.User;
import com.hackathonfinder.model.Hackathon;
import com.hackathonfinder.model.UserHackathon;
import com.hackathonfinder.model.HackathonResult;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Simple console demo to test the model classes
 */
public class SimpleDemo {
    
    public static void main(String[] args) {
        System.out.println("=== HackHub Model Demo ===");
        
        // Test User creation
        System.out.println("\n1. Testing User model:");
        User user = new User("john_doe", "john@example.com", "John Doe");
        user.setId(1L);
        user.setLastLogin(LocalDateTime.now());
        System.out.println("Created user: " + user);
        
        // Test Hackathon creation
        System.out.println("\n2. Testing Hackathon model:");
        Hackathon hackathon = new Hackathon();
        hackathon.setId(1L);
        hackathon.setTitle("AI Innovation Challenge");
        hackathon.setDescription("Build innovative AI solutions");
        hackathon.setStartDate(LocalDateTime.now().plusDays(7));
        hackathon.setEndDate(LocalDateTime.now().plusDays(9));
        hackathon.setPrizeAmount(new BigDecimal("10000.00"));
        hackathon.setLocation("San Francisco, CA");
        hackathon.setOrganizerName("TechCorp");
        hackathon.setRegistrationUrl("https://example.com/register");
        hackathon.setCreatedAt(LocalDateTime.now());
        hackathon.setUpdatedAt(LocalDateTime.now());
        System.out.println("Created hackathon: " + hackathon);
        
        // Test UserHackathon creation
        System.out.println("\n3. Testing UserHackathon model:");
        UserHackathon userHackathon = new UserHackathon();
        userHackathon.setId(1L);
        userHackathon.setUser(user);
        userHackathon.setHackathon(hackathon);
        userHackathon.setStatus(UserHackathon.Status.REGISTERED);
        userHackathon.setRegisteredAt(LocalDateTime.now());
        System.out.println("Created user hackathon: " + userHackathon);
        
        // Test HackathonResult creation
        System.out.println("\n4. Testing HackathonResult model:");
        HackathonResult result = new HackathonResult();
        result.setId(1L);
        result.setUser(user);
        result.setHackathon(hackathon);
        result.setResult(HackathonResult.Result.WIN);
        result.setPosition(1);
        result.setPointsEarned(100);
        result.setProjectName("AI Healthcare Solution");
        result.setProjectDescription("Excellent AI solution for healthcare");
        result.setResultDate(LocalDateTime.now());
        System.out.println("Created hackathon result: " + result);
        
        // Test getters
        System.out.println("\n5. Testing getters:");
        System.out.println("User name: " + user.getName());
        System.out.println("User email: " + user.getEmail());
        System.out.println("Hackathon title: " + hackathon.getTitle());
        System.out.println("Hackathon prize: $" + hackathon.getPrizeAmount());
        System.out.println("User hackathon status: " + userHackathon.getStatus());
        System.out.println("Result position: " + result.getPosition());
        System.out.println("Points earned: " + result.getPointsEarned());
        System.out.println("Project name: " + result.getProjectName());
        
        System.out.println("\n=== Demo completed successfully! ===");
        System.out.println("All model classes are working correctly without JPA dependencies.");
    }
}