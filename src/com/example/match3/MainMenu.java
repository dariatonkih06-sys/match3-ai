package com.example.match3;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class MainMenu {
    private Stage primaryStage;

    public MainMenu(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void show() {
        VBox layout = new VBox(30);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: linear-gradient(to bottom right, #667eea, #764ba2);");

        Label titleLabel = new Label("Три в ряд");
        titleLabel.setFont(Font.font(36));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setStyle("-fx-effect: dropshadow(one-pass-box, black, 5, 0, 2, 2);");

        Button startBtn = createMenuButton("Начать игру");
        Button exitBtn = createMenuButton("Выйти");

        startBtn.setOnAction(e -> showLevelSelect());
        exitBtn.setOnAction(e -> primaryStage.close());

        layout.getChildren().addAll(titleLabel, startBtn, exitBtn);

        Scene scene = new Scene(layout, 900, 650);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font(20));
        button.setStyle("-fx-padding: 15 40; -fx-background-color: #2196F3; -fx-text-fill: white; -fx-background-radius: 10;");
        button.setPrefWidth(200);
        return button;
    }

    private void showLevelSelect() {
        LevelSelect levelSelect = new LevelSelect(primaryStage);
        levelSelect.show();
    }
}