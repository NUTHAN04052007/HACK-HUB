package com.hackathonfinder.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.hackathonfinder.model.Hackathon;
import com.hackathonfinder.model.HackathonResult;
import com.hackathonfinder.model.User;
import com.hackathonfinder.model.UserHackathon;

/**
 * Enhanced database service that works with plain POJO models
 * Provides in-memory storage with full CRUD operations
 */
public class EnhancedDatabaseService {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    
    // In-memory storage
    private List<User> users = new ArrayList<>();
    private List<Hackathon> hackathons = new ArrayList<>();
    private List<UserHackathon> userHackathons = new ArrayList<>();
    private List<HackathonResult> hackathonResults = new ArrayList<>();
    
    // ID counters
    private long nextUserId = 1;
    private long nextHackathonId = 1;
    private long nextUserHackathonId = 1;
    private long nextResultId = 1;
    
    public EnhancedDatabaseService() {
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        // Create sample users
        User user1 = new User("alice_dev", "alice@example.com", "Alice Developer");
        user1.setId(nextUserId++);
        user1.setLastLogin(LocalDateTime.now().minusDays(1));
        users.add(user1);
        
        User user2 = new User("bob_coder", "bob@example.com", "Bob Coder");
        user2.setId(nextUserId++);
        user2.setLastLogin(LocalDateTime.now().minusDays(2));
        users.add(user2);
        
        User user3 = new User("charlie_hacker", "charlie@example.com", "Charlie Hacker");
        user3.setId(nextUserId++);
        users.add(user3);
        
        // Create comprehensive sample hackathons
        createSampleHackathons();
        
        // Create sample user hackathons (bookmarks)
        createSampleUserHackathons();
        
        // Create sample results
        createSampleResults();
    }
    
    private void createSampleHackathons() {
        // AI Innovation Challenge
        Hackathon hack1 = new Hackathon();
        hack1.setId(nextHackathonId++);
        hack1.setTitle("AI Innovation Challenge 2024");
        hack1.setDescription("Build innovative AI solutions for healthcare, education, and sustainability. Join top developers and data scientists from around the world.");
        hack1.setStartDate(LocalDateTime.now().plusDays(7));
        hack1.setEndDate(LocalDateTime.now().plusDays(9));
        hack1.setPrizeAmount(new BigDecimal("25000.00"));
        hack1.setLocation("San Francisco, CA");
        hack1.setOrganizerName("TechCorp Innovation Labs");
        hack1.setIsOnline(false);
        hack1.setIsStudentOnly(false);
        hack1.setMaxParticipants(500);
        hackathons.add(hack1);
        
        // Green Tech Hackathon
        Hackathon hack2 = new Hackathon();
        hack2.setId(nextHackathonId++);
        hack2.setTitle("Green Tech Hackathon");
        hack2.setDescription("Sustainable technology solutions for environmental challenges. Focus on renewable energy, waste reduction, and climate change.");
        hack2.setStartDate(LocalDateTime.now().plusDays(14));
        hack2.setEndDate(LocalDateTime.now().plusDays(16));
        hack2.setPrizeAmount(new BigDecimal("15000.00"));
        hack2.setLocation("Online");
        hack2.setOrganizerName("EcoTech Foundation");
        hack2.setIsOnline(true);
        hack2.setIsStudentOnly(true);
        hack2.setMaxParticipants(300);
        hackathons.add(hack2);
        
        // Blockchain Revolution
        Hackathon hack3 = new Hackathon();
        hack3.setId(nextHackathonId++);
        hack3.setTitle("Blockchain Revolution");
        hack3.setDescription("Next-generation blockchain applications for finance, supply chain, and digital identity.");
        hack3.setStartDate(LocalDateTime.now().minusDays(30));
        hack3.setEndDate(LocalDateTime.now().minusDays(28));
        hack3.setPrizeAmount(new BigDecimal("50000.00"));
        hack3.setLocation("New York, NY");
        hack3.setOrganizerName("CryptoInnovate");
        hack3.setIsOnline(false);
        hack3.setIsStudentOnly(false);
        hack3.setMaxParticipants(400);
        hackathons.add(hack3);
        
        // FinTech Challenge
        Hackathon hack4 = new Hackathon();
        hack4.setId(nextHackathonId++);
        hack4.setTitle("FinTech Innovation Challenge");
        hack4.setDescription("Revolutionize financial services with cutting-edge technology. Build solutions for payments, lending, and investment.");
        hack4.setStartDate(LocalDateTime.now().plusDays(21));
        hack4.setEndDate(LocalDateTime.now().plusDays(23));
        hack4.setPrizeAmount(new BigDecimal("30000.00"));
        hack4.setLocation("London, UK");
        hack4.setOrganizerName("FinTech Alliance");
        hack4.setIsOnline(false);
        hack4.setIsStudentOnly(false);
        hack4.setMaxParticipants(350);
        hackathons.add(hack4);
        
        // Student Innovation Hackathon
        Hackathon hack5 = new Hackathon();
        hack5.setId(nextHackathonId++);
        hack5.setTitle("Student Innovation Hackathon");
        hack5.setDescription("Exclusively for students! Build innovative solutions for campus life, education technology, and student services.");
        hack5.setStartDate(LocalDateTime.now().plusDays(35));
        hack5.setEndDate(LocalDateTime.now().plusDays(37));
        hack5.setPrizeAmount(new BigDecimal("10000.00"));
        hack5.setLocation("Online");
        hack5.setOrganizerName("University Tech Alliance");
        hack5.setIsOnline(true);
        hack5.setIsStudentOnly(true);
        hack5.setMaxParticipants(200);
        hackathons.add(hack5);
        
        // Healthcare Innovation
        Hackathon hack6 = new Hackathon();
        hack6.setId(nextHackathonId++);
        hack6.setTitle("Healthcare Innovation Hackathon");
        hack6.setDescription("Transform healthcare with technology. Focus on telemedicine, medical devices, and health data analytics.");
        hack6.setStartDate(LocalDateTime.now().plusDays(42));
        hack6.setEndDate(LocalDateTime.now().plusDays(44));
        hack6.setPrizeAmount(new BigDecimal("20000.00"));
        hack6.setLocation("Boston, MA");
        hack6.setOrganizerName("MedTech Innovators");
        hack6.setIsOnline(false);
        hack6.setIsStudentOnly(false);
        hack6.setMaxParticipants(300);
        hackathons.add(hack6);
    }
    
