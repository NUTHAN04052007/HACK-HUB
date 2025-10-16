package com.hackathonfinder.service;

import com.hackathonfinder.model.Hackathon;
import com.hackathonfinder.model.User;
import com.hackathonfinder.model.UserHackathon;
// Console-compatible notification service - JavaFX dependencies removed

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service for managing hackathon notifications and reminders
 */
public class NotificationService {
    
    private final ScheduledExecutorService scheduler;
    private final EnhancedDatabaseService databaseService;
    private final Map<String, Timer> activeReminders;
    private final List<NotificationListener> listeners;
    
    public interface NotificationListener {
        void onNotificationReceived(Notification notification);
    }
    
    public static class Notification {
        private final String id;
        private final String title;
        private final String message;
        private final NotificationType type;
        private final LocalDateTime timestamp;
        private final Hackathon hackathon;
        
        public enum NotificationType {
            REMINDER_7_DAYS,
            REMINDER_3_DAYS,
            REMINDER_1_DAY,
            REMINDER_1_HOUR,
            DEADLINE_APPROACHING,
            NEW_HACKATHON,
            REGISTRATION_CONFIRMED,
            RESULT_AVAILABLE
        }
        
        public Notification(String title, String message, NotificationType type, Hackathon hackathon) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
            this.message = message;
            this.type = type;
            this.timestamp = LocalDateTime.now();
            this.hackathon = hackathon;
        }
        
        // Getters
        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getMessage() { return message; }
        public NotificationType getType() { return type; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public Hackathon getHackathon() { return hackathon; }
    }
    
    public NotificationService(EnhancedDatabaseService databaseService) {
        this.databaseService = databaseService;
        this.scheduler = Executors.newScheduledThreadPool(2);
        this.activeReminders = new HashMap<>();
        this.listeners = new ArrayList<>();
        
        // Start the notification checker
        startNotificationChecker();
    }
    
    public void addNotificationListener(NotificationListener listener) {
        listeners.add(listener);
    }
    
    public void removeNotificationListener(NotificationListener listener) {
        listeners.remove(listener);
    }
    
    private void notifyListeners(Notification notification) {
        for (NotificationListener listener : listeners) {
            try {
                listener.onNotificationReceived(notification);
            } catch (Exception e) {
                System.err.println("Error notifying listener: " + e.getMessage());
            }
        }
    }
    
    /**
     * Start the background notification checker
     */
    private void startNotificationChecker() {
        scheduler.scheduleAtFixedRate(this::checkForNotifications, 0, 1, TimeUnit.HOURS);
    }
    
    /**
     * Check for notifications that need to be sent
     */
    private void checkForNotifications() {
        try {
            List<User> allUsers = databaseService.getAllUsers();
            
            for (User user : allUsers) {
                checkUserNotifications(user);
            }
        } catch (Exception e) {
            System.err.println("Error checking notifications: " + e.getMessage());
        }
    }
    
    /**
     * Check notifications for a specific user
     */
    private void checkUserNotifications(User user) {
        List<UserHackathon> userHackathons = databaseService.getUserHackathons(user.getId(), null);

        for (UserHackathon userHackathon : userHackathons) {
            UserHackathon.Status status = userHackathon.getStatus();
            if (status == UserHackathon.Status.REGISTERED || status == UserHackathon.Status.SAVED) {
                Hackathon hackathon = userHackathon.getHackathon();
                if (hackathon != null) {
                    checkHackathonReminders(user, hackathon);
                }
            }
        }
    }
    
