package com.dynia.queens.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class QueensApp extends Application {

    @Override
    public void start(Stage stage) {
        Label label = new Label("Queens");
        StackPane stack = new StackPane();
        stack.getChildren().add(label);
        Scene scene = new Scene(stack, 500, 500);

        stage.setTitle("Queens");
        stage.setScene(scene);
        stage.show();
    }
}
