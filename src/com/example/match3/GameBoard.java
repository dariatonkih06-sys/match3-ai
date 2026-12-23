package com.example.match3;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class GameBoard extends BorderPane {

    private static final int ROWS = 8;
    private static final int COLS = 8;
    private static final int CELL_SIZE = 56;
    private static final Color[] PALETTE = {
            Color.web("#ef476f"), // красный
            Color.web("#118ab2"), // синий
            Color.web("#06d6a0"), // зелёный
            Color.web("#ffd166"), // жёлтый
            Color.web("#9b5de5")  // фиолетовый
    };

    private final Stage stage;
    private final GameLevel level;
    private final Random random = new Random();

    private final int[][] grid = new int[ROWS][COLS];
    private final StackPane[][] cells = new StackPane[ROWS][COLS];
    private final GridPane gridPane = new GridPane();

    private final Label scoreLabel = new Label();
    private final Label movesLabel = new Label();
    private final Label statusLabel = new Label("Кликни на плитку, затем на соседнюю (вверх/вниз/влево/вправо)");

    private boolean infiniteMode = false;
    private int targetScore = 1000;
    private int score = 0;
    private int movesLeft = 20;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private boolean finished = false;

    public GameBoard(Stage stage, GameLevel level) {
        this.stage = stage;
        this.level = level;
        initGame();
    }

    public GameBoard(Stage stage, int targetScore, int difficulty) {
        this.stage = stage;
        this.level = new GameLevel(targetScore, difficulty);
        initGame();
    }

    private void initGame() {
        infiniteMode = (level != null) && level.isInfiniteMode();
        targetScore = (level != null) ? level.getTargetScore() : 1000;
        int diff = (level != null) ? level.getDifficulty() : 1;
        movesLeft = Math.max(12, 24 - (diff - 1) * 3);

        setPadding(new Insets(20));
        setStyle("-fx-background-color: #1b1f2a;");

        scoreLabel.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold;");
        movesLabel.setStyle("-fx-text-fill: #ffd166; -fx-font-size: 17px; -fx-font-weight: bold;");

        String targetText = infiniteMode ? "Режим: Бесконечный" : ("Цель: " + targetScore);
        Label targetLabel = new Label(targetText);
        targetLabel.setStyle("-fx-text-fill: #b8c4d4; -fx-font-size: 16px;");

        Button restartBtn = new Button("Заново");
        restartBtn.setOnAction(e -> new GameBoard(stage, level).show());

        Button menuBtn = new Button("В меню");
        menuBtn.setOnAction(e -> new MainMenu(stage).show());

        HBox topBar = new HBox(24, scoreLabel, movesLabel, targetLabel, restartBtn, menuBtn);
        topBar.setAlignment(Pos.CENTER);
        topBar.setPadding(new Insets(0, 0, 16, 0));
        setTop(topBar);

        gridPane.setHgap(5);
        gridPane.setVgap(5);
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setStyle("-fx-background-color: #252b3b; -fx-padding: 14; -fx-background-radius: 12;");
        setCenter(gridPane);

        statusLabel.setStyle("-fx-text-fill: #d0d8e5; -fx-font-size: 14px;");
        HBox bottomBar = new HBox(statusLabel);
        bottomBar.setAlignment(Pos.CENTER);
        bottomBar.setPadding(new Insets(14, 0, 0, 0));
        setBottom(bottomBar);

        fillInitialBoard();
        buildGridUi();
        updateHud();
    }

    private void fillInitialBoard() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                int colorIdx;
                do {
                    colorIdx = random.nextInt(PALETTE.length);
                } while (causesInitialMatch(r, c, colorIdx));
                grid[r][c] = colorIdx;
            }
        }
    }

    private boolean causesInitialMatch(int r, int c, int colorIdx) {
        if (c >= 2 && grid[r][c - 1] == colorIdx && grid[r][c - 2] == colorIdx) {
            return true;
        }return r >= 2 && grid[r - 1][c] == colorIdx && grid[r - 2][c] == colorIdx;
    }

    private void buildGridUi() {
        gridPane.getChildren().clear();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                final int row = r;
                final int col = c;
                StackPane cell = new StackPane();
                cell.setPrefSize(CELL_SIZE, CELL_SIZE);
                cell.setOnMouseClicked(e -> handleCellClick(row, col));
                cells[r][c] = cell;
                gridPane.add(cell, c, r);
                renderCell(row, col);
            }
        }
    }

    private void renderCell(int r, int c) {
        StackPane cell = cells[r][c];
        cell.getChildren().clear();

        Rectangle rect = new Rectangle(CELL_SIZE - 6, CELL_SIZE - 6);
        rect.setArcWidth(14);
        rect.setArcHeight(14);
        rect.setFill(PALETTE[grid[r][c]]);
        cell.getChildren().add(rect);

        if (r == selectedRow && c == selectedCol) {
            cell.setStyle("-fx-border-color: #ffffff; -fx-border-width: 3; -fx-border-radius: 10; -fx-background-color: rgba(255,255,255,0.15); -fx-background-radius: 10;");
        } else {
            cell.setStyle("-fx-border-color: transparent; -fx-border-width: 3;");
        }
    }

    private void handleCellClick(int r, int c) {
        if (finished || (!infiniteMode && movesLeft <= 0)) {
            return;
        }

        if (selectedRow == -1) {
            selectedRow = r;
            selectedCol = c;
            renderCell(r, c);
            statusLabel.setText("Выбрана клетка (" + (r + 1) + ", " + (c + 1) + ") — выбери соседнюю");
            return;
        }

        int prevR = selectedRow;
        int prevC = selectedCol;
        selectedRow = -1;
        selectedCol = -1;

        if (prevR == r && prevC == c) {
            renderCell(r, c);
            statusLabel.setText("Выбор снят");
            return;
        }

        int dist = Math.abs(prevR - r) + Math.abs(prevC - c);
        if (dist != 1) {
            selectedRow = r;
            selectedCol = c;
            renderCell(prevR, prevC);
            renderCell(r, c);
            statusLabel.setText("Нужно выбрать соседнюю клетку — выделение перенесено");
            return;
        }

        swap(prevR, prevC, r, c);
        Set<Long> matched = findMatches();

        if (matched.isEmpty()) {
            swap(prevR, prevC, r, c);
            renderCell(prevR, prevC);
            renderCell(r, c);
            statusLabel.setText("Нет линии из 3+ — плитки вернулись обратно (ход не потрачен)");
            return;
        }

        if (!infiniteMode) {
            movesLeft--;
        }
        int gained = resolveMatches(matched);
        updateHud();
        statusLabel.setText("Отлично! Собрано совпадений, +" + gained + " очков");
        checkEndConditions();
    }

    private void swap(int r1, int c1, int r2, int c2) {
        int tmp = grid[r1][c1];
        grid[r1][c1] = grid[r2][c2];
        grid[r2][c2] = tmp;
    }

    private Set<Long> findMatches() {
        Set<Long> result = new HashSet<>();

        for (int r = 0; r < ROWS; r++) {
            int run = 1;
            for (int c = 1; c <= COLS; c++) {
                if (c < COLS && grid[r][c] == grid[r][c - 1]) {
                    run++;
                } else {
                    if (run >= 3) {
                        for (int k = c - run; k < c; k++) {
                            result.add(key(r, k));
                        }
                    }
                    run = 1;
                }
            }
        }

        for (int c = 0; c < COLS; c++) {
            int run = 1;
            for (int r = 1; r <= ROWS; r++) {
                if (r < ROWS && grid[r][c] == grid[r - 1][c]) {
                    run++;
                } else {
                    if (run >= 3) {
                        for (int k = r - run; k < r; k++) {
                            result.add(key(k, c));
                        }
                    }
                    run = 1;
                }
            }
        }

        return result;
    }

    private int resolveMatches(Set<Long> matched) {
        int totalGained = 0;
        while (!matched.isEmpty()) {
            int gained = matched.size() * 60;
            score += gained;
            totalGained += gained;

            for (long k : matched) {
                int r = (int) (k >> 32);
                int c = (int) k;
                grid[r][c] = -1;
            }

            for (int c = 0; c < COLS; c++) {int writeRow = ROWS - 1;
                for (int r = ROWS - 1; r >= 0; r--) {
                    if (grid[r][c] != -1) {
                        grid[writeRow][c] = grid[r][c];
                        if (writeRow != r) {
                            grid[r][c] = -1;
                        }
                        writeRow--;
                    }
                }
                for (int r = writeRow; r >= 0; r--) {
                    grid[r][c] = random.nextInt(PALETTE.length);
                }
            }

            matched = findMatches();
        }

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                renderCell(r, c);
            }
        }
        return totalGained;
    }

    private long key(int r, int c) {
        return (((long) r) << 32) | (c & 0xffffffffL);
    }

    private void updateHud() {
        scoreLabel.setText("Очки: " + score);
        movesLabel.setText(infiniteMode ? "Ходы: ∞" : ("Ходы: " + movesLeft));
    }

    private void checkEndConditions() {
        if (infiniteMode) {
            return;
        }
        if (score >= targetScore) {
            finished = true;
            openGameOver(true, score);
        } else if (movesLeft <= 0) {
            finished = true;
            openGameOver(false, score);
        }
    }

    public void openGameOver(boolean won, int currentScore) {
        GameOverDialog.show(
                stage,
                won,
                currentScore,
                () -> new GameBoard(stage, level).show(),
                () -> new MainMenu(stage).show()
        );
    }

    public void show() {
        if (stage == null) {
            return;
        }
        Scene scene = new Scene(this, 900, 650);
        stage.setScene(scene);
        stage.setTitle("Match-3");
        stage.centerOnScreen();
        stage.show();
    }
}