package com.example.match3;

public class AiMoveAdvisor {

    public record Move(int r1, int c1, int r2, int c2, double score, String reason) {}

    public interface BoardAdapter {
        int rows();
        int cols();
        int typeIdAt(int r, int c);
        boolean isSuperTileAt(int r, int c);
        void swapTypes(int r1, int c1, int r2, int c2);
        int evaluateMatchesAndClearScore();
        void restoreState(int[][] types, boolean[][] superFlags);
    }

    public Move findBestMove(int[][] grid) {
        return findBestMove(grid, null);
    }

    public Move findBestMove(int[][] grid, boolean[][] blocked) {
        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            return null;
        }
        int rows = grid.length;
        int cols = grid[0].length;

        BoardAdapter adapter = new BoardAdapter() {
            @Override
            public int rows() {
                return rows;
            }

            @Override
            public int cols() {
                return cols;
            }

            @Override
            public int typeIdAt(int r, int c) {
                return grid[r][c];
            }

            @Override
            public boolean isSuperTileAt(int r, int c) {
                return false;
            }

            @Override
            public void swapTypes(int r1, int c1, int r2, int c2) {
                if (isBlocked(r1, c1) || isBlocked(r2, c2)) {
                    return;
                }
                int tmp = grid[r1][c1];
                grid[r1][c1] = grid[r2][c2];
                grid[r2][c2] = tmp;
            }

            @Override
            public int evaluateMatchesAndClearScore() {
                return countMatches(grid, blocked) * 60;
            }

            @Override
            public void restoreState(int[][] types, boolean[][] superFlags) {
                for (int r = 0; r < rows; r++) {
                    System.arraycopy(types[r], 0, grid[r], 0, cols);
                }
            }

            private boolean isBlocked(int r, int c) {
                return blocked != null && r >= 0 && r < rows && c >= 0 && c < cols && blocked[r][c];
            }
        };

        return findBestMove(adapter);
    }

    public Move findBestMove(BoardAdapter adapter) {
        if (adapter == null) {
            return null;
        }

        int rows = adapter.rows();
        int cols = adapter.cols();
        if (rows <= 0 || cols <= 0) {
            return null;
        }

        Move best = null;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (c + 1 < cols) {
                    best = pickBetter(best, simulateSwap(adapter, r, c, r, c + 1));
                }
                if (r + 1 < rows) {
                    best = pickBetter(best, simulateSwap(adapter, r, c, r + 1, c));
                }
            }
        }
        return best;
    }

    private Move simulateSwap(BoardAdapter adapter, int r1, int c1, int r2, int c2) {
        if (adapter.typeIdAt(r1, c1) < 0 || adapter.typeIdAt(r2, c2) < 0) {
            return null;
        }

        boolean sameType = adapter.typeIdAt(r1, c1) == adapter.typeIdAt(r2, c2);
        boolean hasSuper = adapter.isSuperTileAt(r1, c1) || adapter.isSuperTileAt(r2, c2);

        if (sameType && !hasSuper) {
            return null;
        }

        int[][] snapshotTypes = captureTypes(adapter);
        boolean[][] snapshotSuper = captureSuper(adapter);

        int gain;
        try {
            adapter.swapTypes(r1, c1, r2, c2);
            gain = adapter.evaluateMatchesAndClearScore();
        } finally {
            adapter.restoreState(snapshotTypes, snapshotSuper);
        }

        double score = gain;
        String reason = "Базовое совпадение";

        if (hasSuper) {
            score += 25.0;
            reason = "Задействует SuperTile";
        }
        if (gain >= 60 * 5) {
            score += 15.0;
            reason = "Длинная комбинация / каскад";
        }

        if (gain <= 0 && !hasSuper) {
            return null;
        }
        return new Move(r1, c1, r2, c2, score, reason);
    }

    private int[][] captureTypes(BoardAdapter adapter) {
        int rows = adapter.rows();
        int cols = adapter.cols();
        int[][] copy = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                copy[r][c] = adapter.typeIdAt(r, c);
            }
        }
        return copy;
    }

    private boolean[][] captureSuper(BoardAdapter adapter) {
        int rows = adapter.rows();
        int cols = adapter.cols();
        boolean[][] copy = new boolean[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                copy[r][c] = adapter.isSuperTileAt(r, c);
            }
        }
        return copy;
    }

    private int countMatches(int[][] board, boolean[][] blocked) {
        int rows = board.length;
        int cols = board[0].length;
        boolean[][] marked = new boolean[rows][cols];

        for (int r = 0; r < rows; r++) {
            int run = 0;
            int runColor = -1;
            for (int c = 0; c <= cols; c++) {
                boolean isBlocked = c < cols && blocked != null && blocked[r][c];
                int val = (c < cols && !isBlocked) ? board[r][c] : -1;
                if (val >= 0 && val == runColor) {
                    run++;
                } else {
                    if (run >= 3 && runColor >= 0) {
                        for (int k = c - run; k < c; k++) {
                            marked[r][k] = true;
                        }
                    }
                    runColor = val;
                    run = (val >= 0) ? 1 : 0;
                }
            }
        }

        for (int c = 0; c < cols; c++) {
            int run = 0;
            int runColor = -1;
            for (int r = 0; r <= rows; r++) {
                boolean isBlocked = r < rows && blocked != null && blocked[r][c];
                int val = (r < rows && !isBlocked) ? board[r][c] : -1;
                if (val >= 0 && val == runColor) {
                    run++;
                } else {
                    if (run >= 3 && runColor >= 0) {
                        for (int k = r - run; k < r; k++) {
                            marked[k][c] = true;
                        }
                    }
                    runColor = val;
                    run = (val >= 0) ? 1 : 0;
                }
            }
        }

        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (marked[r][c]) {
                    count++;
                }
            }
        }
        return count;
    }

    private Move pickBetter(Move currentBest, Move candidate) {
        if (candidate == null) {
            return currentBest;
        }
        if (currentBest == null || candidate.score() > currentBest.score()) {
            return candidate;
        }
        return currentBest;
    }
}