package com.example.match3;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class GameOverDialog {

    public static void show(Stage owner, boolean won, int score, Runnable onRestart, Runnable onMenu) {
        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setResizable(false);
        dialog.setTitle(won ? "Победа!" : "Игра окончена");

        Label titleLabel = new Label(won ? "Уровень пройден!" : "Ходы или жизни закончились");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label scoreLabel = new Label("Итоговый счёт: " + score);
        scoreLabel.setStyle("-fx-font-size: 16px;");

        Button restartBtn = new Button("Играть снова");
        restartBtn.setPrefWidth(180);
        restartBtn.setOnAction(e -> {
            dialog.close();
            if (onRestart != null) onRestart.run();
        });

        Button menuBtn = new Button("В главное меню");
        menuBtn.setPrefWidth(180);
        menuBtn.setOnAction(e -> {
            dialog.close();
            if (onMenu != null) onMenu.run();
        });

        VBox layout = new VBox(14, titleLabel, scoreLabel, restartBtn, menuBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(24));

        dialog.setScene(new Scene(layout, 300, 220));
        dialog.showAndWait();
    }
}