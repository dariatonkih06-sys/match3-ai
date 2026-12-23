package com.example.match3;

import javafx.animation.PauseTransition;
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
import javafx.util.Duration;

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
    private final AiMoveAdvisor aiAdvisor = new AiMoveAdvisor();

    private final int[][] grid = new int[ROWS][COLS];
    private final boolean[][] blocked = new boolean[ROWS][COLS];
    private final StackPane[][] cells = new StackPane[ROWS][COLS];
    private final GridPane gridPane = new GridPane();

    private final Label scoreLabel = new Label();
    private final Label movesLabel = new Label();
    private final Label statusLabel = new Label("Кликни на плитку, затем на соседнюю (вверх/вниз/влево/вправо)");

    private PauseTransition hintClearTimer;

    private boolean infiniteMode = false;
    private int targetScore = 1000;
    private int blocksCount = 0;
    private int score = 0;
    private int movesLeft = 20;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private int hintR1 = -1;
    private int hintC1 = -1;
    private int hintR2 = -1;
    private int hintC2 = -1;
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
        blocksCount = (level != null) ? Math.min(20, Math.max(0, level.getWallsCount())) : 0;
        movesLeft = Math.max(12, 24 - (diff - 1) * 3);

        setPadding(new Insets(20));
        setStyle("-fx-background-color: #1b1f2a;");

        scoreLabel.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold;");
        movesLabel.setStyle("-fx-text-fill: #ffd166; -fx-font-size: 17px; -fx-font-weight: bold;");

        String targetText = infiniteMode ? "Режим: Бесконечный" : ("Цель: " + targetScore);
        Label targetLabel = new Label(targetText);
        targetLabel.setStyle("-fx-text-fill: #b8c4d4; -fx-font-size: 16px;");

        Label blocksLabel = new Label("Блоки: " + blocksCount);
        blocksLabel.setStyle("-fx-text-fill: #9aa7b8; -fx-font-size: 15px;");

        Button hintBtn = new Button("Подсказка");
        hintBtn.setOnAction(e -> showAiHint());

        Button autoBtn = new Button("Автоход");
        autoBtn.setOnAction(e -> stepAutoMove());

        Button restartBtn = new Button("Заново");
        restartBtn.setOnAction(e -> new GameBoard(stage, level).show());

        Button menuBtn = new Button("В меню");
        menuBtn.setOnAction(e -> new MainMenu(stage).show());

        HBox topBar = new HBox(12, scoreLabel, movesLabel, targetLabel, blocksLabel, hintBtn, autoBtn, restartBtn, menuBtn);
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

        placeBlocks();
        fillInitialBoard();
        buildGridUi();
        updateHud();
    }

    private void placeBlocks() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                blocked[r][c] = false;
            }
        }
        int placed = 0;
        int guard = 0;
        while (placed < blocksCount && guard < ROWS * COLS * 10) {
            int r = random.nextInt(ROWS);
            int c = random.nextInt(COLS);
            if (!blocked[r][c]) {
                blocked[r][c] = true;
                placed++;
            }
            guard++;
        }
        blocksCount = placed;
    }

    private void showAiHint() {
        if (finished || (!infiniteMode && movesLeft <= 0)) {
            return;
        }
        AiMoveAdvisor.Move best = aiAdvisor.findBestMove(grid, blocked);
        if (best == null) {
            statusLabel.setText("ИИ не нашёл доступных ходов на поле");
            return;
        }

        clearHint();
        hintR1 = best.r1();
        hintC1 = best.c1();
        hintR2 = best.r2();
        hintC2 = best.c2();
        renderCell(hintR1, hintC1);
        renderCell(hintR2, hintC2);

        statusLabel.setText("ИИ-подсказка: (" + (hintR1 + 1) + "," + (hintC1 + 1) + ") ↔ ("
                + (hintR2 + 1) + "," + (hintC2 + 1) + ") — " + best.reason());

        hintClearTimer = new PauseTransition(Duration.seconds(2.5));
        hintClearTimer.setOnFinished(ev -> clearHint());
        hintClearTimer.play();
    }

    private void clearHint() {
        if (hintClearTimer != null) {
            hintClearTimer.stop();
            hintClearTimer = null;
        }
        int r1 = hintR1, c1 = hintC1, r2 = hintR2, c2 = hintC2;
        hintR1 = hintC1 = hintR2 = hintC2 = -1;
        if (inBounds(r1, c1)) renderCell(r1, c1);
        if (inBounds(r2, c2)) renderCell(r2, c2);
    }

    private boolean inBounds(int r, int c) {
        return r >= 0 && r < ROWS && c >= 0 && c < COLS;
    }

    private void stepAutoMove() {
        if (finished || (!infiniteMode && movesLeft <= 0)) {
            return;
        }

        AiMoveAdvisor.Move best = aiAdvisor.findBestMove(grid, blocked);
        if (best == null) {
            statusLabel.setText("Автоход: нет доступных совпадений");
            return;
        }

        clearHint();
        selectedRow = -1;
        selectedCol = -1;

        swap(best.r1(), best.c1(), best.r2(), best.c2());
        Set<Long> matched = findMatches();
        if (matched.isEmpty()) {
            swap(best.r1(), best.c1(), best.r2(), best.c2());
            return;
        }

        if (!infiniteMode) {
            movesLeft--;
        }
        int gained = resolveMatches(matched);
        updateHud();
        statusLabel.setText("Автоход: +" + gained + " очков (" + best.reason() + ")");
        checkEndConditions();
    }

    private void fillInitialBoard() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (blocked[r][c]) {
                    grid[r][c] = -2;
                    continue;
                }
                int colorIdx;
                int tries = 0;
                do {
                    colorIdx = random.nextInt(PALETTE.length);
                    tries++;
                } while (causesInitialMatch(r, c, colorIdx) && tries < 40);
                grid[r][c] = colorIdx;
            }
        }
    }

    private boolean causesInitialMatch(int r, int c, int colorIdx) {
        if (c >= 2 && !blocked[r][c - 1] && !blocked[r][c - 2]
                && grid[r][c - 1] == colorIdx && grid[r][c - 2] == colorIdx) {
            return true;
        }
        return r >= 2 && !blocked[r - 1][c] && !blocked[r - 2][c]
                && grid[r - 1][c] == colorIdx && grid[r - 2][c] == colorIdx;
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

        if (blocked[r][c]) {
            Rectangle rect = new Rectangle(CELL_SIZE - 6, CELL_SIZE - 6);
            rect.setArcWidth(12);
            rect.setArcHeight(12);
            rect.setFill(Color.web("#14171f"));
            rect.setStroke(Color.web("#4c5568"));
            rect.setStrokeWidth(1.5);

            Label mark = new Label("×");
            mark.setStyle("-fx-text-fill: #6c778c; -fx-font-size: 20px; -fx-font-weight: bold;");

            cell.getChildren().addAll(rect, mark);
            cell.setStyle("-fx-border-color: transparent; -fx-border-width: 3;");
            return;
        }

        int colorIdx = Math.max(0, Math.min(PALETTE.length - 1, grid[r][c]));
        Rectangle rect = new Rectangle(CELL_SIZE - 6, CELL_SIZE - 6);
        rect.setArcWidth(14);
        rect.setArcHeight(14);
        rect.setFill(PALETTE[colorIdx]);
        cell.getChildren().add(rect);

        boolean isHint = (r == hintR1 && c == hintC1) || (r == hintR2 && c == hintC2);
        if (r == selectedRow && c == selectedCol) {
            cell.setStyle("-fx-border-color: #ffffff; -fx-border-width: 3; -fx-border-radius: 10; -fx-background-color: rgba(255,255,255,0.15); -fx-background-radius: 10;");
        } else if (isHint) {
            cell.setStyle("-fx-border-color: #00f5d4; -fx-border-width: 3; -fx-border-radius: 10; -fx-background-color: rgba(0,245,212,0.22); -fx-background-radius: 10;");
        } else {
            cell.setStyle("-fx-border-color: transparent; -fx-border-width: 3;");
        }
    }

    private void handleCellClick(int r, int c) {
        if (finished || (!infiniteMode && movesLeft <= 0) || blocked[r][c]) {
            return;
        }
        clearHint();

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
        if (blocked[r1][c1] || blocked[r2][c2]) {
            return;
        }
        int tmp = grid[r1][c1];
        grid[r1][c1] = grid[r2][c2];
        grid[r2][c2] = tmp;
    }

    private Set<Long> findMatches() {
        Set<Long> result = new HashSet<>();

        for (int r = 0; r < ROWS; r++) {
            int run = 0;
            int runColor = -1;
            for (int c = 0; c <= COLS; c++) {
                int val = (c < COLS && !blocked[r][c]) ? grid[r][c] : -1;
                if (val >= 0 && val == runColor) {
                    run++;
                } else {
                    if (run >= 3 && runColor >= 0) {
                        for (int k = c - run; k < c; k++) {
                            result.add(key(r, k));
                        }
                    }
                    runColor = val;
                    run = (val >= 0) ? 1 : 0;
                }
            }
        }

        for (int c = 0; c < COLS; c++) {
            int run = 0;
            int runColor = -1;
            for (int r = 0; r <= ROWS; r++) {
                int val = (r < ROWS && !blocked[r][c]) ? grid[r][c] : -1;
                if (val >= 0 && val == runColor) {
                    run++;
                } else {
                    if (run >= 3 && runColor >= 0) {
                        for (int k = r - run; k < r; k++) {
                            result.add(key(k, c));
                        }
                    }
                    runColor = val;
                    run = (val >= 0) ? 1 : 0;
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
                if (!blocked[r][c]) {
                    grid[r][c] = -1;
                }
            }

            for (int c = 0; c < COLS; c++) {
                int r = ROWS - 1;
                while (r >= 0) {
                    if (blocked[r][c]) {
                        r--;
                        continue;
                    }
                    int segBottom = r;
                    while (r >= 0 && !blocked[r][c]) {
                        r--;
                    }
                    int segTop = r + 1;

                    int writeRow = segBottom;
                    for (int cur = segBottom; cur >= segTop; cur--) {
                        if (grid[cur][c] >= 0) {
                            grid[writeRow][c] = grid[cur][c];
                            if (writeRow != cur) {
                                grid[cur][c] = -1;
                            }
                            writeRow--;
                        }
                    }
                    for (int cur = writeRow; cur >= segTop; cur--) {
                        grid[cur][c] = random.nextInt(PALETTE.length);
                    }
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