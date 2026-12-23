package com.example.match3;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class CustomLevelDialog {
    @FunctionalInterface
    public interface CustomStartCallback {
        void onStart(int targetScore, int wallsCount, boolean infiniteMode);
    }

    private final Stage owner;
    private final CustomStartCallback callback;

    public CustomLevelDialog(Stage owner, CustomStartCallback callback) {
        this.owner = owner;
        this.callback = callback;
    }

    public void show() {
        Stage dialog = new Stage();
        dialog.setTitle("Настройка кастомного уровня");
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(owner);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: linear-gradient(to bottom right, #8E44AD, #3498DB);");

        Label title = new Label("Настройка кастомного уровня");
        title.setFont(Font.font(20));
        title.setTextFill(Color.WHITE);

        TextField scoreField = new TextField("1000");
        scoreField.setPrefWidth(100);
        HBox scoreBox = row("Целевой счет:", scoreField);

        TextField wallsField = new TextField("5");
        wallsField.setPrefWidth(100);
        HBox wallsBox = row("Заблокированные плитки:", wallsField);

        CheckBox infiniteCheck = new CheckBox("Бесконечный режим");
        infiniteCheck.setTextFill(Color.WHITE);

        Button startBtn = new Button("Начать игру");
        startBtn.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white; -fx-padding: 10 20;");
        Button cancelBtn = new Button("Отмена");
        cancelBtn.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-padding: 10 20;");
        cancelBtn.setOnAction(e -> dialog.close());

        startBtn.setOnAction(e -> {
            try {
                int target = Math.max(100, Integer.parseInt(scoreField.getText()));
                int walls = Math.min(30, Math.max(0, Integer.parseInt(wallsField.getText())));
                dialog.close();
                callback.onStart(target, walls, infiniteCheck.isSelected());
            } catch (NumberFormatException ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Пожалуйста, введите корректные числовые значения.");
                alert.setTitle("Ошибка");
                alert.setHeaderText(null);
                alert.showAndWait();
            }
        });

        HBox buttons = new HBox(15, startBtn, cancelBtn);
        buttons.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(title, scoreBox, wallsBox, infiniteCheck, buttons);

        dialog.setScene(new Scene(layout, 600, 400));
        dialog.showAndWait();
    }

    private HBox row(String text, TextField field) {
        Label lbl = new Label(text);
        lbl.setTextFill(Color.WHITE);
        HBox box = new HBox(10, lbl, field);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}