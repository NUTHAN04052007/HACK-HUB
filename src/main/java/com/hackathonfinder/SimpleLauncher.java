package com.hackathonfinder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.hackathonfinder.model.Hackathon;
import com.hackathonfinder.model.HackathonResult;
import com.hackathonfinder.model.User;
import com.hackathonfinder.model.UserHackathon;
import com.hackathonfinder.model.UserRole;

/**
 * Simplified console-based launcher for HackHub
 * Demonstrates core functionality without external dependencies
 */
public class SimpleLauncher {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static List<User> users = new ArrayList<>();
    private static List<Hackathon> hackathons = new ArrayList<>();
    private static List<UserHackathon> userHackathons = new ArrayList<>();
    private static List<HackathonResult> results = new ArrayList<>();
    private static User currentUser = null;
    private static Scanner scanner = new Scanner(System.in);

    /**
     * Read a line from stdin safely. If stdin is closed (EOF), exit cleanly.
     */
    private static String readLineOrExit() {
        try {
            if (!scanner.hasNextLine()) {
                System.out.println("\nInput closed. Exiting.");
                scanner.close();
                System.exit(0);
            }
            return scanner.nextLine();
        } catch (Exception e) {
            System.out.println("\nInput closed. Exiting.");
            try { scanner.close(); } catch (Exception ignore) {}
            System.exit(0);
            return null;
        }
    }
    
    public static void main(String[] args) {
        System.out.println("=== Welcome to HackHub - Hackathon Finder ===");
        System.out.println("Simplified Console Version");
        System.out.println();
        
        // Initialize with sample data
        initializeSampleData();
        
        // Main application loop
        boolean running = true;
        while (running) {
            if (currentUser == null) {
                running = showLoginMenu();
            } else {
                running = showMainMenu();
            }
        }
        
        System.out.println("Thank you for using HackHub!");
        scanner.close();
    }
    
    private static void initializeSampleData() {
        // Create sample users
        User user1 = new User("alice_dev", "alice@example.com", "Alice Developer", UserRole.CREATOR);
        user1.setId(1L);
        users.add(user1);
        
        User user2 = new User("bob_coder", "bob@example.com", "Bob Coder", UserRole.USER);
        user2.setId(2L);
        users.add(user2);
        
        // Create sample hackathons
        Hackathon hack1 = new Hackathon();
        hack1.setId(1L);
        hack1.setTitle("AI Innovation Challenge 2024");
        hack1.setDescription("Build innovative AI solutions for healthcare");
        hack1.setStartDate(LocalDateTime.now().plusDays(7));
        hack1.setEndDate(LocalDateTime.now().plusDays(9));
        hack1.setPrizeAmount(new BigDecimal("10000.00"));
        hack1.setLocation("San Francisco, CA");
        hack1.setOrganizerName("TechCorp");
        hack1.setIsOnline(false);
        hack1.setIsStudentOnly(false);
        hackathons.add(hack1);
        
        Hackathon hack2 = new Hackathon();
        hack2.setId(2L);
        hack2.setTitle("Green Tech Hackathon");
        hack2.setDescription("Sustainable technology solutions");
        hack2.setStartDate(LocalDateTime.now().plusDays(14));
        hack2.setEndDate(LocalDateTime.now().plusDays(16));
        hack2.setPrizeAmount(new BigDecimal("5000.00"));
        hack2.setLocation("Online");
        hack2.setOrganizerName("EcoTech Foundation");
        hack2.setIsOnline(true);
        hack2.setIsStudentOnly(true);
        hackathons.add(hack2);
        
        Hackathon hack3 = new Hackathon();
        hack3.setId(3L);
        hack3.setTitle("Blockchain Revolution");
        hack3.setDescription("Next-generation blockchain applications");
        hack3.setStartDate(LocalDateTime.now().minusDays(30));
        hack3.setEndDate(LocalDateTime.now().minusDays(28));
        hack3.setPrizeAmount(new BigDecimal("15000.00"));
        hack3.setLocation("New York, NY");
        hack3.setOrganizerName("CryptoInnovate");
        hack3.setIsOnline(false);
        hack3.setIsStudentOnly(false);
        hackathons.add(hack3);
        
        System.out.println("Sample data initialized:");
        System.out.println("- " + users.size() + " users");
        System.out.println("- " + hackathons.size() + " hackathons");
        System.out.println();
    }
    
