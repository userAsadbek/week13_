package com.example.week13_;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.*;

public class ExpenseTracker extends Application {

    private static final String FILE_NAME = "expenses.txt";

    @Override
    public void start(Stage stage) {

        // Input fields
        TextField categoryField = new TextField();
        TextField amountField = new TextField();
        TextField noteField = new TextField();

        // Labels
        Label categoryLabel = new Label("Category:");
        Label amountLabel = new Label("Amount:");
        Label noteLabel = new Label("Note:");

        // Status label
        Label statusLabel = new Label();

        // Grid form
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(categoryLabel, 0, 0);
        grid.add(categoryField, 1, 0);
        grid.add(amountLabel, 0, 1);
        grid.add(amountField, 1, 1);
        grid.add(noteLabel, 0, 2);
        grid.add(noteField, 1, 2);

        // Summary area
        TextArea summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(180);

        // Buttons
        Button addButton = new Button("Add Expense");
        Button summaryButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");

        // Make buttons stretch equally
        addButton.setMaxWidth(Double.MAX_VALUE);
        summaryButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setMaxWidth(Double.MAX_VALUE);

        HBox buttonBox = new HBox(10, addButton, summaryButton, clearButton);
        buttonBox.setAlignment(Pos.CENTER);

        HBox.setHgrow(addButton, Priority.ALWAYS);
        HBox.setHgrow(summaryButton, Priority.ALWAYS);
        HBox.setHgrow(clearButton, Priority.ALWAYS);

        // Add Expense logic
        addButton.setOnAction(e -> {
            String category = categoryField.getText().trim();
            String amountText = amountField.getText().trim();
            String note = noteField.getText().trim();

            if (category.isEmpty() || amountText.isEmpty()) {
                statusLabel.setText("Category and Amount are required!");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException ex) {
                statusLabel.setText("Invalid amount!");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
                writer.write(category + "|" + amount + "|" + note);
                writer.newLine();

                statusLabel.setText("Saved!");
                statusLabel.setStyle("-fx-text-fill: green;");
            } catch (IOException ex) {
                statusLabel.setText("Error saving file!");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        });

        // Show Summary logic
        summaryButton.setOnAction(e -> {
            StringBuilder result = new StringBuilder();
            double total = 0;

            try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|");

                    if (parts.length >= 2) {
                        String category = parts[0];
                        double amount = Double.parseDouble(parts[1]);
                        String note = parts.length >= 3 ? parts[2] : "";

                        total += amount;

                        result.append(category)
                                .append(" --- $")
                                .append(String.format("%.2f", amount));

                        if (!note.isEmpty()) {
                            result.append(" (").append(note).append(")");
                        }

                        result.append("\n");
                    }
                }

                result.append("Total: $").append(String.format("%.2f", total));
                summaryArea.setText(result.toString());

            } catch (IOException ex) {
                summaryArea.setText("No data found.");
            }
        });

        // Clear fields
        clearButton.setOnAction(e -> {
            categoryField.clear();
            amountField.clear();
            noteField.clear();
            statusLabel.setText("");
        });

        // Main layout
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        root.getChildren().addAll(
                grid,
                buttonBox,
                statusLabel,
                summaryArea
        );

        Scene scene = new Scene(root, 460, 420);
        stage.setTitle("Expense Tracker");
        stage.setScene(scene);
        stage.show();
    }


}