package com.dynia.queens.ui;

import com.dynia.queens.generator.Generator;
import com.dynia.queens.model.Board;
import com.dynia.queens.solver.Solver;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class QueensApp extends Application {

    private final Generator generator = new Generator(); // Generator class to implement generator solutions
    private Board currentBoard;
    private BoardView currentBoardView;
    private Solver solver = new Solver();

    private void newGame(BorderPane root, int size) { // Creates board when clicked New Game
        int[][] regions;
        regions = generator.generateByRetry(size);
        // TODO - use a smarter generator for boards with sizes above 8, current generator takes too long to find a singular solution for bigger boards
        // TODO - change line 20 into an if/else when smarter generator is implemented
        currentBoard = new Board(regions);
        currentBoardView = new BoardView(currentBoard);

        root.setCenter(currentBoardView);
    }

    private void showSolution() {
        currentBoard.clear();
        solver.solve(currentBoard);
        currentBoardView.refresh();
    }

    @Override
    public void start(Stage stage) { // Function to start application running, triggered in com/dynia/queens/Main.java
        ComboBox<Integer> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(5, 6, 7, 8, 9); // Creates a list of choosable values for board size
        comboBox.setValue(5); // Default size

        Button newGameBtn = new Button("New Game"); // New Game button, when clicked it generates new board
        Button resetBtn = new Button("Reset"); // Reset button, resets current board WITHOUT changing the board itself
        Button showSolutionBtn = new Button("Show Solution"); // Show Solution button, finishes game and shows solution on board
        Button hintBtn = new Button("Hint"); // Hint button, either fixes one wrong queen placement or adds one new queen placement
        HBox hBox = new HBox(comboBox, newGameBtn, resetBtn, showSolutionBtn, hintBtn);

        // Breathing room for hBox
        hBox.setSpacing(10);
        hBox.setPadding(new Insets(10));

        BorderPane borderPane = new BorderPane(); // BorderPane to include playing field + other necessities (buttons, status etc.)
        newGame(borderPane, comboBox.getValue());

        borderPane.setTop(hBox);

        Scene scene = new Scene(borderPane, 600, 600);

        stage.setTitle("Queens");
        stage.setScene(scene);
        stage.show();

        newGameBtn.setOnAction(event -> {
            newGame(borderPane, comboBox.getValue()); // Starts new game when clicked
        });
        resetBtn.setOnAction(event -> {
            currentBoard.clear(); // Clears each cell and sets it to empty
            currentBoardView.refresh(); // Refreshes board - in this case clears board to properly showcase empty cells
        });
        showSolutionBtn.setOnAction(event -> {
            showSolution();
            currentBoardView.gameIsSolved();
        });
    }
}