    private void createSampleUserHackathons() {
        // Alice has saved some hackathons
        UserHackathon uh1 = new UserHackathon();
        uh1.setId(nextUserHackathonId++);
        uh1.setUser(users.get(0)); // Alice
        uh1.setHackathon(hackathons.get(0)); // AI Innovation
        uh1.setStatus(UserHackathon.Status.SAVED);
        uh1.setSavedAt(LocalDateTime.now().minusDays(3));
        userHackathons.add(uh1);
        
        UserHackathon uh2 = new UserHackathon();
        uh2.setId(nextUserHackathonId++);
        uh2.setUser(users.get(0)); // Alice
        uh2.setHackathon(hackathons.get(1)); // Green Tech
        uh2.setStatus(UserHackathon.Status.REGISTERED);
        uh2.setRegisteredAt(LocalDateTime.now().minusDays(2));
        userHackathons.add(uh2);
        
        // Bob has different hackathons
        UserHackathon uh3 = new UserHackathon();
        uh3.setId(nextUserHackathonId++);
        uh3.setUser(users.get(1)); // Bob
        uh3.setHackathon(hackathons.get(2)); // Blockchain
        uh3.setStatus(UserHackathon.Status.ATTENDED);
        uh3.setAttendedAt(LocalDateTime.now().minusDays(25));
        userHackathons.add(uh3);
    }
    
    private void createSampleResults() {
        // Alice's results
        HackathonResult result1 = new HackathonResult();
        result1.setId(nextResultId++);
        result1.setUser(users.get(0)); // Alice
        result1.setHackathon(hackathons.get(2)); // Blockchain (past event)
        result1.setResult(HackathonResult.Result.WIN);
        result1.setPosition(2);
        result1.setPointsEarned(75);
        result1.setProjectName("DeFi Lending Platform");
        result1.setResultDate(LocalDateTime.now().minusDays(25));
        hackathonResults.add(result1);
        
        // Bob's results
        HackathonResult result2 = new HackathonResult();
        result2.setId(nextResultId++);
        result2.setUser(users.get(1)); // Bob
        result2.setHackathon(hackathons.get(2)); // Blockchain
        result2.setResult(HackathonResult.Result.PARTICIPATED);
        result2.setPosition(15);
        result2.setPointsEarned(25);
        result2.setProjectName("Supply Chain Tracker");
        result2.setResultDate(LocalDateTime.now().minusDays(25));
        hackathonResults.add(result2);
    }
    
