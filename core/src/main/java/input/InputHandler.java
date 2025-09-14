package input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import java.util.Arrays;

import static environment.Board.CLUMP_BOXES;
import static environment.Display.RESTART_BOX;

public class InputHandler implements InputProcessor {

    private final OrthographicCamera camera;

    // mouse variables
    private boolean isMousePressed = false;
    private float lastMouseX = 0;
    private float lastMouseY = 0;

    // click and release information holders
    private boolean clickedRestart = false;
    private boolean restartConfirmed = false;
    public static final boolean[] CLICKED_CLUMP = {false, false, false};


    // CONSTRUCTOR

    public InputHandler(OrthographicCamera camera) {
        this.camera = camera;
    }


    // GETTERS AND RESETTERS

    public float getLastMouseX() {
        return lastMouseX;
    }

    public float getLastMouseY() {
        return lastMouseY;
    }

    public boolean isRestartConfirmed() {
        return restartConfirmed;
    }

    private boolean noClumpClicked() {
        for (boolean b : InputHandler.CLICKED_CLUMP) if (b) return false;
        return true;
    }

    //resets the variables
    public void reset() {
        restartConfirmed = false;
        Arrays.fill(CLICKED_CLUMP, false);
    }


    // MOUSE METHODS

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) {
            Vector3 worldPos = new Vector3(screenX, screenY, 0);
            camera.unproject(worldPos);
            lastMouseX = worldPos.x;
            lastMouseY = worldPos.y;
            isMousePressed = true;

            if (RESTART_BOX.contains(lastMouseX, lastMouseY)) {
                clickedRestart = true;
            }
            for (int i = 0; i<3; i++) {
                if (CLUMP_BOXES[i].contains(lastMouseX, lastMouseY) && noClumpClicked()) {
                    CLICKED_CLUMP[i] = true;
                }
            }

        }
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.LEFT) {

            Vector3 worldPos = new Vector3(screenX, screenY, 0);
            camera.unproject(worldPos);
            lastMouseX = worldPos.x;
            lastMouseY = worldPos.y;
            isMousePressed = false;

            if (clickedRestart && RESTART_BOX.contains(lastMouseX, lastMouseY)) {
                restartConfirmed = true;
            }

            // reset for next click
            clickedRestart = false;

        }
        return true;
    }


    // Accessor for continuous check if mouse is down
    public boolean isMousePressed() {
        return isMousePressed;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        Vector3 worldPos = new Vector3(screenX, screenY, 0);
        camera.unproject(worldPos);
        lastMouseX = worldPos.x;
        lastMouseY = worldPos.y;
        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        Vector3 worldPos = new Vector3(screenX, screenY, 0);
        camera.unproject(worldPos);
        lastMouseX = worldPos.x;
        lastMouseY = worldPos.y;
        return true;
    }

    @Override public boolean scrolled(float amountX, float amountY) { return false; }
    @Override public boolean keyDown(int keycode) { return false; }
    @Override public boolean keyUp(int keycode) { return false; }
    @Override public boolean keyTyped(char character) { return false; }
    @Override public boolean touchCancelled(int screenX, int screenY, int pointer, int button) { return false; }

}
