package com.dynia.queens.ui;

import com.dynia.queens.model.Board;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class QueensApp extends Application {

    @Override
    public void start(Stage stage) {
        int[][] regions = {
                {0, 0, 1, 1, 1},
                {0, 1, 1, 2, 2},
                {0, 3, 3, 2, 2},
                {3, 3, 4, 4, 2},
                {3, 4, 4, 4, 4}
        };
        Board board = new Board(regions);
        BoardView boardView = new BoardView(board);
        StackPane stack = new StackPane();
        stack.getChildren().add(boardView);
        Scene scene = new Scene(stack, 500, 500);

        stage.setTitle("Queens");
        stage.setScene(scene);
        stage.show();
    }
}
