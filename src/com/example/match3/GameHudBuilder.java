package com.example.match3;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.io.InputStream;

public class GameHudBuilder {
    private final GameLevel level;
    private final int maxMoves;
    private Label scoreLabel;
    private Label movesLabel;
    private HBox livesContainer;

    public GameHudBuilder(GameLevel level, int maxMoves) {
        this.level = level;
        this.maxMoves = maxMoves;
    }

    public VBox buildRoot(GridPane gridPane, int lives, Runnable onBackToMenu) {
        VBox root = new VBox(10);
        root.setAlignment(Pos.CENTER);
        applyBackground(root);
        root.getChildren().addAll(buildTopPanel(lives), gridPane, buildBottomPanel(onBackToMenu));
        return root;
    }

    private void applyBackground(VBox root) {
        try (InputStream stream = getClass().getResourceAsStream(level.getBackgroundPath())) {
            if (stream != null) {
                BackgroundImage bg = new BackgroundImage(new Image(stream), BackgroundRepeat.NO_REPEAT,
                        BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, BackgroundSize.DEFAULT);
                root.setBackground(new Background(bg));
                return;
            }
        } catch (Exception ignored) {}
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #1e3c72, #2a5298);");
    }

    private HBox buildTopPanel(int lives) {
        HBox top = new HBox(20);
        top.setPadding(new Insets(15));
        top.setAlignment(Pos.CENTER);
        top.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-background-radius: 0 0 15 15;");

        livesContainer = buildLivesBox(lives);
        top.getChildren().addAll(buildScoreBox(), livesContainer, buildTargetBox());
        if (level.getDifficulty() != 4) top.getChildren().add(buildMovesBox());
        return top;
    }

    private VBox buildScoreBox() {
        Label title = styledLabel("СЧЕТ", 14, Color.WHITE);
        scoreLabel = styledLabel("0", 28, Color.GOLD);
        scoreLabel.setStyle("-fx-padding: 5 15 5 15; -fx-background-color: rgba(255,215,0,0.2); -fx-background-radius: 10;");
        return wrap(Pos.CENTER_LEFT, title, scoreLabel);
    }

    private HBox buildLivesBox(int lives) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10));
        HBox hearts = new HBox(5);
        hearts.setAlignment(Pos.CENTER);
        for (int i = 0; i < 3; i++) hearts.getChildren().add(createHeart(i < lives));
        box.getChildren().addAll(styledLabel("ЖИЗНИ", 14, Color.WHITE), hearts);
        return box;
    }

    public StackPane createHeart(boolean active) {
        StackPane heart = new StackPane();
        heart.setPrefSize(40, 35);
        Region shape = new Region();
        shape.setPrefSize(35, 32);
        String grad = active ? "#FF6B6B, #FF4757" : "#666666, #444444";
        shape.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 50%, " + grad + "); " +
                "-fx-shape: 'M12,21.35L10.55,20.03C5.4,15.36 2,12.28 2,8.5C2,5.42 4.42,3 7.5,3C9.24,3 10.91,3.81 12,5.09C13.09,3.81 14.76,3 16.5,3C19.58,3 22,5.42 22,8.5C22,12.28 18.6,15.36 13.45,20.04L12,21.35Z';");
        heart.getChildren().add(shape);
        return heart;
    }

    private VBox buildTargetBox() {
        Label title = styledLabel("ЦЕЛЬ", 14, Color.WHITE);
        String text = level.isInfiniteMode() ? "БЕСКОНЕЧНЫЙ РЕЖИМ" : (level.getTargetScore() + " очков");
        Label target = styledLabel(text, 20, level.isInfiniteMode() ? Color.LIGHTGREEN : Color.LIGHTBLUE);
        target.setStyle("-fx-padding: 8 20 8 20; -fx-background-color: rgba(30,144,255,0.2); -fx-background-radius: 15;");
        return wrap(Pos.CENTER_RIGHT, title, target);
    }

    private VBox buildMovesBox() {
        Label title = styledLabel("ХОДЫ", 14, Color.WHITE);
        movesLabel = styledLabel(level.isInfiniteMode() ? "∞" : ("0 / " + maxMoves), 20, Color.LIGHTGREEN);
        movesLabel.setStyle("-fx-padding: 5 15 5 15; -fx-background-color: rgba(50,205,50,0.2); -fx-background-radius: 10;");
        return wrap(Pos.CENTER, title, movesLabel);
    }

    private HBox buildBottomPanel(Runnable onBackToMenu) {
        Button backBtn = new Button("В главное меню");
        backBtn.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 10 25; " +
                "-fx-background-color: linear-gradient(to bottom, #6A5ACD, #483D8B); -fx-text-fill: white; -fx-background-radius: 15;");
        backBtn.setOnAction(e -> onBackToMenu.run());
        HBox bottom = new HBox(backBtn);
        bottom.setPadding(new Insets(15));
        bottom.setAlignment(Pos.CENTER);
        bottom.setStyle("-fx-background-color: rgba(0,0,0,0.3);");
        return bottom;
    }

    private Label styledLabel(String text, int size, Color color) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, size));
        lbl.setTextFill(color);
        return lbl;
    }

    private VBox wrap(Pos align, Label a, Label b) {
        VBox box = new VBox(5, a, b);
        box.setAlignment(align);
        box.setPadding(new Insets(0, 20, 0, 20));
        return box;
    }

    public void updateScore(int score) { scoreLabel.setText(String.valueOf(score)); }

    public void updateLives(int lives) {
        HBox hearts = (HBox) livesContainer.getChildren().get(1);
        hearts.getChildren().clear();
        for (int i = 0; i < 3; i++) hearts.getChildren().add(createHeart(i < lives));
    }

    public HBox getLivesContainer() { return livesContainer; }

    public void updateMoves(int moves) {
        if (level.getDifficulty() == 4 || movesLabel == null) return;
        movesLabel.setText(level.isInfiniteMode() ? "∞" : (moves + " / " + maxMoves));
        if (!level.isInfiniteMode() && moves > maxMoves * 0.9) movesLabel.setTextFill(Color.RED);
        else if (!level.isInfiniteMode() && moves > maxMoves * 0.8) movesLabel.setTextFill(Color.ORANGE);
    }
}