    private static boolean showLoginMenu() {
        System.out.println("=== Welcome to HackHub ===");
        System.out.println("Please select your login type:");
        System.out.println("1. Creator Login - Organize and manage hackathons");
        System.out.println("2. User Login - Participate in hackathons");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");
        
    String choice = readLineOrExit().trim();
        
        switch (choice) {
            case "1":
                return showCreatorLoginMenu();
            case "2":
                return showUserLoginMenu();
            case "3":
                return false;
            default:
                System.out.println("Invalid option. Please try again.");
        }
        
        System.out.println();
        return true;
    }
    
    private static boolean showCreatorLoginMenu() {
        System.out.println("\n=== Creator Login ===");
        System.out.println("1. Login as Alice Developer (Sample Creator)");
        System.out.println("2. Create new Creator account");
        System.out.println("3. Back to main menu");
        System.out.print("Choose an option: ");
        
    String choice = readLineOrExit().trim();
        
        switch (choice) {
            case "1":
                // Find Alice (creator)
                for (User user : users) {
                    if (user.isCreator() && user.getName().equals("Alice Developer")) {
                        currentUser = user;
                        currentUser.setLastLogin(LocalDateTime.now());
                        System.out.println("Logged in as Creator: " + currentUser.getName());
                        return true;
                    }
                }
                System.out.println("Creator not found!");
                break;
            case "2":
                createNewUser(UserRole.CREATOR);
                break;
            case "3":
                return true;
            default:
                System.out.println("Invalid option. Please try again.");
        }
        
        System.out.println();
        return true;
    }
    
    private static boolean showUserLoginMenu() {
        System.out.println("\n=== User Login ===");
        System.out.println("1. Login as Bob Coder (Sample User)");
        System.out.println("2. Create new User account");
        System.out.println("3. Back to main menu");
        System.out.print("Choose an option: ");
        
    String choice = readLineOrExit().trim();
        
        switch (choice) {
            case "1":
                // Find Bob (user)
                for (User user : users) {
                    if (user.isUser() && user.getName().equals("Bob Coder")) {
                        currentUser = user;
                        currentUser.setLastLogin(LocalDateTime.now());
                        System.out.println("Logged in as User: " + currentUser.getName());
                        return true;
                    }
                }
                System.out.println("User not found!");
                break;
            case "2":
                createNewUser(UserRole.USER);
                break;
            case "3":
                return true;
            default:
                System.out.println("Invalid option. Please try again.");
        }
        
        System.out.println();
        return true;
    }
    
    private static void createNewUser(UserRole role) {
        System.out.println("\n=== Create New " + role.getDisplayName() + " Account ===");
        System.out.println("Role: " + role.getDisplayName() + " - " + role.getDescription());
        System.out.println();
        
        System.out.print("Enter username: ");
    String username = readLineOrExit().trim();
        System.out.print("Enter email: ");
    String email = readLineOrExit().trim();
        System.out.print("Enter full name: ");
    String fullName = readLineOrExit().trim();
        
        User newUser = new User(username, email, fullName, role);
        newUser.setId((long) (users.size() + 1));
        users.add(newUser);
        
        currentUser = newUser;
        currentUser.setLastLogin(LocalDateTime.now());
        System.out.println("\n" + role.getDisplayName() + " account created and logged in: " + currentUser.getName());
        System.out.println("Role: " + currentUser.getRole().getDisplayName());
    }
    
