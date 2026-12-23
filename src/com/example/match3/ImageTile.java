package com.example.match3;

import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.io.InputStream;

public class ImageTile extends StackPane {
    private final double size;
    private TileType type;
    private int row;
    private int col;
    private final boolean isWall;
    private final Rectangle fallbackRect;
    private final ImageView imageView;

    public ImageTile(double size, TileType type, int row, int col) {
        this.size = size;
        this.type = type;
        this.row = row;
        this.col = col;
        this.isWall = false;

        setPrefSize(size, size);
        setMinSize(size, size);
        setMaxSize(size, size);
        setAlignment(Pos.CENTER);

        this.fallbackRect = new Rectangle(size - 4, size - 4);
        this.fallbackRect.setArcWidth(12);
        this.fallbackRect.setArcHeight(12);

        this.imageView = new ImageView();
        this.imageView.setFitWidth(size - 6);
        this.imageView.setFitHeight(size - 6);
        this.imageView.setPreserveRatio(true);
        this.imageView.setMouseTransparent(true);

        getChildren().addAll(fallbackRect, imageView);
        applyTypeVisuals();
    }

    public ImageTile(double size, int row, int col) {
        this.size = size;
        this.type = null;
        this.row = row;
        this.col = col;
        this.isWall = true;

        setPrefSize(size, size);
        setMinSize(size, size);
        setMaxSize(size, size);
        setAlignment(Pos.CENTER);

        this.fallbackRect = new Rectangle(size - 4, size - 4);
        this.fallbackRect.setArcWidth(8);
        this.fallbackRect.setArcHeight(8);
        this.fallbackRect.setFill(Color.DARKSLATEGRAY);
        this.fallbackRect.setStroke(Color.BLACK);
        this.fallbackRect.setStrokeWidth(2);

        this.imageView = new ImageView();
        this.imageView.setFitWidth(size - 4);
        this.imageView.setFitHeight(size - 4);
        this.imageView.setPreserveRatio(true);
        this.imageView.setMouseTransparent(true);

        getChildren().addAll(fallbackRect, imageView);
        loadImage("/images/walls/wall.png");
    }

    private void applyTypeVisuals() {
        if (isWall || type == null) return;
        fallbackRect.setFill(type.getColor());
        fallbackRect.setStroke(Color.TRANSPARENT);
        fallbackRect.setStrokeWidth(0);
        loadImage(type.getImagePath());
    }

    private void loadImage(String path) {
        if (path == null) {
            imageView.setImage(null);
            return;
        }
        try (InputStream stream = getClass().getResourceAsStream(path)) {
            if (stream != null) {
                imageView.setImage(new Image(stream));
                fallbackRect.setFill(Color.TRANSPARENT);
            } else {
                imageView.setImage(null);
            }
        } catch (Exception e) {
            imageView.setImage(null);
        }
    }

    public TileType getType() {
        return type;
    }

    public void setType(TileType type) {
        this.type = type;
        if (!isWall) {
            applyTypeVisuals();
        }
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public boolean isWall() {
        return isWall;
    }

    public void setSelected(boolean selected) {
        if (isWall) return;
        if (selected) {
            fallbackRect.setStroke(Color.WHITE);
            fallbackRect.setStrokeWidth(3);
        } else {
            fallbackRect.setStroke(Color.TRANSPARENT);
            fallbackRect.setStrokeWidth(0);
        }
    }
}