    /**
     * Check and send reminders for a specific hackathon
     */
    private void checkHackathonReminders(User user, Hackathon hackathon) {
        LocalDate now = LocalDate.now();
        LocalDate hackathonDate = hackathon.getStartDate().toLocalDate();
        long daysUntil = ChronoUnit.DAYS.between(now, hackathonDate);
        
        // Send reminders at specific intervals
        if (daysUntil == 7) {
            sendReminder(user, hackathon, Notification.NotificationType.REMINDER_7_DAYS);
        } else if (daysUntil == 3) {
            sendReminder(user, hackathon, Notification.NotificationType.REMINDER_3_DAYS);
        } else if (daysUntil == 1) {
            sendReminder(user, hackathon, Notification.NotificationType.REMINDER_1_DAY);
        } else if (daysUntil == 0) {
            // Check if it's within 1 hour of start time
            LocalDateTime hackathonDateTime = hackathonDate.atTime(9, 0); // Assume 9 AM start
            LocalDateTime now_time = LocalDateTime.now();
            long hoursUntil = ChronoUnit.HOURS.between(now_time, hackathonDateTime);
            
            if (hoursUntil <= 1 && hoursUntil >= 0) {
                sendReminder(user, hackathon, Notification.NotificationType.REMINDER_1_HOUR);
            }
        }
        
        // Check for registration deadline approaching
        if (hackathon.getRegistrationDeadline() != null) {
            long daysUntilDeadline = ChronoUnit.DAYS.between(now, hackathon.getRegistrationDeadline());
            if (daysUntilDeadline <= 2 && daysUntilDeadline >= 0) {
                sendDeadlineReminder(user, hackathon);
            }
        }
    }
    
