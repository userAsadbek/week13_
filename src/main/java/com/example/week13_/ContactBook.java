package com.example.week13_;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ContactBook extends Application {

    private Stage stage;
    private Scene sceneList, sceneAdd;
    private ListView<String> contactListView = new ListView<>();
    private Label errorLabel = new Label();
    private final String FILE_NAME = "contacts.txt";

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;


        createSceneList();
        createSceneAdd();

        loadContacts();

        primaryStage.setTitle("Mini Contact Book");
        primaryStage.setScene(sceneList);
        primaryStage.show();
    }


    private void createSceneList() {
        Button btnAdd = new Button("Add New");
        Button btnDelete = new Button("Delete Selected");
        Button btnRefresh = new Button("Refresh");

        btnAdd.setOnAction(e -> stage.setScene(sceneAdd));
        btnRefresh.setOnAction(e -> loadContacts());
        btnDelete.setOnAction(e -> deleteSelected());

        HBox controls = new HBox(10, btnAdd, btnDelete, btnRefresh);
        controls.setAlignment(Pos.CENTER);

        VBox layout = new VBox(15, new Label("My Contacts"), contactListView, controls, errorLabel);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);

        sceneList = new Scene(layout, 480, 380);
    }


    private void createSceneAdd() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.setAlignment(Pos.CENTER);

        TextField nameIn = new TextField();
        TextField phoneIn = new TextField();
        TextField emailIn = new TextField();

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameIn, 1, 0);
        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phoneIn, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailIn, 1, 2);

        Button btnSave = new Button("Save");
        Button btnCancel = new Button("Cancel");

        btnSave.setOnAction(e -> {
            if (nameIn.getText().isEmpty() || phoneIn.getText().isEmpty() || emailIn.getText().isEmpty()) {
                errorLabel.setText("All fields are required!");
            } else {
                saveContact(nameIn.getText(), phoneIn.getText(), emailIn.getText());
                nameIn.clear(); phoneIn.clear(); emailIn.clear();
                loadContacts();
                stage.setScene(sceneList);
            }
        });

        btnCancel.setOnAction(e -> stage.setScene(sceneList));

        HBox controls = new HBox(10, btnSave, btnCancel);
        controls.setAlignment(Pos.CENTER);

        VBox layout = new VBox(20, new Label("Add New Contact"), grid, controls);
        layout.setAlignment(Pos.CENTER);

        sceneAdd = new Scene(layout, 480, 380);
    }



    private void loadContacts() {
        ObservableList<String> displayList = FXCollections.observableArrayList();
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) file.createNewFile();

            List<String> lines = Files.readAllLines(Paths.get(FILE_NAME));
            for (String line : lines) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    displayList.add(parts[0] + " --- " + parts[1] + "@" + parts[2]);
                }
            }
            contactListView.setItems(displayList);
            errorLabel.setText("");
        } catch (IOException e) {
            errorLabel.setText("Error loading contacts: " + e.getMessage());
        }
    }

    private void saveContact(String name, String phone, String email) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            writer.write(name + "|" + phone + "|" + email);
            writer.newLine();
        } catch (IOException e) {
            errorLabel.setText("Error saving contact.");
        }
    }

    private void deleteSelected() {
        int selectedIdx = contactListView.getSelectionModel().getSelectedIndex();
        if (selectedIdx == -1) return;

        try {
            List<String> lines = Files.readAllLines(Paths.get(FILE_NAME));
            lines.remove(selectedIdx);
            Files.write(Paths.get(FILE_NAME), lines);
            loadContacts();
        } catch (IOException e) {
            errorLabel.setText("Error deleting contact.");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}