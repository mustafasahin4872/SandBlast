package io.github.mustafasahin4872;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import environment.Board;
import environment.Display;
import input.InputHandler;

public class Main extends ApplicationAdapter {

    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private SpriteBatch batch;

    private Display display;
    private Board board;
    private InputHandler inputHandler;

    // animation variables
    private boolean blastAnimationActive; // true while blast animation
    private int blastCount = 0;
    private static final int STARTING_BLAST_COUNT = 20;

    private boolean clearAnimActive;
    private boolean clumpClear; //extra points if so
    private int clearCount = 0;
    private static final int STARTING_CLEAR_COUNT = 100;

    private boolean gameOver = false;

    @Override
    public void create() {

        camera = new OrthographicCamera();
        setupCamera();

        inputHandler = new InputHandler(camera);
        Gdx.input.setInputProcessor(inputHandler);

        batch = new SpriteBatch();
        batch.setProjectionMatrix(camera.combined);

        shapeRenderer = new ShapeRenderer();
        shapeRenderer.setProjectionMatrix(camera.combined);

        board = new Board();
        display = new Display(board, shapeRenderer, batch);

    }

    private void setupCamera() {
        // This moves the camera so that (0, 0) aligns with the bottom-left of the board
        // and the full game window is still visible
        camera.setToOrtho(false, Display.WIDTH, Display.HEIGHT);

        // Shift the camera to offset the space *below* and to the *left* of the board
        camera.position.set(
            Display.WIDTH / 2f - Display.SIDE_SPACE,
            Display.HEIGHT / 2f - Display.BOTTOM_SPACE,
            0
        );

        camera.update();
    }


    @Override
    public void render() {

        // restarting
        if (inputHandler.isRestartConfirmed()) {restartGame();}

        // countdown for animations to end
        animationCountdowns();

        // if there is an animation, wait for it to end
        if (!animationActive()) {sandMechanics();}

        // Draw everything via Display
        display.draw();

        if (clearAnimActive) { display.drawAllClear(clumpClear); }
        if (gameOver) { display.drawGameOver(); }

    }


    private void restartGame() {
        gameOver = false;
        board = new Board();
        display = new Display(board, shapeRenderer, batch);
        inputHandler.reset();
        blastAnimationActive = false;
        blastCount = 0;
    }


    private void sandMechanics() {

        // input and blasts are done after sands have settled
        boolean settled = false;

        // move the sands and check if they settled
        // board.moveSands() is called twice for faster falling animation
        for (int i = 0; i<2; i++) {
            settled = board.moveSands();
            if (settled) break;
        }

        if (settled) { // if sands have settled input taking and blast checks are in order

            if (board.checkSandBlast()) { // if there are sands to blast
                blastAnimationActive = true;
                blastCount = STARTING_BLAST_COUNT;
            }

            if (!animationActive()) {
                if (board.allPlaced()) board.createClumpsBelow(); //reset the clumps if all placed
            }

            if (!animationActive() && board.yBoundSurpassed()) {gameOver = true;}

            board.moveClumps(inputHandler); // move the clumps according to input

        }
    }

    // returns true if any animation is active, blocks sand and clump mechanics
    private boolean animationActive() {
        return blastAnimationActive || clearAnimActive || gameOver;
    }

    private void animationCountdowns() {
        if (blastAnimationActive) {blastAnimationCountdown();}
        if (clearAnimActive) {allClearAnimationCountdown();}
    }

    private void blastAnimationCountdown() {
        blastCount--;
        if (blastCount < 0) {
            blastAnimationActive = false;

            boolean[] clearInfo = board.blast();
            clearAnimActive = clearInfo[0];
            clumpClear = clearInfo[1];
            if (clearAnimActive) clearCount = STARTING_CLEAR_COUNT;
        }
    }

    private void allClearAnimationCountdown() {
        clearCount--;
        if (clearCount < 0) {
            clearAnimActive = false;
        }
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        display.dispose();
    }

}
