package entity;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

// a rectangle initiated with coordinates of bottom-left and top-right corners
public record Box(int x0, int y0, int x1, int y1) {

    public Box {
        if (x1 < x0 || y1 < y0) {
            throw new IllegalArgumentException("Invalid box: x1/y1 must be >= x0/y0");
        }
    }

    // derived values
    public int width() { return x1 - x0; }
    public int height() { return y1 - y0; }
    public int halfWidth() { return width() / 2; }
    public int halfHeight() { return height() / 2; }
    public int centerX() { return (x0 + x1) / 2; }
    public int centerY() { return (y0 + y1) / 2; }

    // helper methods
    public boolean contains(float x, float y) {
        return x >= x0 && x <= x1 && y >= y0 && y <= y1;
    }

    public void draw(ShapeRenderer shapeRenderer, Color color) {
        shapeRenderer.setColor(color);
        shapeRenderer.rect(x0, y0, width(), height());
    }

}
