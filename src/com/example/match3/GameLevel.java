package com.example.match3;

public class GameLevel {
    private final int targetScore;
    private final int difficulty;
    private final int wallsCount;
    private final boolean infiniteMode;
    private final double superTileChance;

    public GameLevel(int targetScore, int difficulty) {
        this(targetScore, difficulty, defaultWallsForDifficulty(difficulty), difficulty == 4, defaultSuperChance(difficulty));
    }

    public GameLevel(int targetScore, int wallsCount, boolean infiniteMode) {
        this(targetScore, infiniteMode ? 4 : 3, wallsCount, infiniteMode, 0.12);
    }

    public GameLevel(int targetScore, int difficulty, int wallsCount, boolean infiniteMode, double superTileChance) {
        this.targetScore = Math.max(100, targetScore);
        this.difficulty = difficulty;
        this.wallsCount = Math.min(20, Math.max(0, wallsCount));
        this.infiniteMode = infiniteMode;
        this.superTileChance = Math.max(0.0, Math.min(1.0, superTileChance));
    }

    private static int defaultWallsForDifficulty(int difficulty) {
        return switch (difficulty) {
            case 1 -> 2;  // 1 уровень: лёгкий старт
            case 2 -> 5;  // 2 уровень: средний
            case 3 -> 8;  // 3 уровень: посложнее
            case 4 -> 6;  // бесконечный режим
            default -> 4;
        };
    }

    private static double defaultSuperChance(int difficulty) {
        return switch (difficulty) {
            case 1 -> 0.15;
            case 2 -> 0.12;
            case 3 -> 0.10;
            case 4 -> 0.14;
            default -> 0.12;
        };
    }

    public int getTargetScore() {
        return targetScore;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public int getWallsCount() {
        return wallsCount;
    }

    public boolean isInfiniteMode() {
        return infiniteMode;
    }

    public double getSuperTileProbability() {
        return superTileChance;
    }

    public double getSuperTileChance() {
        return superTileChance;
    }

    public String getBackgroundPath() {
        return switch (difficulty) {
            case 1 -> "/images/bg_easy.png";
            case 2 -> "/images/bg_medium.png";
            case 3 -> "/images/bg_hard.png";
            case 4 -> "/images/bg_infinite.png";
            default -> "/images/bg_default.png";
        };
    }
}