package com.hackathonfinder;

import com.hackathonfinder.gui.LoginController;
import com.hackathonfinder.service.DatabaseService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main application class for Hackathon Finder
 * JavaFX application with database integration
 */
public class HackathonFinderApplication extends Application {
    
    private static final Logger logger = LoggerFactory.getLogger(HackathonFinderApplication.class);
    private static DatabaseService databaseService;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            // Initialize database
            databaseService = new DatabaseService();
            logger.info("Database initialized successfully");
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene scene = new Scene(loader.load(), 800, 600);
            
            // Get the controller and pass dependencies
            LoginController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            controller.setDatabaseService(databaseService);
            
            // Set up the primary stage
            primaryStage.setTitle("Hackathon Finder - Login");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();
            
            // Set close operation
            primaryStage.setOnCloseRequest(event -> {
                if (databaseService != null) {
                    databaseService.close();
                }
            });
            
            // The controller is already set up above, no need to get it again
            
        } catch (Exception e) {
            logger.error("Failed to start application", e);
            e.printStackTrace();
        }
    }

    public static DatabaseService getDatabaseService() {
        return databaseService;
    }
}