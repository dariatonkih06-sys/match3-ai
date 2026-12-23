package com.example.match3;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.io.InputStream;

public class Tile extends Rectangle {
    private TileType type;
    private int row;
    private int col;
    private boolean isWall;
    private ImageView imageView;

    public Tile(double size, TileType type, int row, int col) {
        super(size, size);
        this.type = type;
        this.row = row;
        this.col = col;
        this.isWall = false;

        setFill(Color.TRANSPARENT);
        setStroke(Color.TRANSPARENT);
        setStrokeWidth(0);

        this.imageView = new ImageView();
        imageView.setFitWidth(size);
        imageView.setFitHeight(size);
        imageView.setPreserveRatio(true);

        imageView.setMouseTransparent(true);
        imageView.setPickOnBounds(false);

        loadImage(type.getImagePath());
    }


    public Tile(double size, int row, int col) {
        super(size, size);
        this.type = null;
        this.row = row;
        this.col = col;
        this.isWall = true;

        this.imageView = new ImageView();
        imageView.setFitWidth(size);
        imageView.setFitHeight(size);
        imageView.setPreserveRatio(true);
        imageView.setMouseTransparent(true);
        imageView.setPickOnBounds(false);

        setFill(Color.TRANSPARENT);
        setStroke(Color.TRANSPARENT);
        setStrokeWidth(0);

        loadImage("/images/walls/wall.png");
    }

    private void loadImage(String imagePath) {
        try {
            InputStream imageStream = getClass().getResourceAsStream(imagePath);
            if (imageStream != null) {
                Image image = new Image(imageStream);
                imageView.setImage(image);
            } else {
                System.out.println("Изображение не найдено: " + imagePath);

                createColorFallback();
            }
        } catch (Exception e) {
            System.out.println("Ошибка загрузки изображения: " + e.getMessage());
            createColorFallback();
        }
    }

    private void createColorFallback() {
        if (isWall) {

            imageView = null;
            setFill(Color.DARKGRAY);
            setStroke(Color.BLACK);
            setStrokeWidth(2);
        } else if (type != null) {

            imageView = null;
            setFill(type.getColor());
            setStroke(Color.BLACK);
            setStrokeWidth(2);
        }
    }


    public ImageView getImageView() {
        return imageView;
    }

    public boolean hasImage() {
        return imageView != null;
    }

    public TileType getType() { return type; }

    public void setType(TileType type) {
        this.type = type;
        if (!isWall && hasImage()) {

            loadImage(type.getImagePath());
        } else if (!isWall) {
            setFill(type.getColor());
        }
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean isWall() { return isWall; }

    public boolean isSameType(Tile other) {
        if (this.isWall || other.isWall) return false;
        return this.type == other.type;
    }

    public boolean isSuperTile() {
        return !isWall && (type == TileType.BOMB || type == TileType.ROCKET);
    }

    // Метод для выделения фигуры
    public void setSelected(boolean selected) {
        if (selected) {
            setStroke(Color.WHITE);
            setStrokeWidth(3);
        } else {
            setStroke(Color.TRANSPARENT);
            setStrokeWidth(0);
        }
    }
}