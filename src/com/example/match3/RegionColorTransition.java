package com.example.match3;

import javafx.animation.Transition;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class RegionColorTransition extends Transition {
    private final Region region;
    private final Color fromColor;
    private final Color toColor;

    public RegionColorTransition(Duration duration, Region region, Color from, Color to) {
        this.region = region;
        this.fromColor = from;
        this.toColor = to;
        setCycleDuration(duration);
    }

    @Override
    protected void interpolate(double frac) {
        Color current = fromColor.interpolate(toColor, frac);
        String hex = String.format("#%02X%02X%02X",
                (int)(current.getRed() * 255),
                (int)(current.getGreen() * 255),
                (int)(current.getBlue() * 255));
        String darker = String.format("#%02X%02X%02X",
                (int)(current.darker().getRed() * 255),
                (int)(current.darker().getGreen() * 255),
                (int)(current.darker().getBlue() * 255));

        String newGradient = "radial-gradient(center 50% 50%, radius 50%, " + hex + ", " + darker + ")";

        String style = region.getStyle();
        region.setStyle(style.replaceAll("radial-gradient\\([^)]+\\)", newGradient));
    }
}