    /**
     * Send a reminder notification
     */
    private void sendReminder(User user, Hackathon hackathon, Notification.NotificationType type) {
        String title = "";
        String message = "";
        
        switch (type) {
            case REMINDER_7_DAYS:
                title = "Hackathon Reminder - 1 Week";
                message = String.format("Don't forget! %s starts in 7 days (%s)", 
                    hackathon.getTitle(), 
                    hackathon.getStartDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
                break;
            case REMINDER_3_DAYS:
                title = "Hackathon Reminder - 3 Days";
                message = String.format("Get ready! %s starts in 3 days (%s)", 
                    hackathon.getTitle(), 
                    hackathon.getStartDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
                break;
            case REMINDER_1_DAY:
                title = "Hackathon Reminder - Tomorrow";
                message = String.format("Tomorrow is the big day! %s starts tomorrow (%s)", 
                    hackathon.getTitle(), 
                    hackathon.getStartDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
                break;
            case REMINDER_1_HOUR:
                title = "Hackathon Starting Soon!";
                message = String.format("%s is starting in less than an hour! Get ready to code!", 
                    hackathon.getTitle());
                break;
        }
        
        Notification notification = new Notification(title, message, type, hackathon);
        
        // Show notification to user
        showNotificationDialog(notification);
        
        // Notify listeners
        notifyListeners(notification);
    }
    
    /**
     * Send a deadline reminder notification
     */
    private void sendDeadlineReminder(User user, Hackathon hackathon) {
        String title = "Registration Deadline Approaching";
        String message = String.format("Registration for %s closes on %s. Register now!", 
            hackathon.getTitle(), 
            hackathon.getRegistrationDeadline().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        
        Notification notification = new Notification(title, message, 
            Notification.NotificationType.DEADLINE_APPROACHING, hackathon);
        
        showNotificationDialog(notification);
        
        notifyListeners(notification);
    }
    
    /**
     * Send notification for new hackathon
     */
    public void notifyNewHackathon(Hackathon hackathon) {
        String title = "New Hackathon Available!";
        String message = String.format("Check out the new hackathon: %s\nStarts: %s", 
            hackathon.getTitle(), 
            hackathon.getStartDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        
        Notification notification = new Notification(title, message, 
            Notification.NotificationType.NEW_HACKATHON, hackathon);
        
        showNotificationDialog(notification);
        
        notifyListeners(notification);
    }
    
    /**
     * Send registration confirmation notification
     */
    public void notifyRegistrationConfirmed(User user, Hackathon hackathon) {
        String title = "Registration Confirmed!";
        String message = String.format("You're registered for %s!\nDate: %s\nLocation: %s", 
            hackathon.getTitle(), 
            hackathon.getStartDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
            hackathon.isOnline() ? "Online" : hackathon.getLocation());
        
        Notification notification = new Notification(title, message, 
            Notification.NotificationType.REGISTRATION_CONFIRMED, hackathon);
        
        showNotificationDialog(notification);
        
        notifyListeners(notification);
    }
    
    /**
     * Show notification to user (console version)
     */
    private void showNotificationDialog(Notification notification) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("🔔 HACKHUB NOTIFICATION");
        System.out.println("=".repeat(50));
        System.out.println("📋 " + notification.getTitle());
        System.out.println("💬 " + notification.getMessage());
        System.out.println("⏰ " + notification.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        if (notification.getHackathon() != null) {
            System.out.println("🏆 Hackathon: " + notification.getHackathon().getTitle());
        }
        
        // Add action options for certain notification types
        if (notification.getType() == Notification.NotificationType.NEW_HACKATHON ||
            notification.getType() == Notification.NotificationType.DEADLINE_APPROACHING) {
            System.out.println("\n📌 Actions available:");
            System.out.println("   - View hackathon details in the main menu");
            System.out.println("   - Register for this hackathon");
        }
        
        System.out.println("=".repeat(50) + "\n");
    }
    
    /**
     * Schedule a custom reminder for a hackathon
     */
    public void scheduleCustomReminder(User user, Hackathon hackathon, LocalDateTime reminderTime, String customMessage) {
        String reminderId = user.getId() + "_" + hackathon.getId() + "_" + reminderTime.toString();
        
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                String title = "Custom Reminder";
                String message = customMessage != null ? customMessage : 
                    String.format("Reminder: %s is coming up!", hackathon.getTitle());
                
                Notification notification = new Notification(title, message, 
                    Notification.NotificationType.REMINDER_1_DAY, hackathon);
                
                showNotificationDialog(notification);
                
                notifyListeners(notification);
                activeReminders.remove(reminderId);
            }
        }, java.sql.Timestamp.valueOf(reminderTime));
        
        activeReminders.put(reminderId, timer);
    }
    
    /**
     * Cancel a scheduled reminder
     */
    public void cancelReminder(String reminderId) {
        Timer timer = activeReminders.get(reminderId);
        if (timer != null) {
            timer.cancel();
            activeReminders.remove(reminderId);
        }
    }
    
    /**
     * Get notification preferences for a user
     */
    public NotificationPreferences getUserNotificationPreferences(String userId) {
        // TODO: Implement user notification preferences storage
        return new NotificationPreferences();
    }
    
    /**
     * Update notification preferences for a user
     */
    public void updateUserNotificationPreferences(String userId, NotificationPreferences preferences) {
        // TODO: Implement user notification preferences storage
    }
    
    /**
     * Shutdown the notification service
     */
    public void shutdown() {
        scheduler.shutdown();
        for (Timer timer : activeReminders.values()) {
            timer.cancel();
        }
        activeReminders.clear();
    }
    
    /**
     * Notification preferences class
     */
    public static class NotificationPreferences {
        private boolean enableReminders = true;
        private boolean enableDeadlineAlerts = true;
        private boolean enableNewHackathonAlerts = true;
        private boolean enableEmailNotifications = false;
        private int reminderDaysBefore = 7;
        
        // Getters and setters
        public boolean isEnableReminders() { return enableReminders; }
        public void setEnableReminders(boolean enableReminders) { this.enableReminders = enableReminders; }
        
        public boolean isEnableDeadlineAlerts() { return enableDeadlineAlerts; }
        public void setEnableDeadlineAlerts(boolean enableDeadlineAlerts) { this.enableDeadlineAlerts = enableDeadlineAlerts; }
        
        public boolean isEnableNewHackathonAlerts() { return enableNewHackathonAlerts; }
        public void setEnableNewHackathonAlerts(boolean enableNewHackathonAlerts) { this.enableNewHackathonAlerts = enableNewHackathonAlerts; }
        
        public boolean isEnableEmailNotifications() { return enableEmailNotifications; }
        public void setEnableEmailNotifications(boolean enableEmailNotifications) { this.enableEmailNotifications = enableEmailNotifications; }
        
        public int getReminderDaysBefore() { return reminderDaysBefore; }
        public void setReminderDaysBefore(int reminderDaysBefore) { this.reminderDaysBefore = reminderDaysBefore; }
    }
}