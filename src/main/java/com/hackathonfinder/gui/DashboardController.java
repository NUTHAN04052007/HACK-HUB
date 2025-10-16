package com.hackathonfinder.gui;

import com.hackathonfinder.model.Hackathon;
import com.hackathonfinder.model.HackathonResult;
import com.hackathonfinder.model.User;
import com.hackathonfinder.model.UserHackathon;
import com.hackathonfinder.service.DatabaseService;
import com.hackathonfinder.service.EnhancedDatabaseService;
import com.hackathonfinder.service.GoogleAuthService;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class DashboardController implements Initializable {
    
    @FXML private Label userLabel;
    @FXML private Button logoutButton;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private CheckBox onlineFilterCheckBox;
    @FXML private CheckBox studentFilterCheckBox;
    @FXML private Button clearFiltersButton;
    @FXML private TabPane mainTabPane;
    @FXML private VBox hackathonListContainer;
    @FXML private Label resultsCountLabel;
    @FXML private TabPane myHackathonsTabPane;
    @FXML private VBox savedHackathonsContainer;
    @FXML private VBox registeredHackathonsContainer;
    @FXML private VBox attendedHackathonsContainer;
    @FXML private VBox progressContainer;
    @FXML private Label totalHackathonsLabel;
    @FXML private Label winsLabel;
    @FXML private Label lossesLabel;
    @FXML private Label winRateLabel;
    @FXML private HBox chartsContainer;
    @FXML private Button addResultButton;
    
    private GoogleAuthService authService;
    private DatabaseService databaseService;
    private EnhancedDatabaseService enhancedDatabaseService;
    private User currentUser;
    private List<Hackathon> allHackathons;
    private List<Hackathon> filteredHackathons;
    
    public void setServices(GoogleAuthService authService, DatabaseService databaseService) {
        this.authService = authService;
        this.databaseService = databaseService;
        this.enhancedDatabaseService = new EnhancedDatabaseService();
        
        if (authService != null && authService.getCurrentUser() != null) {
            this.currentUser = authService.getCurrentUser();
            userLabel.setText("Welcome, " + currentUser.getName() + "!");
            loadData();
        }
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Set up search functionality
        searchField.setOnAction(e -> handleSearch());
        
        // Load initial data when services are set
    }
    
    private void loadData() {
        Task<Void> loadTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                // Load hackathons
                allHackathons = databaseService.searchHackathons("", false, false);
                filteredHackathons = allHackathons;
                
                Platform.runLater(() -> {
                    displayHackathons(filteredHackathons);
                    loadMyHackathons();
                    loadProgressData();
                });
                
                return null;
            }
        };
        
        new Thread(loadTask).start();
    }
    
    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().trim();
        boolean onlineOnly = onlineFilterCheckBox.isSelected();
        boolean studentOnly = studentFilterCheckBox.isSelected();
        
        Task<List<Hackathon>> searchTask = new Task<List<Hackathon>>() {
            @Override
            protected List<Hackathon> call() throws Exception {
                return databaseService.searchHackathons(searchText, onlineOnly, studentOnly);
            }
        };
        
        searchTask.setOnSucceeded(e -> {
            filteredHackathons = searchTask.getValue();
            displayHackathons(filteredHackathons);
        });
        
        new Thread(searchTask).start();
    }
    
    @FXML
    private void handleFilterChange() {
        handleSearch(); // Re-run search with new filters
    }
    
    @FXML
    private void handleClearFilters() {
        searchField.clear();
        onlineFilterCheckBox.setSelected(false);
        studentFilterCheckBox.setSelected(false);
        filteredHackathons = allHackathons;
        displayHackathons(filteredHackathons);
    }
    
    private void displayHackathons(List<Hackathon> hackathons) {
        hackathonListContainer.getChildren().clear();
        resultsCountLabel.setText(hackathons.size() + " hackathons found");
        
        for (Hackathon hackathon : hackathons) {
            VBox hackathonCard = createHackathonCard(hackathon, true);
            hackathonListContainer.getChildren().add(hackathonCard);
        }
    }
    
    private VBox createHackathonCard(Hackathon hackathon, boolean showActions) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 15;");
        
        // Title
        Label titleLabel = new Label(hackathon.getTitle());
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        // Description
        Label descLabel = new Label(hackathon.getDescription());
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-text-fill: #34495e;");
        
        // Details
        HBox detailsBox = new HBox(20);
        Label dateLabel = new Label("📅 " + hackathon.getStartDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        Label locationLabel = new Label(hackathon.isOnline() ? "🌐 Online" : "📍 " + hackathon.getLocation());
        Label typeLabel = new Label(hackathon.isStudentOnly() ? "🎓 Students Only" : "👥 Open to All");
        
        detailsBox.getChildren().addAll(dateLabel, locationLabel, typeLabel);
        
        card.getChildren().addAll(titleLabel, descLabel, detailsBox);
        
        if (showActions) {
            HBox actionsBox = new HBox(10);
            
            Button saveButton = new Button("💾 Save");
            saveButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 5;");
            saveButton.setOnAction(e -> saveHackathon(hackathon));
            
            Button registerButton = new Button("✅ Register");
            registerButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-background-radius: 5;");
            registerButton.setOnAction(e -> registerForHackathon(hackathon));
            
            actionsBox.getChildren().addAll(saveButton, registerButton);
            card.getChildren().add(actionsBox);
        }
        
        return card;
    }
    
    private void saveHackathon(Hackathon hackathon) {
        Task<Void> saveTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                databaseService.saveUserHackathon(currentUser.getId(), hackathon.getId(), "SAVED");
                return null;
            }
        };
        
        saveTask.setOnSucceeded(e -> {
            showAlert("Success", "Hackathon saved successfully!", Alert.AlertType.INFORMATION);
            loadMyHackathons();
        });
        
        saveTask.setOnFailed(e -> {
            showAlert("Error", "Failed to save hackathon: " + saveTask.getException().getMessage(), Alert.AlertType.ERROR);
        });
        
        new Thread(saveTask).start();
    }
    
    private void registerForHackathon(Hackathon hackathon) {
        Task<Void> registerTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                databaseService.saveUserHackathon(currentUser.getId(), hackathon.getId(), "REGISTERED");
                return null;
            }
        };
        
        registerTask.setOnSucceeded(e -> {
            showAlert("Success", "Registered for hackathon successfully!", Alert.AlertType.INFORMATION);
            loadMyHackathons();
        });
        
        registerTask.setOnFailed(e -> {
            showAlert("Error", "Failed to register for hackathon: " + registerTask.getException().getMessage(), Alert.AlertType.ERROR);
        });
        
        new Thread(registerTask).start();
    }
    
    private void loadMyHackathons() {
        Task<Void> loadTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                List<UserHackathon> savedHackathons = databaseService.getUserHackathons(currentUser.getId(), "SAVED");
                List<UserHackathon> registeredHackathons = databaseService.getUserHackathons(currentUser.getId(), "REGISTERED");
                List<UserHackathon> attendedHackathons = databaseService.getUserHackathons(currentUser.getId(), "ATTENDED");
                
                Platform.runLater(() -> {
                    displayUserHackathons(savedHackathonsContainer, savedHackathons);
                    displayUserHackathons(registeredHackathonsContainer, registeredHackathons);
                    displayUserHackathons(attendedHackathonsContainer, attendedHackathons);
                });
                
                return null;
            }
        };
        
        new Thread(loadTask).start();
    }
    
    private void displayUserHackathons(VBox container, List<UserHackathon> userHackathons) {
        container.getChildren().clear();
        
        if (userHackathons.isEmpty()) {
            Label emptyLabel = new Label("No hackathons found");
            emptyLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic;");
            container.getChildren().add(emptyLabel);
            return;
        }
        
        for (UserHackathon userHackathon : userHackathons) {
            try {
                Hackathon hackathon = databaseService.getHackathonById(userHackathon.getHackathonId());
                if (hackathon != null) {
                    VBox card = createHackathonCard(hackathon, false);
                    
                    // Add status and actions
                    HBox statusBox = new HBox(10);
                    Label statusLabel = new Label("Status: " + userHackathon.getStatus());
                    statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    
                    if ("REGISTERED".equals(userHackathon.getStatus())) {
                        Button attendedButton = new Button("Mark as Attended");
                        attendedButton.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-background-radius: 5;");
                        attendedButton.setOnAction(e -> markAsAttended(userHackathon));
                        statusBox.getChildren().addAll(statusLabel, attendedButton);
                    } else {
                        statusBox.getChildren().add(statusLabel);
                    }
                    
                    card.getChildren().add(statusBox);
                    container.getChildren().add(card);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void markAsAttended(UserHackathon userHackathon) {
        Task<Void> updateTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                databaseService.updateUserHackathonStatus(userHackathon.getId(), "ATTENDED");
                return null;
            }
        };
        
        updateTask.setOnSucceeded(e -> {
            showAlert("Success", "Marked as attended!", Alert.AlertType.INFORMATION);
            loadMyHackathons();
            loadProgressData();
        });
        
        new Thread(updateTask).start();
    }
    
    private void loadProgressData() {
        Task<Void> loadTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                List<HackathonResult> results = databaseService.getUserResults(currentUser.getId());
                
                Platform.runLater(() -> {
                    updateProgressStats(results);
                    createCharts(results);
                });
                
                return null;
            }
        };
        
        new Thread(loadTask).start();
    }
    
    private void updateProgressStats(List<HackathonResult> results) {
        int totalHackathons = results.size();
        long wins = results.stream().filter(r -> r.getResult() == HackathonResult.Result.WIN).count();
        long losses = results.stream().filter(r -> r.getResult() == HackathonResult.Result.LOSE).count();
        double winRate = totalHackathons > 0 ? (double) wins / totalHackathons * 100 : 0;
        
        totalHackathonsLabel.setText(String.valueOf(totalHackathons));
        winsLabel.setText(String.valueOf(wins));
        lossesLabel.setText(String.valueOf(losses));
        winRateLabel.setText(String.format("%.1f%%", winRate));
    }
    
    private void createCharts(List<HackathonResult> results) {
        chartsContainer.getChildren().clear();
        
        if (results.isEmpty()) {
            Label noDataLabel = new Label("No hackathon results to display. Add some results to see your progress!");
            noDataLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-style: italic; -fx-font-size: 14px;");
            chartsContainer.getChildren().add(noDataLabel);
            return;
        }
        
        // Create Pie Chart for Win/Lose ratio
        PieChart pieChart = createWinLosePieChart(results);
        
        // Create Bar Chart for hackathons over time
        BarChart<String, Number> barChart = createTimelineBarChart(results);
        
        VBox pieChartContainer = new VBox(5);
        pieChartContainer.getChildren().addAll(
            new Label("Win/Lose Ratio"),
            pieChart
        );
        
        VBox barChartContainer = new VBox(5);
        barChartContainer.getChildren().addAll(
            new Label("Hackathons Over Time"),
            barChart
        );
        
        chartsContainer.getChildren().addAll(pieChartContainer, barChartContainer);
    }
    
    private PieChart createWinLosePieChart(List<HackathonResult> results) {
        long wins = results.stream().filter(r -> r.getResult() == HackathonResult.Result.WIN).count();
        long losses = results.stream().filter(r -> r.getResult() == HackathonResult.Result.LOSE).count();
        
        PieChart pieChart = new PieChart();
        pieChart.getData().addAll(
            new PieChart.Data("Wins (" + wins + ")", wins),
            new PieChart.Data("Losses (" + losses + ")", losses)
        );
        
        pieChart.setPrefSize(300, 250);
        pieChart.setLegendVisible(true);
        
        return pieChart;
    }
    
    private BarChart<String, Number> createTimelineBarChart(List<HackathonResult> results) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Month");
        yAxis.setLabel("Hackathons");
        
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Hackathons Attended Over Time");
        barChart.setPrefSize(400, 250);
        
        // Group results by month
        Map<String, Long> monthlyData = results.stream()
            .collect(Collectors.groupingBy(
                result -> result.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                Collectors.counting()
            ));
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Hackathons");
        
        monthlyData.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue())));
        
        barChart.getData().add(series);
        
        return barChart;
    }
    
    @FXML
    private void handleAddResult() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/add_result.fxml"));
            Parent root = loader.load();
            
            AddResultController controller = loader.getController();
            controller.setServices(databaseService, currentUser);
            controller.setOnResultAdded(() -> loadProgressData());
            
            Stage stage = new Stage();
            stage.setTitle("Add Hackathon Result");
            stage.setScene(new Scene(root));
            stage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to open add result dialog: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleLogout() {
        authService.logout();
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();
            
            LoginController controller = loader.getController();
            controller.setPrimaryStage((Stage) logoutButton.getScene().getWindow());
            controller.setDatabaseService(databaseService);
            
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Hackathon Finder - Login");
            
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to return to login: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void showAlert(String title, String message, Alert.AlertType type) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}