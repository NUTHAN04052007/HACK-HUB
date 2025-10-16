package com.hackathonfinder.gui;

import com.hackathonfinder.model.User;
import com.hackathonfinder.service.DatabaseService;
import com.hackathonfinder.service.GoogleAuthService;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the login screen
 */
public class LoginController implements Initializable {
    
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private Button loginButton;
    @FXML private Button googleLoginButton;
    @FXML private Label statusLabel;
    
    private Stage primaryStage;
    private GoogleAuthService authService;
    private DatabaseService databaseService;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        statusLabel.setText("");
        
        // Add input validation
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateLoginButtonState();
        });
        
        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateLoginButtonState();
        });
        
        updateLoginButtonState();
    }
    
    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }
    
    public void setDatabaseService(DatabaseService databaseService) {
        this.databaseService = databaseService;
        this.authService = new GoogleAuthService(databaseService);
    }
    
    @FXML
    private void handleLogin() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        
        if (name.isEmpty() || email.isEmpty()) {
            showStatus("Please enter both name and email", true);
            return;
        }
        
        if (!isValidEmail(email)) {
            showStatus("Please enter a valid email address", true);
            return;
        }
        
        // Disable buttons during authentication
        setButtonsDisabled(true);
        showStatus("Authenticating...", false);
        
        // Authenticate in background thread
        Task<User> authTask = new Task<User>() {
            @Override
            protected User call() throws Exception {
                return authService.authenticateWithCredentials(name, email);
            }
            
            @Override
            protected void succeeded() {
                Platform.runLater(() -> {
                    User user = getValue();
                    if (user != null) {
                        showStatus("Login successful! Welcome, " + user.getName(), false);
                        openMainDashboard(user);
                    } else {
                        showStatus("Authentication failed. Please try again.", true);
                        setButtonsDisabled(false);
                    }
                });
            }
            
            @Override
            protected void failed() {
                Platform.runLater(() -> {
                    showStatus("Authentication failed: " + getException().getMessage(), true);
                    setButtonsDisabled(false);
                });
            }
        };
        
        new Thread(authTask).start();
    }
    
    @FXML
    private void handleGoogleLogin() {
        setButtonsDisabled(true);
        showStatus("Opening Google authentication...", false);
        
        // Google OAuth in background thread
        Task<User> googleAuthTask = new Task<User>() {
            @Override
            protected User call() throws Exception {
                return authService.authenticateUser().get();
            }
            
            @Override
            protected void succeeded() {
                Platform.runLater(() -> {
                    User user = getValue();
                    if (user != null) {
                        showStatus("Google login successful! Welcome, " + user.getName(), false);
                        openMainDashboard(user);
                    } else {
                        showStatus("Google authentication failed. Please try again.", true);
                        setButtonsDisabled(false);
                    }
                });
            }
            
            @Override
            protected void failed() {
                Platform.runLater(() -> {
                    showStatus("Google authentication failed: " + getException().getMessage(), true);
                    setButtonsDisabled(false);
                });
            }
        };
        
        new Thread(googleAuthTask).start();
    }
    
    private void openMainDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Scene dashboardScene = new Scene(loader.load(), 1200, 800);
            
            // Get the dashboard controller and set the services
            DashboardController dashboardController = loader.getController();
            dashboardController.setServices(authService, databaseService);
            
            // Update the primary stage
            primaryStage.setTitle("Hackathon Finder - Dashboard");
            primaryStage.setScene(dashboardScene);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
            
            logger.info("Dashboard opened for user: {}", user.getEmail());
            
        } catch (IOException e) {
            logger.error("Failed to load dashboard", e);
            showStatus("Failed to load dashboard. Please try again.", true);
            setButtonsDisabled(false);
        }
    }
    
    private void updateLoginButtonState() {
        boolean isValid = !nameField.getText().trim().isEmpty() && 
                         !emailField.getText().trim().isEmpty() &&
                         isValidEmail(emailField.getText().trim());
        loginButton.setDisable(!isValid);
    }
    
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
    
    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        if (isError) {
            statusLabel.setStyle("-fx-text-fill: #e74c3c;");
        } else {
            statusLabel.setStyle("-fx-text-fill: #27ae60;");
        }
    }
    
    private void setButtonsDisabled(boolean disabled) {
        loginButton.setDisable(disabled);
        googleLoginButton.setDisable(disabled);
        nameField.setDisable(disabled);
        emailField.setDisable(disabled);
    }
}