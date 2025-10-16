package com.hackathonfinder.gui;

import com.hackathonfinder.model.HackathonResult;
import com.hackathonfinder.model.User;
import com.hackathonfinder.service.EnhancedDatabaseService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ProgressViewerController implements Initializable {
    
    @FXML private Label userNameLabel;
    @FXML private Label totalHackathonsLabel;
    @FXML private Label totalWinsLabel;
    @FXML private Label totalPointsLabel;
    @FXML private Label winRateLabel;
    @FXML private ProgressBar winRateProgressBar;
    @FXML private VBox chartsContainer;
    @FXML private HBox topChartsContainer;
    @FXML private VBox bottomChartsContainer;
    
    private EnhancedDatabaseService databaseService;
    private User currentUser;
    
    public void setServices(EnhancedDatabaseService databaseService, User currentUser) {
        this.databaseService = databaseService;
        this.currentUser = currentUser;
        loadProgressData();
    }
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize UI components
        setupProgressBar();
    }
    
    private void setupProgressBar() {
        winRateProgressBar.setProgress(0);
        winRateProgressBar.setStyle("-fx-accent: #4CAF50;");
    }
    
    private void loadProgressData() {
        if (currentUser == null || databaseService == null) {
            return;
        }
        
        Task<Void> loadTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                List<HackathonResult> userResults = databaseService.getUserResults(currentUser.getId());
                
                Platform.runLater(() -> {
                    updateUserInfo();
                    updateStatistics(userResults);
                    createCharts(userResults);
                });
                
                return null;
            }
        };
        
        Thread loadThread = new Thread(loadTask);
        loadThread.setDaemon(true);
        loadThread.start();
    }
    
    private void updateUserInfo() {
        userNameLabel.setText(currentUser.getName() + "'s Progress Dashboard");
    }
    
    private void updateStatistics(List<HackathonResult> results) {
        int totalHackathons = results.size();
        int totalWins = (int) results.stream()
                .filter(result -> result.getResult() == HackathonResult.Result.WIN)
                .count();
        int totalPoints = results.stream()
                .mapToInt(result -> result.getPointsEarned() != null ? result.getPointsEarned() : 0)
                .sum();
        double winRate = totalHackathons > 0 ? (double) totalWins / totalHackathons * 100 : 0;
        
        totalHackathonsLabel.setText(String.valueOf(totalHackathons));
        totalWinsLabel.setText(String.valueOf(totalWins));
        totalPointsLabel.setText(String.valueOf(totalPoints));
        winRateLabel.setText(String.format("%.1f%%", winRate));
        
        // Update progress bar
        winRateProgressBar.setProgress(winRate / 100.0);
        
        // Color code the progress bar based on win rate
        if (winRate >= 70) {
            winRateProgressBar.setStyle("-fx-accent: #4CAF50;"); // Green
        } else if (winRate >= 40) {
            winRateProgressBar.setStyle("-fx-accent: #FF9800;"); // Orange
        } else {
            winRateProgressBar.setStyle("-fx-accent: #F44336;"); // Red
        }
    }
    
    private void createCharts(List<HackathonResult> results) {
        // Clear existing charts
        topChartsContainer.getChildren().clear();
        bottomChartsContainer.getChildren().clear();
        
        if (results.isEmpty()) {
            Label noDataLabel = new Label("No hackathon results to display. Participate in hackathons to see your progress!");
            noDataLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666666; -fx-padding: 20px;");
            bottomChartsContainer.getChildren().add(noDataLabel);
            return;
        }
        
        // Create and add charts
        PieChart resultsPieChart = createResultsPieChart(results);
        BarChart<String, Number> timelineChart = createTimelineChart(results);
        BarChart<String, Number> pointsChart = createPointsChart(results);
        LineChart<String, Number> progressChart = createProgressLineChart(results);
        
        // Add charts to containers
        topChartsContainer.getChildren().addAll(resultsPieChart, timelineChart);
        bottomChartsContainer.getChildren().addAll(pointsChart, progressChart);
    }
    
    private PieChart createResultsPieChart(List<HackathonResult> results) {
        Map<HackathonResult.Result, Long> resultCounts = results.stream()
                .collect(Collectors.groupingBy(
                    HackathonResult::getResult,
                    Collectors.counting()
                ));
        
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        
        resultCounts.forEach((result, count) -> {
            String label = formatResultLabel(result) + " (" + count + ")";
            pieChartData.add(new PieChart.Data(label, count));
        });
        
        PieChart pieChart = new PieChart(pieChartData);
        pieChart.setTitle("Results Distribution");
        pieChart.setPrefSize(400, 300);
        pieChart.setLegendVisible(true);
        
        // Apply custom colors
        Platform.runLater(() -> {
            int colorIndex = 0;
            String[] colors = {"#4CAF50", "#2196F3", "#FF9800", "#F44336", "#9C27B0"};
            
            for (PieChart.Data data : pieChart.getData()) {
                data.getNode().setStyle("-fx-pie-color: " + colors[colorIndex % colors.length] + ";");
                colorIndex++;
            }
        });
        
        return pieChart;
    }
    
    private BarChart<String, Number> createTimelineChart(List<HackathonResult> results) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Month");
        yAxis.setLabel("Hackathons");
        
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Participation Timeline");
        barChart.setPrefSize(400, 300);
        
        // Group results by month
        Map<String, Long> monthlyParticipation = results.stream()
                .collect(Collectors.groupingBy(
                    result -> result.getResultDate().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                    Collectors.counting()
                ));
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Hackathons Participated");
        
        monthlyParticipation.entrySet().stream()
                .sorted(Comparator.comparing(Map.Entry::getKey))
                .forEach(entry -> {
                    series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                });
        
        barChart.getData().add(series);
        return barChart;
    }
    
    private BarChart<String, Number> createPointsChart(List<HackathonResult> results) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Result Type");
        yAxis.setLabel("Total Points");
        
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Points by Result Type");
        barChart.setPrefSize(400, 300);
        
        // Group points by result type
        Map<HackathonResult.Result, Integer> pointsByResult = results.stream()
                .collect(Collectors.groupingBy(
                    HackathonResult::getResult,
                    Collectors.summingInt(result -> result.getPointsEarned() != null ? result.getPointsEarned() : 0)
                ));
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Points Earned");
        
        pointsByResult.forEach((result, points) -> {
            series.getData().add(new XYChart.Data<>(formatResultLabel(result), points));
        });
        
        barChart.getData().add(series);
        return barChart;
    }
    
    private LineChart<String, Number> createProgressLineChart(List<HackathonResult> results) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Hackathon");
        yAxis.setLabel("Cumulative Points");
        
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Progress Over Time");
        lineChart.setPrefSize(400, 300);
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Cumulative Points");
        
        // Sort results by date and calculate cumulative points
        List<HackathonResult> sortedResults = results.stream()
                .sorted((r1, r2) -> r1.getResultDate().compareTo(r2.getResultDate()))
                .collect(Collectors.toList());
        
        int cumulativePoints = 0;
        int hackathonNumber = 1;
        
        for (HackathonResult result : sortedResults) {
            cumulativePoints += result.getPointsEarned() != null ? result.getPointsEarned() : 0;
            series.getData().add(new XYChart.Data<>("H" + hackathonNumber, cumulativePoints));
            hackathonNumber++;
        }
        
        lineChart.getData().add(series);
        lineChart.setCreateSymbols(true);
        return lineChart;
    }
    
    private String formatResultLabel(HackathonResult.Result result) {
        switch (result) {
            case WIN:
                return "Wins";
            case LOSE:
                return "Losses";
            case PARTICIPATED:
                return "Participated";
            case DISQUALIFIED:
                return "Disqualified";
            default:
                return result.toString();
        }
    }
    
    @FXML
    private void handleRefresh() {
        loadProgressData();
    }
    
    @FXML
    private void handleExportData() {
        // TODO: Implement data export functionality
        // This could export the user's progress data to CSV or PDF
        System.out.println("Export functionality would be implemented here");
    }
}