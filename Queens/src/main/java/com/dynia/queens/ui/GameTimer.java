package com.dynia.queens.ui;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Label;
import javafx.util.Duration;

public class GameTimer extends Label {
    private int seconds;
    private final Timeline timeline;

    public GameTimer() {
        setText("00:00");
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            seconds++;
            setText(format());
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
    }
    public void start() {
        seconds = 0;
        setText("00:00");
        timeline.playFromStart();
    }
    public void stop() {
        timeline.stop();
    }
    public String format() {
        int minutes = seconds / 60;
        int rest = seconds % 60;
        return String.format("%02d:%02d", minutes, rest);
    }
}
