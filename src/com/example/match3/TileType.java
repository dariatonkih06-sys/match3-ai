package com.example.match3;

import javafx.scene.paint.Color;

public enum TileType {
    RED(Color.RED, "red", "/images/tiles/red.png"),
    BLUE(Color.BLUE, "blue", "/images/tiles/blue.png"),
    GREEN(Color.GREEN, "green", "/images/tiles/green.png"),
    YELLOW(Color.YELLOW, "yellow", "/images/tiles/yellow.png"),
    PURPLE(Color.PURPLE, "purple", "/images/tiles/purple.png"),
    ORANGE(Color.ORANGE, "orange", "/images/tiles/orange.png"),
    BOMB(Color.BLACK, "bomb", "/images/tiles/bomb.png"),
    ROCKET(Color.GRAY, "rocket", "/images/tiles/rocket.png");

    private final Color color;
    private final String name;
    private final String imagePath;

    TileType(Color color, String name, String imagePath) {
        this.color = color;
        this.name = name;
        this.imagePath = imagePath;
    }

    public Color getColor() { return color; }
    public String getName() { return name; }
    public String getImagePath() { return imagePath; }

    // Предопределенный массив обычных фигур для быстрого доступа
    private static final TileType[] NORMAL_TYPES = {RED, BLUE, GREEN, YELLOW, PURPLE, ORANGE};
    private static final TileType[] SUPER_TYPES = {BOMB, ROCKET};

    public static TileType getRandomType() {
        return NORMAL_TYPES[(int)(Math.random() * NORMAL_TYPES.length)];
    }

    public boolean isRegular() {
        return this == RED || this == BLUE || this == GREEN ||  this == YELLOW || this == PURPLE || this == ORANGE;
    }

    public static TileType getRandomSuperType() {
        return SUPER_TYPES[(int)(Math.random() * SUPER_TYPES.length)];
    }
}