package com.dynia.queens.ui;

import com.dynia.queens.generator.Generator;
import com.dynia.queens.model.Board;
import com.dynia.queens.solver.HintResult;
import com.dynia.queens.solver.Hinter;
import com.dynia.queens.solver.Solver;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;


public class QueensApp extends Application {

    private static final long MIN_GENERATING_MS = 250; // Shows "Generating" screen for 250ms - 0.25s
    private HBox controls; // Used for blocking buttons during generation - we cannot have double generation at the same time
    private final Generator generator = new Generator(); // Generator class to implement generator solutions
    private Board currentBoard;
    private BoardView currentBoardView;
    private final Solver solver = new Solver(); // Implements solver to solve entire board
    private final Hinter hinter = new Hinter(); // Implements hinter to give different hints
    private final CheckBox autoXCheckbox = new CheckBox("Auto X"); // New Checkbox that applies the auto X functionality

    private void newGame(BorderPane root, int size) { // Creates board when clicked New Game
        Label generatingLabel = new Label("Generating...");
        generatingLabel.setFont(Font.font(24));
        root.setCenter(generatingLabel);
        controls.setDisable(true);

        Task<int[][]> task = new Task<>() { // background thread for generating the board
            @Override
            protected int[][] call() throws Exception {
                long start = System.currentTimeMillis();
                int[][] regions;
                if(size <= 8) {
                    regions = generator.generateByRetry(size);
                }
                else if (size <= 12) {
                    regions = generator.generateByRepair(size);
                }
                else regions = generator.generateByRepair(size); // Current placeholder, will change when function for faster generation will appear
                long elapsed = System.currentTimeMillis() - start;
                if(elapsed < MIN_GENERATING_MS) {
                    Thread.sleep(MIN_GENERATING_MS - elapsed);
                }
                return regions;
            }
        };

        task.setOnSucceeded(event -> {
            currentBoard = new Board(task.getValue());
            currentBoardView = new BoardView(currentBoard);
            currentBoardView.setAutoX(autoXCheckbox.isSelected());
            currentBoardView.update();
            root.setCenter(currentBoardView);
            controls.setDisable(false);
        });

        task.setOnFailed(event -> {
            root.setCenter(new Label("Generating failed: " + task.getException().getMessage()));
            controls.setDisable(false);
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();

    }

    private void showSolution() {
        currentBoard.clear();
        solver.solve(currentBoard);
        currentBoardView.update();
    }

    private void showHintAlert(HintResult result) { // Based on result, give proper alert
        Alert alert;
        if(result == HintResult.REMOVED_WRONG_QUEEN) {
            alert = new Alert(Alert.AlertType.INFORMATION, "Wrong Queen removed");
            alert.show();
        }
        else if (result == HintResult.REMOVED_WRONG_X) {
            alert = new Alert(Alert.AlertType.INFORMATION, "Wrong X removed");
            alert.show();
        }
        else if(result == HintResult.PLACED_QUEEN) {
            alert = new Alert(Alert.AlertType.INFORMATION, "Placed Queen");
            alert.show();
        }
        else {
            alert = new Alert(Alert.AlertType.INFORMATION, "Nothing to do, board's already complete");
            alert.show();
        }
    }

    @Override
    public void start(Stage stage) { // Function to start application running, triggered in com/dynia/queens/Main.java
        ComboBox<Integer> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(5, 6, 7, 8, 9, 10, 11, 12); // Creates a list of choosable values for board size
        comboBox.setValue(5); // Default size

        Button newGameBtn = new Button("New Game"); // New Game button, when clicked it generates new board
        Button resetBtn = new Button("Reset"); // Reset button, resets current board WITHOUT changing the board itself
        Button showSolutionBtn = new Button("Show Solution"); // Show Solution button, finishes game and shows solution on board
        Button hintBtn = new Button("Hint"); // Hint button, either fixes one wrong queen placement, fixes one wrong X placement or adds one new queen placement
        Button exitBtn = new Button("Exit"); // Exit button, safely closes the application

        // Main hBox, contains most buttons and most functionality for each clickable action
        controls = new HBox(comboBox, newGameBtn, resetBtn, showSolutionBtn, hintBtn, autoXCheckbox);
        HBox exitHBox = new HBox(exitBtn);

        // Breathing room for hBox
        controls.setSpacing(10); // Spacing between buttons
        controls.setPadding(new Insets(10)); // Padding against the edges of the application

        exitHBox.setSpacing(10);
        exitHBox.setAlignment(Pos.CENTER_RIGHT);
        exitHBox.setPadding(new Insets(10));

        BorderPane borderPane = new BorderPane(); // BorderPane to include playing field + other necessities (buttons, status etc.)
        newGame(borderPane, comboBox.getValue());

        borderPane.setTop(controls);
        borderPane.setBottom(exitHBox);

        Scene scene = new Scene(borderPane, 900, 900);

        stage.setTitle("Queens");
        stage.setScene(scene);
        stage.show();

        newGameBtn.setOnAction(event -> {
            newGame(borderPane, comboBox.getValue()); // Starts new game when clicked
        });
        resetBtn.setOnAction(event -> {
            currentBoard.clear(); // Clears each cell and sets it to empty
            currentBoardView.update(); // Refreshes board - in this case clears board to properly showcase empty cells
        });
        showSolutionBtn.setOnAction(event -> {
            showSolution();
            currentBoardView.gameIsSolved();
        });
        hintBtn.setOnAction(event -> {
            HintResult result = hinter.applyHint(currentBoard); // Does hint for board
            currentBoardView.update();
            showHintAlert(result);
            if(currentBoard.isSolved()) {
                currentBoardView.gameIsSolved();
            }
        });
        autoXCheckbox.setOnAction(event -> {
            currentBoardView.setAutoX(autoXCheckbox.isSelected());
            currentBoardView.update();
        });
        exitBtn.setOnAction(event -> {
            Platform.exit();
        });
    }
}
