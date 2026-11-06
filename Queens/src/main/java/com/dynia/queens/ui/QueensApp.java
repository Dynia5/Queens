package com.dynia.queens.ui;

import com.dynia.queens.generator.Generator;
import com.dynia.queens.model.Board;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class QueensApp extends Application {

    @Override
    public void start(Stage stage) {
        Generator generator = new Generator();
        int[][] regions = generator.generate(8);

        Board board = new Board(regions);
        BoardView boardView = new BoardView(board);

        StackPane stack = new StackPane();
        stack.getChildren().add(boardView);

        Scene scene = new Scene(stack, 600, 600);

        stage.setTitle("Queens");
        stage.setScene(scene);
        stage.show();
    }
}
