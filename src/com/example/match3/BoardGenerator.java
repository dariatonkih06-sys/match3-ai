package com.example.match3;

import javafx.scene.layout.GridPane;
import java.util.*;

public class BoardGenerator {
    private final GameLevel level;
    private final int boardSize;
    private final int tileSize;
    private final MatchFinder matchFinder;

    public BoardGenerator(GameLevel level, int boardSize, int tileSize, MatchFinder matchFinder) {
        this.level = level;
        this.boardSize = boardSize;
        this.tileSize = tileSize;
        this.matchFinder = matchFinder;
    }

    public void populateBoard(ImageTile[][] board, GridPane gridPane, java.util.function.Consumer<ImageTile> handlerSetup) {
        int attempts = 0;
        do {
            attempts++;
            gridPane.getChildren().clear();
            for (int row = 0; row < boardSize; row++) {
                for (int col = 0; col < boardSize; col++) {
                    ImageTile tile = createTileWithoutMatches(board, row, col);
                    handlerSetup.accept(tile);
                    board[row][col] = tile;
                    gridPane.add(tile, col, row);
                }
            }
        } while (!matchFinder.findAllMatches(board).isEmpty() && attempts < 100);

        addWalls(board, gridPane);
        addSuperTiles(board);
    }

    private ImageTile createTileWithoutMatches(ImageTile[][] board, int row, int col) {
        List<TileType> possible = new ArrayList<>();
        for (TileType type : TileType.values()) {
            if (type != TileType.BOMB && type != TileType.ROCKET) possible.add(type);
        }
        for (int i = 0; i < 10; i++) {
            TileType candidate = possible.get((int) (Math.random() * possible.size()));
            if (!wouldCreateMatch(board, row, col, candidate)) {
                return new ImageTile(tileSize, candidate, row, col);
            }
        }
        return new ImageTile(tileSize, TileType.getRandomType(), row, col);
    }

    private boolean wouldCreateMatch(ImageTile[][] board, int row, int col, TileType type) {
        if (col >= 2 && sameType(board[row][col - 1], type) && sameType(board[row][col - 2], type)) return true;
        if (col <= boardSize - 3 && sameType(board[row][col + 1], type) && sameType(board[row][col + 2], type)) return true;
        if (row >= 2 && sameType(board[row - 1][col], type) && sameType(board[row - 2][col], type)) return true;
        if (row <= boardSize - 3 && sameType(board[row + 1][col], type) && sameType(board[row + 2][col], type)) return true;
        return false;
    }

    private boolean sameType(ImageTile tile, TileType type) {
        return tile != null && !tile.isWall() && tile.getType() == type;
    }

    private void addWalls(ImageTile[][] board, GridPane gridPane) {
        Random rand = new Random();
        int placed = 0;
        while (placed < level.getWallsCount()) {
            int r = rand.nextInt(boardSize);
            int c = rand.nextInt(boardSize);
            if (board[r][c] != null && !board[r][c].isWall()) {
                ImageTile wall = new ImageTile(tileSize, r, c);
                board[r][c] = wall;
                gridPane.getChildren().removeIf(n -> GridPane.getRowIndex(n) == r && GridPane.getColumnIndex(n) == c);
                gridPane.add(wall, c, r);
                placed++;
            }
        }
    }

    private void addSuperTiles(ImageTile[][] board) {
        Random rand = new Random();
        double prob = level.getSuperTileProbability();
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                if (board[r][c] == null || board[r][c].isWall()) continue;
                if (rand.nextDouble() < prob) {
                    TileType original = board[r][c].getType();
                    TileType superType = rand.nextBoolean() ? TileType.BOMB : TileType.ROCKET;
                    board[r][c].setType(superType);
                    if (!matchFinder.findAllMatches(board).isEmpty()) {
                        board[r][c].setType(original);
                    }
                }
            }
        }
    }
}