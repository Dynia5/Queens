package com.dynia.queens.ui;

import com.dynia.queens.model.Board;
import com.dynia.queens.model.Cell;
import com.dynia.queens.model.CellState;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.util.Duration;

public class BoardView extends GridPane {
    private static final int CELL_SIZE = 60;
    private final Board board;
    private boolean autoX;
    private static final Color[] REGION_COLORS = { // 14 colors, maximum amount of colors so there's that, later it'll probably be in a config file once it updates
            Color.web("#F9CB9C"), Color.web("#B4D7F0"), Color.web("#BFE3B4"),
            Color.web("#E2E2E2"), Color.web("#FFE58F"), Color.web("#D7B8F0"),
            Color.web("#F4A6A6"), Color.web("#A8E6DF"), Color.web("#F5C6E0"),
            Color.web("#DCC7A8"), Color.web("#C9D6A3"), Color.web("#9EC1E8"),
            Color.web("#E8B48A"), Color.web("#B8B8E8")
    };
    private final Label[][] labels;

    public void gameIsSolved() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Board solved!");
        alert.showAndWait();
    }

    private String symbolFor(CellState state) {
        if(state == CellState.MARKED_X) return "X";

        if(state == CellState.AUTO_X) return "x";

        if(state == CellState.QUEEN) return "Q";

        return "";
    }

    public void setAutoX(boolean autoX) {
        this.autoX = autoX;
    }

    public void update() {
        if (autoX) {
            board.applyAutoX();
        }
        else {
            board.clearAutoX();
        }
        refresh();
    }


    public BoardView(Board board) {
        this.board = board;
        labels = new Label[board.getSize()][board.getSize()];
        setAlignment(Pos.CENTER);
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Cell cell = board.getCell(row, col);
                Rectangle rectangle = new Rectangle(CELL_SIZE, CELL_SIZE);

                // Creates label for Queen to be placed in
                Label label = new Label("");
                label.setFont(Font.font(30));
                labels[row][col] = label; // Creates reference for storing each label in each cell

                // Same color for each region based on regionId
                int colorIdx = cell.getRegionId();
                Color color = REGION_COLORS[colorIdx];

                rectangle.setFill(color);
                rectangle.setStroke(Color.BLACK);

                StackPane stackPane = new StackPane(rectangle, label); // Allows both the rectangle and possible State to appear on same cell
                add(stackPane, col, row);

                stackPane.setOnMouseClicked(event -> {
                    cell.cycleState();
                    update();

                    // Checking if board is solved by player
                    if(board.isSolved()) {
                        gameIsSolved();
                    }
                });
            }
        }
    }

    public void refresh() {
        for(int row=0; row < board.getSize(); row++) {
            for(int col = 0; col < board.getSize(); col++) {
                // Sets state on screen for each current cell// Sets state on screen for each current cell
                CellState state = board.getCell(row, col).getState();
                labels[row][col].setText(symbolFor(state));
            }
        }
    }

}
