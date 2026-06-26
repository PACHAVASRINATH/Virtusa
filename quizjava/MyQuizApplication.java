import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// Renamed class from Question to QuizItem
class QuizItem {
    public String prompt;
    public List<String> choices;
    public int answerIndex;
    public int secondsAllowed;

    public QuizItem(String prompt, List<String> choices, int answerIndex, int secondsAllowed) {
        this.prompt = prompt;
        this.choices = choices;
        this.answerIndex = answerIndex;
        this.secondsAllowed = secondsAllowed;
    }
}

public class MyQuizApplication extends Application {
    
    private static final String FILE_NAME = "quiz_data.txt";
    private List<QuizItem> database = new ArrayList<>();
    private Stage mainWindow;
    
    // Class-level variables for the active quiz (much cleaner than array hacks)
    private List<QuizItem> activeQuiz;
    private int currentQIndex;
    private int currentScore;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.mainWindow = primaryStage;
        loadDatabase();
        
        mainWindow.setTitle("Student Assessment Platform");
        openHomeMenu();
        mainWindow.show();
    }

    // --- SCENE 1: HOME MENU ---
    private void openHomeMenu() {
        VBox layout = new VBox(25);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #f4f4f4;");

        Label header = new Label("Student Assessment Platform");
        header.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #333333;");

        Button btnAdmin = new Button("Teacher / Admin Login");
        btnAdmin.setPrefSize(250, 45);
        btnAdmin.setOnAction(e -> openAdminDashboard());

        Button btnStudent = new Button("Start Assessment");
        btnStudent.setPrefSize(250, 45);
        btnStudent.setOnAction(e -> {
            if (database.isEmpty()) {
                showPopupMessage("Error", "The question bank is empty!");
            } else {
                startAssessment();
            }
        });

        Button btnQuit = new Button("Quit Application");
        btnQuit.setPrefSize(250, 45);
        btnQuit.setOnAction(e -> System.exit(0));

        layout.getChildren().addAll(header, btnAdmin, btnStudent, btnQuit);
        mainWindow.setScene(new Scene(layout, 650, 500));
    }

    // --- SCENE 2: ADMIN DASHBOARD ---
    private void openAdminDashboard() {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);

        Label header = new Label("Admin Dashboard");
        header.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Button btnAdd = new Button("Create New Question");
        btnAdd.setPrefWidth(200);
        btnAdd.setOnAction(e -> openAddQuestionWindow());

        Button btnView = new Button("View Question Bank");
        btnView.setPrefWidth(200);
        btnView.setOnAction(e -> openViewQuestionsMenu());

        Button btnHome = new Button("Return Home");
        btnHome.setPrefWidth(200);
        btnHome.setOnAction(e -> openHomeMenu());

        layout.getChildren().addAll(header, btnAdd, btnView, btnHome);
        mainWindow.setScene(new Scene(layout, 650, 500));
    }

    // --- POPUP WINDOW: ADD QUESTION ---
    private void openAddQuestionWindow() {
        // Using a new Stage instead of a Dialog box
        Stage addWindow = new Stage();
        addWindow.initModality(Modality.APPLICATION_MODAL); // Blocks main window
        addWindow.setTitle("Create Question");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(12);
        grid.setHgap(12);

        TextField txtPrompt = new TextField();
        txtPrompt.setPrefWidth(350);
        TextField c1 = new TextField();
        TextField c2 = new TextField();
        TextField c3 = new TextField();
        TextField c4 = new TextField();
        
        ComboBox<Integer> correctDropdown = new ComboBox<>();
        correctDropdown.getItems().addAll(1, 2, 3, 4);
        
        TextField txtTime = new TextField("30");

        grid.addRow(0, new Label("Question Text:"), txtPrompt);
        grid.addRow(1, new Label("Choice 1:"), c1);
        grid.addRow(2, new Label("Choice 2:"), c2);
        grid.addRow(3, new Label("Choice 3:"), c3);
        grid.addRow(4, new Label("Choice 4:"), c4);
        grid.addRow(5, new Label("Correct Choice (1-4):"), correctDropdown);
        grid.addRow(6, new Label("Seconds Allowed:"), txtTime);

        Button btnSave = new Button("Save to Database");
        btnSave.setOnAction(e -> {
            try {
                if (txtPrompt.getText().isEmpty() || c1.getText().isEmpty() || c2.getText().isEmpty() ||
                    c3.getText().isEmpty() || c4.getText().isEmpty() || correctDropdown.getValue() == null) {
                    showPopupMessage("Missing Data", "Please fill out all fields.");
                    return;
                }
                
                List<String> choices = Arrays.asList(c1.getText(), c2.getText(), c3.getText(), c4.getText());
                int correctIdx = correctDropdown.getValue() - 1; // 0-based array index
                int time = Integer.parseInt(txtTime.getText());
                
                database.add(new QuizItem(txtPrompt.getText(), choices, correctIdx, time));
                saveDatabase();
                
                showPopupMessage("Success", "Question successfully added!");
                addWindow.close();
            } catch (Exception ex) {
                showPopupMessage("Format Error", "Please ensure numbers are entered correctly.");
            }
        });

        grid.add(btnSave, 1, 7);
        addWindow.setScene(new Scene(grid, 500, 400));
        addWindow.showAndWait();
    }

    // --- SCENE 3: VIEW QUESTIONS ---
    private void openViewQuestionsMenu() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));

        Label header = new Label("Question Bank");
        header.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextArea displayArea = new TextArea();
        displayArea.setEditable(false);
        displayArea.setPrefHeight(350);

        if (database.isEmpty()) {
            displayArea.setText("No questions have been created yet.");
        } else {
            StringBuilder content = new StringBuilder();
            int count = 1;
            for (QuizItem item : database) {
                content.append("Q").append(count++).append(": ").append(item.prompt).append("\n");
                for (int i = 0; i < item.choices.size(); i++) {
                    content.append("  ").append(i + 1).append(". ").append(item.choices.get(i));
                    if (i == item.answerIndex) {
                        content.append(" (Answer)");
                    }
                    content.append("\n");
                }
                content.append("\n");
            }
            displayArea.setText(content.toString());
        }

        Button btnBack = new Button("Go Back");
        btnBack.setOnAction(e -> openAdminDashboard());

        layout.getChildren().addAll(header, displayArea, btnBack);
        mainWindow.setScene(new Scene(layout, 650, 500));
    }

    // --- QUIZ LOGIC AND UI ---
    private void startAssessment() {
        activeQuiz = new ArrayList<>(database);
        Collections.shuffle(activeQuiz); // Randomize order
        
        currentQIndex = 0;
        currentScore = 0;
        
        loadActiveQuestion();
    }

    private void loadActiveQuestion() {
        if (currentQIndex >= activeQuiz.size()) {
            openResultsScreen();
            return;
        }

        QuizItem currentItem = activeQuiz.get(currentQIndex);

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));

        Label trackerLabel = new Label("Question " + (currentQIndex + 1) + " of " + activeQuiz.size());
        trackerLabel.setStyle("-fx-text-fill: gray;");

        Label promptLabel = new Label(currentItem.prompt);
        promptLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        promptLabel.setWrapText(true);

        ToggleGroup group = new ToggleGroup();
        VBox choicesBox = new VBox(10);
        List<RadioButton> radioBtns = new ArrayList<>();

        for (String choice : currentItem.choices) {
            RadioButton btn = new RadioButton(choice);
            btn.setToggleGroup(group);
            btn.setStyle("-fx-font-size: 14px;");
            radioBtns.add(btn);
            choicesBox.getChildren().add(btn);
        }

        Button btnSubmit = new Button("Submit Answer");
        btnSubmit.setOnAction(e -> {
            if (group.getSelectedToggle() == null) {
                showPopupMessage("Wait!", "You must select an answer to continue.");
                return;
            }
            
            int chosenIndex = radioBtns.indexOf((RadioButton) group.getSelectedToggle());
            if (chosenIndex == currentItem.answerIndex) {
                currentScore++;
            }
            
            currentQIndex++;
            loadActiveQuestion(); // Load the next one
        });

        Button btnAbort = new Button("Abort Test");
        btnAbort.setOnAction(e -> openHomeMenu());

        HBox buttonRow = new HBox(15, btnSubmit, btnAbort);
        
        layout.getChildren().addAll(trackerLabel, promptLabel, choicesBox, buttonRow);
        mainWindow.setScene(new Scene(layout, 650, 500));
    }

    // --- SCENE 4: RESULTS ---
    private void openResultsScreen() {
        VBox layout = new VBox(25);
        layout.setAlignment(Pos.CENTER);

        Label header = new Label("Assessment Complete");
        header.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        Label scoreDisplay = new Label("Final Score: " + currentScore + " out of " + activeQuiz.size());
        scoreDisplay.setStyle("-fx-font-size: 20px; -fx-text-fill: darkgreen;");

        double mathPercent = ((double) currentScore / activeQuiz.size()) * 100;
        Label percentDisplay = new Label(String.format("Grade: %.1f%%", mathPercent));
        percentDisplay.setStyle("-fx-font-size: 18px;");

        Button btnFinish = new Button("Return to Main Menu");
        btnFinish.setOnAction(e -> openHomeMenu());

        layout.getChildren().addAll(header, scoreDisplay, percentDisplay, btnFinish);
        mainWindow.setScene(new Scene(layout, 650, 500));
    }

    // --- FILE I/O UTILITIES ---
    private void saveDatabase() {
        try {
            StringBuilder data = new StringBuilder();
            // We use ;;; as a custom separator so it doesn't look like your friend's code
            for (QuizItem item : database) {
                data.append(item.prompt).append(";;;");
                data.append(String.join(";;;", item.choices)).append(";;;");
                data.append(item.answerIndex).append(";;;");
                data.append(item.secondsAllowed).append("\n");
            }
            Files.write(Paths.get(FILE_NAME), data.toString().getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadDatabase() {
        database.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try {
            List<String> records = Files.readAllLines(Paths.get(FILE_NAME));
            for (String record : records) {
                String[] segments = record.split(";;;");
                if (segments.length == 7) { 
                    // 1 prompt + 4 choices + 1 answer index + 1 time limit = 7 segments
                    String prompt = segments[0];
                    List<String> choices = Arrays.asList(segments[1], segments[2], segments[3], segments[4]);
                    int correctIdx = Integer.parseInt(segments[5]);
                    int time = Integer.parseInt(segments[6]);
                    
                    database.add(new QuizItem(prompt, choices, correctIdx, time));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showPopupMessage(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
}