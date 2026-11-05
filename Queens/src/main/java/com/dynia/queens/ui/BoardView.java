package com.dynia.queens.ui;

import com.dynia.queens.model.Board;
import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class BoardView extends GridPane {
    private static final int CELL_SIZE = 60;
    private Board board;
    private static final Color[] REGION_COLORS = { // 14 colors, maximum amount of colors so there's that, later it'll probably be in a config file once it updates
            Color.web("#F9CB9C"), Color.web("#B4D7F0"), Color.web("#BFE3B4"),
            Color.web("#E2E2E2"), Color.web("#FFE58F"), Color.web("#D7B8F0"),
            Color.web("#F4A6A6"), Color.web("#A8E6DF"), Color.web("#F5C6E0"),
            Color.web("#DCC7A8"), Color.web("#C9D6A3"), Color.web("#9EC1E8"),
            Color.web("#E8B48A"), Color.web("#B8B8E8")
    };

    public BoardView(Board board) {
        this.board = board;
        setAlignment(Pos.CENTER);
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Rectangle rectangle = new Rectangle(CELL_SIZE, CELL_SIZE);

                // Same color for each region based on regionId
                int colorIdx = board.getCell(row, col).getRegionId();
                Color color = REGION_COLORS[colorIdx];

                rectangle.setWidth(CELL_SIZE);
                rectangle.setHeight(CELL_SIZE);
                rectangle.setFill(color);
                rectangle.setStroke(Color.BLACK);

                add(rectangle, col, row);
            }
        }
    }
}
