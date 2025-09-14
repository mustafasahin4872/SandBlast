package environment;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import entity.Box;

import static entity.Sand.SAND_SIDE;
import static environment.Board.OUTLINE_COLOR;
import static environment.Board.SBCB;


// (0,0) is the bottom left corner of the board.
// the display draws everything including the board and the buttons.
public class Display {


    // DISPLAY CONSTANTS

    private static final Color BACKGROUND_COLOR = new Color(30 / 255f, 44 / 255f, 235 / 255f, 1f);


    public static final int
        SIDE_PIXEL = 2*Board.OUTLINE_PIXEL, BOTTOM_PIXEL = 55, TOP_PIXEL = 35,
        WIDTH_PIXEL = Board.X_PIXEL + 2*SIDE_PIXEL,
        HEIGHT_PIXEL = Board.Y_PIXEL + BOTTOM_PIXEL + TOP_PIXEL,
        SIDE_SPACE = SIDE_PIXEL*SAND_SIDE,
        BOTTOM_SPACE = BOTTOM_PIXEL*SAND_SIDE,
        TOP_SPACE = TOP_PIXEL*SAND_SIDE,
        WIDTH = WIDTH_PIXEL*SAND_SIDE,
        HEIGHT = HEIGHT_PIXEL*SAND_SIDE;

    private static final int RESTART_BOX_SIDE = 2*Board.OUTLINE_THICKNESS;
    public static final Box
        RESTART_BOX = new Box(
        WIDTH-SIDE_SPACE-Board.SBCB-RESTART_BOX_SIDE,
        HEIGHT-BOTTOM_SPACE-Board.SBCB-RESTART_BOX_SIDE,
        WIDTH-SIDE_SPACE-Board.SBCB,
        HEIGHT-BOTTOM_SPACE-Board.SBCB
        );
    private final BitmapFont font;


    // DATA FIELDS

    private final Board board;
    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch batch;
    private final Texture restartTexture;

    //CONSTRUCTOR

    public Display(Board board, ShapeRenderer shapeRenderer, SpriteBatch batch) {
        this.board = board;
        this.shapeRenderer = shapeRenderer;
        this.batch = batch;
        restartTexture = new Texture("restart.png");
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        font.getData().setScale(2f);
    }


    //DISPOSE

    public void dispose() {
        restartTexture.dispose();
        font.dispose();
    }


    // DRAW METHODS

    // Draw everything including the board
    public void draw() {

        clearBackground();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        board.draw(shapeRenderer);
        RESTART_BOX.draw(shapeRenderer, OUTLINE_COLOR);
        shapeRenderer.end();

        batch.begin();
        drawScore();
        drawRestartTexture();
        batch.end();

    }

    private void drawRestartTexture() {
        float restartScale = 0.75f;
        batch.draw(restartTexture, RESTART_BOX.x0() + RESTART_BOX.width()*(1-restartScale)/2, RESTART_BOX.y0() + RESTART_BOX.height()*(1-restartScale)/2, RESTART_BOX.width() * restartScale, RESTART_BOX.height() * restartScale);
    }

    private void drawScore() {
        font.draw(batch, "Score: " + board.getScore(), -SIDE_SPACE+SBCB, HEIGHT-BOTTOM_SPACE-SBCB);
    }

    public static void drawCenteredText(SpriteBatch batch, BitmapFont font, float centerX, float centerY, String[] texts, float spaceInBetween) {

        GlyphLayout layout = new GlyphLayout();

        // calculate total height of all texts including spacing
        float totalHeight = 0f;
        for (String text : texts) {
            layout.setText(font, text);
            totalHeight += layout.height;
        }
        totalHeight += spaceInBetween * (texts.length - 1);

        // starting Y coordinate (top of the first line)

        // draw each line
        float y = centerY + totalHeight / 2f;
        for (String text : texts) {
            layout.setText(font, text);
            float drawX = centerX - layout.width / 2f;
            float drawY = y; // y is baseline, so we subtract the font height for next line
            font.draw(batch, layout, drawX, drawY);
            y -= layout.height + spaceInBetween;
        }
    }

    public void drawAllClear(boolean clumpClear) {
        String[] texts;
        if (clumpClear) {
            texts = new String[]{"ALL CLEAR!", "BONUS: x2", "ALL CLUMPS PLACED!", "BONUS: +500"};
        } else {
            texts = new String[]{"ALL CLEAR!", "BONUS: x2"};
        }
        batch.begin();
        drawCenteredText(batch, font, Board.BOARD_BOX.centerX(), Board.BOARD_BOX.centerY(), texts, 10);
        batch.end();
    }

    public void drawGameOver() {
        batch.begin();
        drawCenteredText(batch, font, Board.BOARD_BOX.centerX(), Board.BOARD_BOX.centerY(), new String[]{"GAME OVER", "FINAL SCORE: " + board.getScore()}, 15);
        batch.end();
    }

    private void clearBackground() {
        Gdx.gl.glClearColor(
            BACKGROUND_COLOR.r,
            BACKGROUND_COLOR.g,
            BACKGROUND_COLOR.b,
            BACKGROUND_COLOR.a
        );
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

}
