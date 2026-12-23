package com.example.match3;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LevelSelect {

    private final Stage primaryStage;

    public LevelSelect(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void show() {
        Label titleLabel = new Label("Выбор уровня");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Button level1Btn = new Button("Уровень 1 (1000 очков)");
        level1Btn.setPrefWidth(220);
        level1Btn.setOnAction(e -> startGame(1));

        Button level2Btn = new Button("Уровень 2 (2000 очков)");
        level2Btn.setPrefWidth(220);
        level2Btn.setOnAction(e -> startGame(2));

        Button level3Btn = new Button("Уровень 3 (3000 очков)");
        level3Btn.setPrefWidth(220);
        level3Btn.setOnAction(e -> startGame(3));

        Button customBtn = new Button("Свой уровень");
        customBtn.setPrefWidth(220);
        customBtn.setOnAction(actionEvent -> {
            CustomLevelDialog dialog = new CustomLevelDialog(primaryStage, (score, wallCount, infiniteMode) ->
                    new GameBoard(primaryStage, new GameLevel(score, wallCount, infiniteMode)).show());
            dialog.show();
        });

        Button backBtn = new Button("Назад в меню");
        backBtn.setPrefWidth(220);
        backBtn.setOnAction(actionEvent -> {
            MainMenu menu = new MainMenu(primaryStage);
            menu.show();
        });

        VBox layout = new VBox(12, titleLabel, level1Btn, level2Btn, level3Btn, customBtn, backBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(24));

        Scene scene = new Scene(layout, 900, 650);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Выбор уровня");
        primaryStage.show();
    }

    private void startGame(int difficulty) {
        int targetScore = switch (difficulty) {
            case 2 -> 2000;
            case 3 -> 3000;
            default -> 1000;
        };
        new GameBoard(primaryStage, targetScore, difficulty).show();
    }
}
