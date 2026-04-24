package com.example.week13_;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {

    private int remainingSeconds = 0;
    private Timeline timeline;
    private FadeTransition fadeTransition;

    private Label timerLabel = new Label("00:00");
    private TextField inputField = new TextField();
    private Label errorLabel = new Label();
    private Button pauseResumeBtn = new Button("Pause");

    @Override
    public void start(Stage primaryStage) {
        // Timer Label Styling
        timerLabel.setFont(Font.font("Monospaced", 52));
        timerLabel.setStyle("-fx-font-weight: bold;");

        inputField.setPromptText("Minutes");
        inputField.setMaxWidth(100);
        errorLabel.setTextFill(Color.RED);


        Button startBtn = new Button("Start");
        Button resetBtn = new Button("Reset");

        startBtn.setOnAction(e -> startTimer());
        pauseResumeBtn.setOnAction(e -> togglePause());
        resetBtn.setOnAction(e -> resetTimer());


        HBox controls = new HBox(10, startBtn, pauseResumeBtn, resetBtn);
        controls.setAlignment(Pos.CENTER);

        VBox root = new VBox(16, inputField, errorLabel, timerLabel, controls);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        fadeTransition = new FadeTransition(Duration.seconds(0.5), timerLabel);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.1);
        fadeTransition.setAutoReverse(true);
        fadeTransition.setCycleCount(Animation.INDEFINITE);

        Scene scene = new Scene(root, 340, 260);
        primaryStage.setTitle("Productivity Timer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void startTimer() {
        try {
            int minutes = Integer.parseInt(inputField.getText().trim());
            if (minutes <= 0) throw new NumberFormatException();

            errorLabel.setText("");
            remainingSeconds = minutes * 60;
            updateLabel();
            stopEffects();

            if (timeline != null) timeline.stop();

            timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
                remainingSeconds--;
                updateLabel();
                if (remainingSeconds <= 0) {
                    timeIsUp();
                }
            }));
            timeline.setCycleCount(Animation.INDEFINITE);
            timeline.play();
            pauseResumeBtn.setText("Pause");

        } catch (NumberFormatException e) {
            errorLabel.setText("Enter a valid positive number");
        }
    }

    private void togglePause() {
        if (timeline != null) {
            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
                pauseResumeBtn.setText("Resume");
            } else {
                timeline.play();
                pauseResumeBtn.setText("Pause");
            }
        }
    }

    private void resetTimer() {
        if (timeline != null) timeline.stop();
        stopEffects();
        remainingSeconds = 0;
        updateLabel();
        pauseResumeBtn.setText("Pause");
        errorLabel.setText("");
    }

    private void updateLabel() {
        int mins = remainingSeconds / 60;
        int secs = remainingSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d", mins, secs));
    }

    private void timeIsUp() {
        timeline.stop();
        timerLabel.setTextFill(Color.RED);
        fadeTransition.play();
    }

    private void stopEffects() {
        fadeTransition.stop();
        timerLabel.setOpacity(1.0);
        timerLabel.setTextFill(Color.BLACK);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
