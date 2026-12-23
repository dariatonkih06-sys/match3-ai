package com.example.match3;

import java.util.*;

public class MatchFinder {
    private final int boardSize;

    public MatchFinder(int boardSize) {
        this.boardSize = boardSize;
    }

    public Set<ImageTile> findAllMatches(ImageTile[][] board) {
        Set<ImageTile> matches = new HashSet<>();
        findHorizontalMatches(board, matches);
        findVerticalMatches(board, matches);
        return matches;
    }

    private void findHorizontalMatches(ImageTile[][] board, Set<ImageTile> matches) {
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize - 2; col++) {
                ImageTile tile = board[row][col];
                if (tile == null || tile.isWall()) continue;
                TileType baseColor = getBaseColor(tile.getType());
                if (baseColor == null) continue;

                List<ImageTile> chain = new ArrayList<>();
                chain.add(tile);
                for (int k = 1; k < boardSize - col; k++) {
                    ImageTile next = board[row][col + k];
                    if (next == null || next.isWall()) break;
                    if (next.getType() == TileType.ROCKET || next.getType() == TileType.BOMB) {
                        chain.add(next);
                    } else if (getBaseColor(next.getType()) == baseColor) {
                        chain.add(next);
                    } else {
                        break;
                    }
                }
                if (chain.size() >= 3) matches.addAll(chain);
            }
        }
    }

    private void findVerticalMatches(ImageTile[][] board, Set<ImageTile> matches) {
        for (int col = 0; col < boardSize; col++) {
            for (int row = 0; row < boardSize - 2; row++) {
                ImageTile tile = board[row][col];
                if (tile == null || tile.isWall()) continue;
                TileType baseColor = getBaseColor(tile.getType());
                if (baseColor == null) continue;

                List<ImageTile> chain = new ArrayList<>();
                chain.add(tile);
                for (int k = 1; k < boardSize - row; k++) {
                    ImageTile next = board[row + k][col];
                    if (next == null || next.isWall()) break;
                    if (next.getType() == TileType.ROCKET || next.getType() == TileType.BOMB) {
                        chain.add(next);
                    } else if (getBaseColor(next.getType()) == baseColor) {
                        chain.add(next);
                    } else {
                        break;
                    }
                }
                if (chain.size() >= 3) matches.addAll(chain);
            }
        }
    }

    private TileType getBaseColor(TileType type) {
        return (type != null && type.isRegular()) ? type : null;
    }

    public boolean hasPossibleMoves(ImageTile[][] board) {
        int[][] dirs = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                ImageTile tile = board[r][c];
                if (tile == null || tile.isWall()) continue;
                for (int[] d : dirs) {
                    int nr = r + d[0], nc = c + d[1];
                    if (nr < 0 || nr >= boardSize || nc < 0 || nc >= boardSize) continue;
                    ImageTile neighbor = board[nr][nc];
                    if (neighbor == null || neighbor.isWall()) continue;

                    swapInArray(board, tile, neighbor);
                    boolean found = !findAllMatches(board).isEmpty();
                    swapInArray(board, tile, neighbor);
                    if (found) return true;
                }
            }
        }
        return false;
    }

    private void swapInArray(ImageTile[][] board, ImageTile a, ImageTile b) {
        int r1 = a.getRow(), c1 = a.getCol(), r2 = b.getRow(), c2 = b.getCol();
        board[r1][c1] = b;
        board[r2][c2] = a;
        a.setPosition(r2, c2);
        b.setPosition(r1, c1);
    }
}