package com.hackathonfinder.gui;

import com.hackathonfinder.model.Hackathon;
import com.hackathonfinder.model.HackathonResult;
import com.hackathonfinder.model.User;
import com.hackathonfinder.service.DatabaseService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class AddResultController implements Initializable {
    
    @FXML private ComboBox<Hackathon> hackathonComboBox;
    @FXML private ComboBox<HackathonResult.Result> resultComboBox;
    @FXML private TextField positionField;
    @FXML private TextField teamNameField;
    @FXML private TextField teamSizeField;
    @FXML private TextField prizeField;
    @FXML private TextField pointsField;
    @FXML private TextArea notesArea;
    @FXML private Button cancelButton;
    @FXML private Button saveButton;
    @FXML private Label statusLabel;
    
    private DatabaseService databaseService;
    private User currentUser;
    private Runnable onResultAdded;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Set up result type combo box
        resultComboBox.getItems().addAll(HackathonResult.Result.values());
        
        // Set up hackathon combo box display
        hackathonComboBox.setCellFactory(listView -> new ListCell<Hackathon>() {
            @Override
            protected void updateItem(Hackathon hackathon, boolean empty) {
                super.updateItem(hackathon, empty);
                if (empty || hackathon == null) {
                    setText(null);
                } else {
                    setText(hackathon.getTitle() + " - " + hackathon.getStartDate());
                }
            }
        });
        
        hackathonComboBox.setButtonCell(new ListCell<Hackathon>() {
            @Override
            protected void updateItem(Hackathon hackathon, boolean empty) {
                super.updateItem(hackathon, empty);
                if (empty || hackathon == null) {
                    setText(null);
                } else {
                    setText(hackathon.getTitle() + " - " + hackathon.getStartDate());
                }
            }
        });
        
        // Add input validation
        positionField.textProperty().addListener((obs, oldText, newText) -> {
            if (!newText.matches("\\d*")) {
                positionField.setText(oldText);
            }
        });
        
        teamSizeField.textProperty().addListener((obs, oldText, newText) -> {
            if (!newText.matches("\\d*")) {
                teamSizeField.setText(oldText);
            }
        });
        
        pointsField.textProperty().addListener((obs, oldText, newText) -> {
            if (!newText.matches("\\d*")) {
                pointsField.setText(oldText);
            }
        });
    }
    
    public void setServices(DatabaseService databaseService, User currentUser) {
        this.databaseService = databaseService;
        this.currentUser = currentUser;
        loadHackathons();
    }
    
    public void setOnResultAdded(Runnable onResultAdded) {
        this.onResultAdded = onResultAdded;
    }
    
    private void loadHackathons() {
        Task<List<Hackathon>> loadTask = new Task<List<Hackathon>>() {
            @Override
            protected List<Hackathon> call() throws Exception {
                return databaseService.searchHackathons("", false, false);
            }
        };
        
        loadTask.setOnSucceeded(e -> {
            hackathonComboBox.getItems().clear();
            hackathonComboBox.getItems().addAll(loadTask.getValue());
        });
        
        loadTask.setOnFailed(e -> {
            showStatus("Failed to load hackathons: " + loadTask.getException().getMessage(), true);
        });
        
        new Thread(loadTask).start();
    }
    
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        
        saveButton.setDisable(true);
        showStatus("Saving result...", false);
        
        Task<Void> saveTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                HackathonResult result = new HackathonResult();
                result.setUser(currentUser);
                result.setHackathon(hackathonComboBox.getValue());
                result.setResult(resultComboBox.getValue());
                
                if (!positionField.getText().trim().isEmpty()) {
                    result.setPosition(Integer.parseInt(positionField.getText().trim()));
                }
                
                result.setTeamName(teamNameField.getText().trim());
                
                if (!prizeField.getText().trim().isEmpty()) {
                    result.setPrizeWon(prizeField.getText().trim());
                }
                
                if (!pointsField.getText().trim().isEmpty()) {
                    result.setPointsEarned(Integer.parseInt(pointsField.getText().trim()));
                }
                
                // Store notes in project description field since there's no notes field
                if (!notesArea.getText().trim().isEmpty()) {
                    result.setProjectDescription(notesArea.getText().trim());
                }
                
                databaseService.saveHackathonResult(result);
                return null;
            }
        };
        
        saveTask.setOnSucceeded(e -> {
            showStatus("Result saved successfully!", false);
            if (onResultAdded != null) {
                onResultAdded.run();
            }
            
            // Close dialog after a short delay
            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    javafx.application.Platform.runLater(() -> {
                        Stage stage = (Stage) saveButton.getScene().getWindow();
                        stage.close();
                    });
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        });
        
        saveTask.setOnFailed(e -> {
            showStatus("Failed to save result: " + saveTask.getException().getMessage(), true);
            saveButton.setDisabled(false);
        });
        
        new Thread(saveTask).start();
    }
    
    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
    
    private boolean validateInput() {
        StringBuilder errors = new StringBuilder();
        
        if (hackathonComboBox.getValue() == null) {
            errors.append("Please select a hackathon.\n");
        }
        
        if (resultComboBox.getValue() == null) {
            errors.append("Please select a result.\n");
        }
        
        if (teamNameField.getText().trim().isEmpty()) {
            errors.append("Please enter a team name.\n");
        }
        
        if (errors.length() > 0) {
            showStatus(errors.toString().trim(), true);
            return false;
        }
        
        return true;
    }
    
    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
        statusLabel.setVisible(true);
    }
}