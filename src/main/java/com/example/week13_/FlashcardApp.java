package com.example.week13_;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FlashcardApp extends Application {

    private List<String[]> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingQuestion = true;

    // UI Components
    private Label indexLabel = new Label();
    private Label cardLabel = new Label();

    @Override
    public void start(Stage primaryStage) {
        loadCards();

        if (cards.isEmpty()) {
            System.out.println("No cards found. Add cards to cards.txt and restart.");
            return;
        }

        // Card Label Styling
        cardLabel.setWrapText(true);
        cardLabel.setMinWidth(400);
        cardLabel.setMinHeight(150);
        cardLabel.setAlignment(Pos.CENTER);
        cardLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Buttons
        Button btnPrev = new Button("Previous");
        Button btnFlip = new Button("Flip");
        Button btnNext = new Button("Next");

        btnPrev.setOnAction(e -> navigate(-1));
        btnNext.setOnAction(e -> navigate(1));
        btnFlip.setOnAction(e -> toggleFlip());

        HBox controls = new HBox(10, btnPrev, btnFlip, btnNext);
        controls.setAlignment(Pos.CENTER);

        VBox root = new VBox(16, indexLabel, cardLabel, controls);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        updateUI();

        Scene scene = new Scene(root, 480, 300);
        primaryStage.setTitle("Study Cards");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void loadCards() {
        try {
            List<String> lines = Files.readAllLines(Paths.get("cards.txt"));
            for (String line : lines) {
                if (line.contains("|")) {
                    cards.add(line.split("\\|"));
                }
            }
        } catch (IOException e) {

        }
    }

    private void updateUI() {
        String[] currentCard = cards.get(currentIndex);
        indexLabel.setText(String.format("Card %d / %d", currentIndex + 1, cards.size()));

        if (showingQuestion) {
            cardLabel.setText(currentCard[0]);
            cardLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-background-color: #ADD8E6;"); // Light Blue
        } else {
            cardLabel.setText(currentCard[1]);
            cardLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-background-color: #90EE90;"); // Light Green
        }
    }

    private void toggleFlip() {
        showingQuestion = !showingQuestion;
        updateUI();
    }

    private void navigate(int direction) {
        currentIndex += direction;

        if (currentIndex < 0) currentIndex = cards.size() - 1;
        if (currentIndex >= cards.size()) currentIndex = 0;

        showingQuestion = true; // Reset to question side on move
        updateUI();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