    private static boolean showMainMenu() {
        System.out.println("=== HackHub Dashboard ===");
        System.out.println("Welcome, " + currentUser.getName() + " (" + currentUser.getRole().getDisplayName() + ")!");
        System.out.println("Last login: " + (currentUser.getLastLogin() != null ? 
            currentUser.getLastLogin().format(DATE_FORMATTER) : "First time"));
        System.out.println();
        
        if (currentUser.isCreator()) {
            return showCreatorMenu();
        } else {
            return showUserMenu();
        }
    }
    
    private static boolean showCreatorMenu() {
        System.out.println("=== Creator Dashboard ===");
        System.out.println("1. Browse All Hackathons");
        System.out.println("2. Create New Hackathon");
        System.out.println("3. Manage My Hackathons");
        System.out.println("4. View Participant Results");
        System.out.println("5. Creator Analytics");
        System.out.println("6. Logout");
        System.out.print("Choose an option: ");
        
    String choice = readLineOrExit().trim();
        
        switch (choice) {
            case "1":
                browseHackathons();
                break;
            case "2":
                createHackathon();
                break;
            case "3":
                manageMyHackathons();
                break;
            case "4":
                viewParticipantResults();
                break;
            case "5":
                viewCreatorAnalytics();
                break;
            case "6":
                currentUser = null;
                System.out.println("Logged out successfully.");
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
        
        System.out.println();
        return true;
    }
    
    private static boolean showUserMenu() {
        System.out.println("=== User Dashboard ===");
        System.out.println("1. Browse Hackathons");
        System.out.println("2. My Saved Hackathons");
        System.out.println("3. My Results");
        System.out.println("4. Add Result");
        System.out.println("5. View Progress");
        System.out.println("6. Logout");
        System.out.print("Choose an option: ");
        
    String choice = readLineOrExit().trim();
        
        switch (choice) {
            case "1":
                browseHackathons();
                break;
            case "2":
                viewSavedHackathons();
                break;
            case "3":
                viewMyResults();
                break;
            case "4":
                addResult();
                break;
            case "5":
                viewProgress();
                break;
            case "6":
                currentUser = null;
                System.out.println("Logged out successfully.");
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
        
        System.out.println();
        return true;
    }
    
    private static void browseHackathons() {
        System.out.println("=== Browse Hackathons ===");
        for (int i = 0; i < hackathons.size(); i++) {
            Hackathon hack = hackathons.get(i);
            System.out.println((i + 1) + ". " + hack.getTitle());
            System.out.println("   Prize: $" + hack.getPrizeAmount());
            System.out.println("   Location: " + hack.getLocation());
            System.out.println("   Start: " + hack.getStartDate().format(DATE_FORMATTER));
            System.out.println("   Online: " + (hack.getIsOnline() ? "Yes" : "No"));
            System.out.println("   Student Only: " + (hack.getIsStudentOnly() ? "Yes" : "No"));
            System.out.println();
        }
        
        System.out.print("Enter hackathon number to save (or 0 to go back): ");
    String choice = readLineOrExit().trim();
        
        try {
            int hackIndex = Integer.parseInt(choice) - 1;
            if (hackIndex >= 0 && hackIndex < hackathons.size()) {
                saveHackathon(hackathons.get(hackIndex));
            }
        } catch (NumberFormatException e) {
            // Invalid input, ignore
        }
    }
    
    private static void saveHackathon(Hackathon hackathon) {
        // Check if already saved
        for (UserHackathon uh : userHackathons) {
            if (uh.getUser().getId().equals(currentUser.getId()) && 
                uh.getHackathon().getId().equals(hackathon.getId())) {
                System.out.println("Hackathon already saved!");
                return;
            }
        }
        
        UserHackathon userHackathon = new UserHackathon();
        userHackathon.setId((long) (userHackathons.size() + 1));
        userHackathon.setUser(currentUser);
        userHackathon.setHackathon(hackathon);
        userHackathon.setStatus(UserHackathon.Status.SAVED);
        userHackathon.setSavedAt(LocalDateTime.now());
        userHackathons.add(userHackathon);
        
        System.out.println("Hackathon saved: " + hackathon.getTitle());
    }
    
    private static void viewSavedHackathons() {
        System.out.println("=== My Saved Hackathons ===");
        List<UserHackathon> myHackathons = new ArrayList<>();
        
        for (UserHackathon uh : userHackathons) {
            if (uh.getUser().getId().equals(currentUser.getId())) {
                myHackathons.add(uh);
            }
        }
        
        if (myHackathons.isEmpty()) {
            System.out.println("No saved hackathons yet. Browse hackathons to save some!");
            return;
        }
        
        for (UserHackathon uh : myHackathons) {
            System.out.println("- " + uh.getHackathon().getTitle());
            System.out.println("  Status: " + uh.getStatus());
            System.out.println("  Saved: " + (uh.getSavedAt() != null ? 
                uh.getSavedAt().format(DATE_FORMATTER) : "Unknown"));
            System.out.println();
        }
    }
    
    private static void viewMyResults() {
        System.out.println("=== My Results ===");
        List<HackathonResult> myResults = new ArrayList<>();
        
        for (HackathonResult result : results) {
            if (result.getUser().getId().equals(currentUser.getId())) {
                myResults.add(result);
            }
        }
        
        if (myResults.isEmpty()) {
            System.out.println("No results yet. Add some results to track your progress!");
            return;
        }
        
        for (HackathonResult result : myResults) {
            System.out.println("- " + result.getHackathon().getTitle());
            System.out.println("  Result: " + result.getResult());
            System.out.println("  Position: " + (result.getPosition() != null ? result.getPosition() : "N/A"));
            System.out.println("  Points: " + (result.getPointsEarned() != null ? result.getPointsEarned() : 0));
            if (result.getProjectName() != null) {
                System.out.println("  Project: " + result.getProjectName());
            }
            System.out.println();
        }
    }
    
    private static void addResult() {
        System.out.println("=== Add Result ===");
        
        // Show available hackathons
        System.out.println("Available hackathons:");
        for (int i = 0; i < hackathons.size(); i++) {
            System.out.println((i + 1) + ". " + hackathons.get(i).getTitle());
        }
        
        System.out.print("Select hackathon number: ");
    String choice = readLineOrExit().trim();
        
        try {
            int hackIndex = Integer.parseInt(choice) - 1;
            if (hackIndex >= 0 && hackIndex < hackathons.size()) {
                Hackathon selectedHack = hackathons.get(hackIndex);
                
                System.out.println("Result types: 1=WIN, 2=LOSE, 3=PARTICIPATED, 4=DISQUALIFIED");
                System.out.print("Enter result type (1-4): ");
                String resultChoice = readLineOrExit().trim();
                
                HackathonResult.Result resultType = HackathonResult.Result.PARTICIPATED;
                switch (resultChoice) {
                    case "1": resultType = HackathonResult.Result.WIN; break;
                    case "2": resultType = HackathonResult.Result.LOSE; break;
                    case "3": resultType = HackathonResult.Result.PARTICIPATED; break;
                    case "4": resultType = HackathonResult.Result.DISQUALIFIED; break;
                }
                
                System.out.print("Enter position (or 0 if not applicable): ");
                String posStr = readLineOrExit().trim();
                Integer position = null;
                try {
                    int pos = Integer.parseInt(posStr);
                    if (pos > 0) position = pos;
                } catch (NumberFormatException e) {
                    // Ignore
                }
                
                System.out.print("Enter project name (optional): ");
                String projectName = readLineOrExit().trim();
                if (projectName.isEmpty()) projectName = null;
                
                HackathonResult result = new HackathonResult();
                result.setId((long) (results.size() + 1));
                result.setUser(currentUser);
                result.setHackathon(selectedHack);
                result.setResult(resultType);
                result.setPosition(position);
                result.setProjectName(projectName);
                result.setPointsEarned(calculatePoints(resultType, position));
                result.setResultDate(LocalDateTime.now());
                results.add(result);
                
                System.out.println("Result added successfully!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection.");
        }
    }
    
    private static Integer calculatePoints(HackathonResult.Result result, Integer position) {
        switch (result) {
            case WIN:
                if (position != null && position == 1) return 100;
                if (position != null && position <= 3) return 75;
                return 50;
            case PARTICIPATED:
                return 25;
            case LOSE:
                return 10;
            case DISQUALIFIED:
                return 0;
            default:
                return 0;
        }
    }
    
    private static void viewProgress() {
        System.out.println("=== My Progress ===");
        
        List<HackathonResult> myResults = new ArrayList<>();
        for (HackathonResult result : results) {
            if (result.getUser().getId().equals(currentUser.getId())) {
                myResults.add(result);
            }
        }
        
        if (myResults.isEmpty()) {
            System.out.println("No results to show progress. Add some results first!");
            return;
        }
        
        int totalHackathons = myResults.size();
        int wins = 0;
        int totalPoints = 0;
        
        for (HackathonResult result : myResults) {
            if (result.getResult() == HackathonResult.Result.WIN) {
                wins++;
            }
            if (result.getPointsEarned() != null) {
                totalPoints += result.getPointsEarned();
            }
        }
        
        double winRate = totalHackathons > 0 ? (double) wins / totalHackathons * 100 : 0;
        
        System.out.println("Total Hackathons: " + totalHackathons);
        System.out.println("Wins: " + wins);
        System.out.println("Win Rate: " + String.format("%.1f%%", winRate));
        System.out.println("Total Points: " + totalPoints);
        System.out.println("Average Points per Hackathon: " + 
            (totalHackathons > 0 ? String.format("%.1f", (double) totalPoints / totalHackathons) : "0"));
        
        // Simple progress bar for win rate
        System.out.print("Win Rate Progress: [");
        int barLength = 20;
        int filledLength = (int) (winRate / 100 * barLength);
        for (int i = 0; i < barLength; i++) {
            if (i < filledLength) {
                System.out.print("█");
            } else {
                System.out.print("░");
            }
        }
        System.out.println("] " + String.format("%.1f%%", winRate));
    }
    
    // Creator-specific functionality
    private static void createHackathon() {
        if (!currentUser.isCreator()) {
            System.out.println("Access denied. Only creators can create hackathons.");
            return;
        }
        
        System.out.println("=== Create New Hackathon ===");
        System.out.print("Enter hackathon title: ");
    String title = readLineOrExit().trim();
        
        System.out.print("Enter description: ");
    String description = readLineOrExit().trim();
        
        System.out.print("Enter location (or 'Online'): ");
    String location = readLineOrExit().trim();
        
        System.out.print("Enter prize amount (e.g., 5000.00): ");
    String prizeStr = readLineOrExit().trim();
        
        System.out.print("Is this online? (y/n): ");
    boolean isOnline = readLineOrExit().trim().toLowerCase().startsWith("y");
        
        System.out.print("Is this student-only? (y/n): ");
    boolean isStudentOnly = readLineOrExit().trim().toLowerCase().startsWith("y");
        
        try {
            Hackathon newHackathon = new Hackathon();
            newHackathon.setId((long) (hackathons.size() + 1));
            newHackathon.setTitle(title);
            newHackathon.setDescription(description);
            newHackathon.setLocation(location);
            newHackathon.setPrizeAmount(new BigDecimal(prizeStr));
            newHackathon.setIsOnline(isOnline);
            newHackathon.setIsStudentOnly(isStudentOnly);
            newHackathon.setOrganizerName(currentUser.getName());
            newHackathon.setStartDate(LocalDateTime.now().plusDays(7)); // Default to 1 week from now
            newHackathon.setEndDate(LocalDateTime.now().plusDays(9)); // 2-day hackathon
            
            hackathons.add(newHackathon);
            System.out.println("Hackathon '" + title + "' created successfully!");
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid prize amount. Hackathon not created.");
        }
    }
    
    private static void manageMyHackathons() {
        if (!currentUser.isCreator()) {
            System.out.println("Access denied. Only creators can manage hackathons.");
            return;
        }
        
        System.out.println("=== My Hackathons ===");
        List<Hackathon> myHackathons = new ArrayList<>();
        
        for (Hackathon hackathon : hackathons) {
            if (hackathon.getOrganizerName() != null && 
                hackathon.getOrganizerName().equals(currentUser.getName())) {
                myHackathons.add(hackathon);
            }
        }
        
        if (myHackathons.isEmpty()) {
            System.out.println("You haven't created any hackathons yet.");
            return;
        }
        
        for (int i = 0; i < myHackathons.size(); i++) {
            Hackathon hackathon = myHackathons.get(i);
            System.out.println((i + 1) + ". " + hackathon.getTitle());
            System.out.println("   Description: " + hackathon.getDescription());
            System.out.println("   Prize: $" + hackathon.getPrizeAmount());
            System.out.println("   Location: " + hackathon.getLocation());
            System.out.println("   Start: " + hackathon.getStartDate().format(DATE_FORMATTER));
            System.out.println("   End: " + hackathon.getEndDate().format(DATE_FORMATTER));
            System.out.println();
        }
    }
    
    private static void viewParticipantResults() {
        if (!currentUser.isCreator()) {
            System.out.println("Access denied. Only creators can view participant results.");
            return;
        }
        
        System.out.println("=== Participant Results for My Hackathons ===");
        List<Hackathon> myHackathons = new ArrayList<>();
        
        for (Hackathon hackathon : hackathons) {
            if (hackathon.getOrganizerName() != null && 
                hackathon.getOrganizerName().equals(currentUser.getName())) {
                myHackathons.add(hackathon);
            }
        }
        
        if (myHackathons.isEmpty()) {
            System.out.println("You haven't created any hackathons yet.");
            return;
        }
        
        for (Hackathon hackathon : myHackathons) {
            System.out.println("=== " + hackathon.getTitle() + " ===");
            boolean hasResults = false;
            
            for (HackathonResult result : results) {
                if (result.getHackathon().getId().equals(hackathon.getId())) {
                    hasResults = true;
                    System.out.println("- " + result.getUser().getName() + 
                        " (" + result.getResult() + 
                        (result.getPosition() != null ? ", Position: " + result.getPosition() : "") +
                        ", Points: " + result.getPointsEarned() + ")");
                }
            }
            
            if (!hasResults) {
                System.out.println("No results submitted yet.");
            }
            System.out.println();
        }
    }
    
    private static void viewCreatorAnalytics() {
        if (!currentUser.isCreator()) {
            System.out.println("Access denied. Only creators can view analytics.");
            return;
        }
        
        System.out.println("=== Creator Analytics ===");
        
        // Count my hackathons
        int myHackathonCount = 0;
        int totalParticipants = 0;
        BigDecimal totalPrizePool = BigDecimal.ZERO;
        
        for (Hackathon hackathon : hackathons) {
            if (hackathon.getOrganizerName() != null && 
                hackathon.getOrganizerName().equals(currentUser.getName())) {
                myHackathonCount++;
                totalPrizePool = totalPrizePool.add(hackathon.getPrizeAmount());
                
                // Count participants for this hackathon
                for (HackathonResult result : results) {
                    if (result.getHackathon().getId().equals(hackathon.getId())) {
                        totalParticipants++;
                    }
                }
            }
        }
        
        System.out.println("Total Hackathons Created: " + myHackathonCount);
        System.out.println("Total Participants Across All Events: " + totalParticipants);
        System.out.println("Total Prize Pool Offered: $" + totalPrizePool);
        
        if (myHackathonCount > 0) {
            double avgParticipants = (double) totalParticipants / myHackathonCount;
            System.out.println("Average Participants per Hackathon: " + String.format("%.1f", avgParticipants));
        }
        
        System.out.println("\nImpact Summary:");
        System.out.println("- You've organized " + myHackathonCount + " hackathon(s)");
        System.out.println("- Engaged " + totalParticipants + " participant(s)");
        System.out.println("- Contributed $" + totalPrizePool + " to the community");
    }
}