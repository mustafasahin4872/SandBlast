package entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.HashMap;
import java.util.Map;

public class Sand {


    // SAND CONSTANTS

    // Types of sand
    public enum sandType { RED, BLUE, GREEN, YELLOW, PINK, BLASTED }

    private static final Color
        RED = new Color(164 / 255f, 7 / 255f, 7 / 255f, 1f),
        BLUE = new Color(19 / 255f, 19 / 255f, 215 / 255f, 1f),
        GREEN = new Color(23 / 255f, 148 / 255f, 9 / 255f, 1f),
        YELLOW = new Color(221 / 255f, 174 / 255f, 7 / 255f, 1f),
        PINK = new Color(230 / 255f, 114 / 255f, 230 / 255f, 1f),
        BLASTED = new Color(230 / 255f, 230 / 255f, 230 / 255f, 1f);

    private static final Map<sandType, Color> colorMap = new HashMap<>();
    static {
        colorMap.put(sandType.RED, RED);
        colorMap.put(sandType.BLUE, BLUE);
        colorMap.put(sandType.GREEN, GREEN);
        colorMap.put(sandType.YELLOW, YELLOW);
        colorMap.put(sandType.PINK, PINK);
        colorMap.put(sandType.BLASTED, BLASTED);
    }

    public static final int SAND_SIDE = 4;


    // DATA FIELDS

    private sandType type;

    // The x-y position of the sand, in pixels
    private int x, y;


    // CONSTRUCTOR

    public Sand(sandType type, int x, int y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }


    //GETTERS AND SETTERS

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public sandType getType() {
        return type;
    }

    public Color getColor() {
        return colorMap.getOrDefault(type, Color.WHITE);
    }

    public static Color getSandColor(sandType sandType) {
        return colorMap.getOrDefault(sandType, Color.WHITE);
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setBlasted() {
        type = sandType.BLASTED;
    }

}
