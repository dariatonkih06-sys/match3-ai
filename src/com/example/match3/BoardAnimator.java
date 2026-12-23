package com.example.match3;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;
import java.util.*;

public class BoardAnimator {
    private static final Duration SWAP_DURATION   = Duration.millis(200);
    private static final Duration REMOVE_DURATION = Duration.millis(150);
    private static final Duration DROP_DURATION   = Duration.millis(250);
    private static final Duration FILL_DURATION   = Duration.millis(250);

    private final int boardSize;
    private final int tileSize;

    public BoardAnimator(int boardSize, int tileSize) {
        this.boardSize = boardSize;
        this.tileSize = tileSize;
    }

    public void animateSwap(ImageTile t1, ImageTile t2, Runnable onFinish) {
        TranslateTransition tt1 = new TranslateTransition(SWAP_DURATION, t1);
        tt1.setToX(t2.getTranslateX() - t1.getTranslateX());
        tt1.setToY(t2.getTranslateY() - t1.getTranslateY());

        TranslateTransition tt2 = new TranslateTransition(SWAP_DURATION, t2);
        tt2.setToX(t1.getTranslateX() - t2.getTranslateX());
        tt2.setToY(t1.getTranslateY() - t2.getTranslateY());

        ParallelTransition pt = new ParallelTransition(tt1, tt2);
        pt.setOnFinished(e -> {
            t1.setTranslateX(0); t1.setTranslateY(0);
            t2.setTranslateX(0); t2.setTranslateY(0);
            onFinish.run();
        });
        pt.play();
    }

    public void animateRemoval(Set<ImageTile> tiles, Runnable onFinish) {
        if (tiles.isEmpty()) {
            onFinish.run();
            return;
        }
        ParallelTransition pt = new ParallelTransition();
        for (ImageTile tile : tiles) {
            if (tile.getType() == TileType.BOMB) {
                ScaleTransition st = new ScaleTransition(REMOVE_DURATION, tile);
                st.setFromX(1.0); st.setFromY(1.0);
                st.setToX(2.5); st.setToY(2.5);
                st.setAutoReverse(true);
                FadeTransition ft = new FadeTransition(REMOVE_DURATION, tile);
                ft.setFromValue(1.0); ft.setToValue(0.0);
                pt.getChildren().addAll(st, ft);
            } else {
                ScaleTransition st = new ScaleTransition(REMOVE_DURATION, tile);
                st.setToX(0); st.setToY(0);
                pt.getChildren().add(st);
            }
        }
        pt.setOnFinished(e -> onFinish.run());
        pt.play();
    }

    public void animateDrops(List<DropSlot> drops, Runnable onFinish) {
        if (drops.isEmpty()) {
            onFinish.run();
            return;
        }
        ParallelTransition pt = new ParallelTransition();
        for (DropSlot d : drops) {
            TranslateTransition tt = new TranslateTransition(DROP_DURATION, d.tile);
            tt.setByY((d.newRow - d.oldRow) * (tileSize + 2));
            pt.getChildren().add(tt);
        }
        pt.setOnFinished(e -> {
            for (DropSlot d : drops) {
                d.tile.setPosition(d.newRow, d.tile.getCol());
                GridPane.setRowIndex(d.tile, d.newRow);
            }
            onFinish.run();
        });
        pt.play();
    }

    public void animateNewTiles(List<ImageTile> newTiles, Runnable onFinish) {
        if (newTiles.isEmpty()) {
            onFinish.run();
            return;
        }
        for (ImageTile t : newTiles) {
            t.setTranslateY(-boardSize * (tileSize + 2));
        }
        ParallelTransition pt = new ParallelTransition();
        for (ImageTile t : newTiles) {
            TranslateTransition tt = new TranslateTransition(FILL_DURATION, t);
            tt.setToY(0);
            pt.getChildren().add(tt);
        }
        pt.setOnFinished(e -> onFinish.run());
        pt.play();
    }

    public void animateBoardShake(GridPane gridPane, Runnable onFinish) {
        ParallelTransition shake = new ParallelTransition();
        for (Node node : gridPane.getChildren()) {
            if (node instanceof ImageTile tile && !tile.isWall()) {
                TranslateTransition tt = new TranslateTransition(Duration.millis(50), tile);
                tt.setByX(5);
                tt.setAutoReverse(true);
                tt.setCycleCount(6);
                shake.getChildren().add(tt);
            }
        }
        shake.setOnFinished(e -> onFinish.run());
        shake.play();
    }

    public record DropSlot(ImageTile tile, int oldRow, int newRow) {}
}