    // User operations
    public User createUser(String username, String email, String name) {
        User user = new User(username, email, name);
        user.setId(nextUserId++);
        users.add(user);
        return user;
    }
    
    public User getUserByEmail(String email) {
        return users.stream()
                .filter(user -> email.equals(user.getEmail()))
                .findFirst()
                .orElse(null);
    }
    
    public User getUserById(Long id) {
        return users.stream()
                .filter(user -> id.equals(user.getId()))
                .findFirst()
                .orElse(null);
    }
    
    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }
    
    // Hackathon operations
    public List<Hackathon> getAllHackathons() {
        return new ArrayList<>(hackathons);
    }
    
    public Hackathon getHackathonById(Long id) {
        return hackathons.stream()
                .filter(hackathon -> id.equals(hackathon.getId()))
                .findFirst()
                .orElse(null);
    }
    
    public List<Hackathon> searchHackathons(String searchTerm, boolean onlineOnly, boolean studentOnly) {
        return hackathons.stream()
                .filter(hackathon -> {
                    // Search term filter
                    if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                        String term = searchTerm.toLowerCase();
                        return hackathon.getTitle().toLowerCase().contains(term) ||
                               hackathon.getDescription().toLowerCase().contains(term) ||
                               hackathon.getLocation().toLowerCase().contains(term) ||
                               hackathon.getOrganizerName().toLowerCase().contains(term);
                    }
                    return true;
                })
                .filter(hackathon -> !onlineOnly || hackathon.getIsOnline())
                .filter(hackathon -> !studentOnly || hackathon.getIsStudentOnly())
                .collect(Collectors.toList());
    }
    
    public List<Hackathon> getUpcomingHackathons() {
        LocalDateTime now = LocalDateTime.now();
        return hackathons.stream()
                .filter(hackathon -> hackathon.getStartDate().isAfter(now))
                .sorted((h1, h2) -> h1.getStartDate().compareTo(h2.getStartDate()))
                .collect(Collectors.toList());
    }
    
    public List<Hackathon> getPastHackathons() {
        LocalDateTime now = LocalDateTime.now();
        return hackathons.stream()
                .filter(hackathon -> hackathon.getEndDate().isBefore(now))
                .sorted((h1, h2) -> h2.getEndDate().compareTo(h1.getEndDate()))
                .collect(Collectors.toList());
    }
    
    // UserHackathon operations (Bookmark functionality)
    public UserHackathon saveHackathon(User user, Hackathon hackathon) {
        // Check if already saved
        UserHackathon existing = getUserHackathon(user.getId(), hackathon.getId());
        if (existing != null) {
            return existing; // Already saved
        }
        
        UserHackathon userHackathon = new UserHackathon();
        userHackathon.setId(nextUserHackathonId++);
        userHackathon.setUser(user);
        userHackathon.setHackathon(hackathon);
        userHackathon.setStatus(UserHackathon.Status.SAVED);
        userHackathon.setSavedAt(LocalDateTime.now());
        userHackathons.add(userHackathon);
        return userHackathon;
    }
    
    public UserHackathon registerForHackathon(User user, Hackathon hackathon) {
        UserHackathon userHackathon = getUserHackathon(user.getId(), hackathon.getId());
        if (userHackathon == null) {
            userHackathon = new UserHackathon();
            userHackathon.setId(nextUserHackathonId++);
            userHackathon.setUser(user);
            userHackathon.setHackathon(hackathon);
            userHackathons.add(userHackathon);
        }
        
        userHackathon.setStatus(UserHackathon.Status.REGISTERED);
        userHackathon.setRegisteredAt(LocalDateTime.now());
        return userHackathon;
    }
    
    public UserHackathon markAsAttended(User user, Hackathon hackathon) {
        UserHackathon userHackathon = getUserHackathon(user.getId(), hackathon.getId());
        if (userHackathon == null) {
            userHackathon = new UserHackathon();
            userHackathon.setId(nextUserHackathonId++);
            userHackathon.setUser(user);
            userHackathon.setHackathon(hackathon);
            userHackathons.add(userHackathon);
        }
        
        userHackathon.setStatus(UserHackathon.Status.ATTENDED);
        userHackathon.setAttendedAt(LocalDateTime.now());
        return userHackathon;
    }
    
    public void removeUserHackathon(User user, Hackathon hackathon) {
        userHackathons.removeIf(uh -> 
            user.getId().equals(uh.getUser().getId()) && 
            hackathon.getId().equals(uh.getHackathon().getId()));
    }
    
    public UserHackathon getUserHackathon(Long userId, Long hackathonId) {
        return userHackathons.stream()
                .filter(uh -> userId.equals(uh.getUser().getId()) && 
                             hackathonId.equals(uh.getHackathon().getId()))
                .findFirst()
                .orElse(null);
    }
    
    public List<UserHackathon> getUserHackathons(Long userId, UserHackathon.Status status) {
        return userHackathons.stream()
                .filter(uh -> userId.equals(uh.getUser().getId()))
                .filter(uh -> status == null || status.equals(uh.getStatus()))
                .sorted((uh1, uh2) -> {
                    LocalDateTime date1 = getRelevantDate(uh1);
                    LocalDateTime date2 = getRelevantDate(uh2);
                    return date2.compareTo(date1); // Most recent first
                })
                .collect(Collectors.toList());
    }
    
    private LocalDateTime getRelevantDate(UserHackathon uh) {
        switch (uh.getStatus()) {
            case SAVED:
                return uh.getSavedAt();
            case REGISTERED:
                return uh.getRegisteredAt();
            case ATTENDED:
                return uh.getAttendedAt();
            default:
                return LocalDateTime.MIN;
        }
    }
    
    // HackathonResult operations
    public HackathonResult addResult(User user, Hackathon hackathon, HackathonResult.Result result, 
                                   Integer position, String projectName) {
        HackathonResult hackathonResult = new HackathonResult();
        hackathonResult.setId(nextResultId++);
        hackathonResult.setUser(user);
        hackathonResult.setHackathon(hackathon);
        hackathonResult.setResult(result);
        hackathonResult.setPosition(position);
        hackathonResult.setProjectName(projectName);
        hackathonResult.setPointsEarned(calculatePoints(result, position));
        hackathonResult.setResultDate(LocalDateTime.now());
        hackathonResults.add(hackathonResult);
        return hackathonResult;
    }
    
    public List<HackathonResult> getUserResults(Long userId) {
        return hackathonResults.stream()
                .filter(result -> userId.equals(result.getUser().getId()))
                .sorted((r1, r2) -> r2.getResultDate().compareTo(r1.getResultDate()))
                .collect(Collectors.toList());
    }
    
    public HackathonResult getResult(Long userId, Long hackathonId) {
        return hackathonResults.stream()
                .filter(result -> userId.equals(result.getUser().getId()) && 
                                hackathonId.equals(result.getHackathon().getId()))
                .findFirst()
                .orElse(null);
    }
    
    private Integer calculatePoints(HackathonResult.Result result, Integer position) {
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
    
    // Statistics and analytics
    public int getTotalHackathonsCount() {
        return hackathons.size();
    }
    
    public int getUserParticipationCount(Long userId) {
        return (int) hackathonResults.stream()
                .filter(result -> userId.equals(result.getUser().getId()))
                .count();
    }
    
    public int getUserWinCount(Long userId) {
        return (int) hackathonResults.stream()
                .filter(result -> userId.equals(result.getUser().getId()))
                .filter(result -> result.getResult() == HackathonResult.Result.WIN)
                .count();
    }
    
    public int getUserTotalPoints(Long userId) {
        return hackathonResults.stream()
                .filter(result -> userId.equals(result.getUser().getId()))
                .mapToInt(result -> result.getPointsEarned() != null ? result.getPointsEarned() : 0)
                .sum();
    }
    
    public double getUserWinRate(Long userId) {
        List<HackathonResult> userResults = getUserResults(userId);
        if (userResults.isEmpty()) return 0.0;
        
        long wins = userResults.stream()
                .filter(result -> result.getResult() == HackathonResult.Result.WIN)
                .count();
        
        return (double) wins / userResults.size() * 100;
    }
}