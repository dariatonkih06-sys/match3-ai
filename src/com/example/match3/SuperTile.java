package com.example.match3;

public class SuperTile extends Tile {
    private SuperType superType;

    public enum SuperType {
        BOMB, ROCKET
    }

    public SuperTile(double size, SuperType superType, int row, int col) {
        super(size, getTileType(superType), row, col);
        this.superType = superType;
    }

    private static TileType getTileType(SuperType superType) {
        switch(superType) {
            case BOMB: return TileType.BOMB;
            case ROCKET: return TileType.ROCKET;
            default: return TileType.BOMB;
        }
    }

    public SuperType getSuperType() {
        return superType;
    }

    public void activateEffect(GameBoard board) {
        if (superType == SuperType.BOMB) {
        } else if (superType == SuperType.ROCKET) {
        }
    }
}