package com.dynia.queens.ui;

import com.dynia.queens.generator.Generator;
import com.dynia.queens.model.Board;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class QueensApp extends Application {


    private void newGame(BorderPane root, int size) {
        Generator generator = new Generator();
        int[][] regions;
        if(size <= 8) {
            regions = generator.generateByRetry(size);
        }
        else { // method generateByRetry() doesn't work for big fields, other method needed
            regions = generator.generateByRetry(size); // Currently placeholder, will switch to different method later on
        }
        Board board = new Board(regions);
    }

    @Override
    public void start(Stage stage) {
        Generator generator = new Generator();
        int[][] regions = generator.generateByRetry(8);

        ComboBox<Integer> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(5, 6, 7, 8); // Creates a list of choosable values for board size
        comboBox.setValue(8); // Setting static value

        Button newGameBtn = new Button("New Game"); // New Game button, when clicked it generates new board
        HBox hBox = new HBox(comboBox, newGameBtn);

        // Breathing room for hBox
        hBox.setSpacing(10);
        hBox.setPadding(new Insets(10));

        BorderPane borderPane = new BorderPane();

        Board board = new Board(regions);

        BoardView boardView = new BoardView(board);

        borderPane.setTop(hBox);
        borderPane.setCenter(boardView);

        Scene scene = new Scene(borderPane, 600, 600);

        stage.setTitle("Queens");
        stage.setScene(scene);
        stage.show();
    }
}
