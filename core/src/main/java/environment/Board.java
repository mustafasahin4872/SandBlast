package environment;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import entity.Box;
import entity.Sand;
import entity.Clump;
import input.InputHandler;

import java.util.HashSet;
import java.util.Set;

import static entity.Sand.SAND_SIDE;

import static input.InputHandler.CLICKED_CLUMP;

//stores the game board, clump boxes and sands
public class Board {


    // BOARD CONSTANTS

    public static final int
        X_PIXEL = Clump.SCSP * 10,
        Y_PIXEL = X_PIXEL * 3 / 2,
        Y_BOUND = Y_PIXEL * 3 / 4,
        OUTLINE_PIXEL = X_PIXEL / 12,
        OUTLINE_THICKNESS = SAND_SIDE * OUTLINE_PIXEL,
        WIDTH = SAND_SIDE * X_PIXEL,
        HEIGHT = SAND_SIDE * Y_PIXEL,
        BOUND_HEIGHT = Y_BOUND * SAND_SIDE,
        PBCB = OUTLINE_PIXEL, // PIXEL_BETWEEN_CLUMP_BOXES
        SBCB = PBCB *SAND_SIDE, // SPACE_BETWEEN_CLUMP_BOXES
        CLUMP_BOX_PIXEL = (X_PIXEL + 2*OUTLINE_PIXEL - 2* PBCB)/3,
        CLUMP_BOX_SIDE = CLUMP_BOX_PIXEL*SAND_SIDE;

    //bottom left corners
    public static final Box[] CLUMP_BOXES = new Box[3];
    //fill the array
    static {
        for (int i = 0; i<3; i++) {
            int x0 = -OUTLINE_THICKNESS + i*(CLUMP_BOX_SIDE + SBCB);
            int y0 = -OUTLINE_THICKNESS - SBCB - CLUMP_BOX_SIDE;
            CLUMP_BOXES[i] = new Box(x0, y0, x0+CLUMP_BOX_SIDE, y0+CLUMP_BOX_SIDE);
        }
    }

    public static final Box
        OUTLINE_BOX = new Box(-OUTLINE_THICKNESS, -OUTLINE_THICKNESS, WIDTH+OUTLINE_THICKNESS, HEIGHT+OUTLINE_THICKNESS),
        BOARD_BOX = new Box(0, 0, WIDTH, HEIGHT);


    public static final Color
        OUTLINE_COLOR = new Color(71 / 255f, 71 / 255f, 74 / 255f, 1f),
        BOUND_COLOR = new Color(171 / 255f, 71 / 255f, 74 / 255f, 1f),
        BOARD_COLOR = new Color(120 / 255f, 71 / 255f, 180 / 255f, 1f);


    // DATA FIELDS

    private Sand[][] sandMap = new Sand[Y_PIXEL][X_PIXEL];
    public final Clump[] clumps = new Clump[3];
    private Set<Sand> regionToBlast = new HashSet<>();

    private int score = 0;


    // CONSTRUCTOR

    public Board() {
        createClumpsBelow();
    }


    // GETTERS AND SETTERS

    public Sand[][] getSandMap() {
        return sandMap;
    }

    public int getScore() {
        return score;
    }

    private void increaseScore(int addition) {
        score += addition;
    }


    // BOARD STATUS INFORMATION

    // check if any sand touch to the right wall
    private boolean reachesToRightSide(Set<Sand> region) {
        for (Sand s : region) if (s.getX() == X_PIXEL-1) return true;
        return false;
    }

    public boolean isSandMapEmpty() {
        for (Sand[] row : sandMap) {
            for (Sand s : row) {
                if (s != null) return false;
            }
        }
        return true;
    }

    // checks for sand existing above y bound
    public boolean yBoundSurpassed() {
        for (int i = 0; i<X_PIXEL; i++) if (sandMap[Y_BOUND][i] != null) return true;
        return false;
    }

    // checks if all clumps are placed
    public boolean allPlaced() {
        for (int j = 0; j<3; j++) {
            if (!(clumps[j] == null)) {
                return false;
            }
        }
        return true;
    }


    // SAND BLAST

    // store the regions of sand types and pop them if both ends touch the sides
    public boolean checkSandBlast() {

        Set<Set<Sand>> regionSet = new HashSet<>();
        boolean[][] visited = new boolean[Y_PIXEL][X_PIXEL];

        //only check from the left column
        for (int row = 0; row<Y_PIXEL; row++) {
            Sand sand = sandMap[row][0];
            if (sand != null) {
                Set<Sand> region = new HashSet<>();
                addNeighbor(sand, region, sand.getType(), visited);
                regionSet.add(region);
            }
        }

        for (Set<Sand> region : regionSet) {
            if (reachesToRightSide(region)) {
                markBlasted(region);
                return true; //one blast per check, this way sands fall in between blasts
            }
        }

        return false; // no sands have been blasted
    }

    // search for neighboring same type sands and store them
    private void addNeighbor(Sand next, Set<Sand> region, Sand.sandType type, boolean[][] visited) {
        if (next == null || next.getType() != type) return;
        int x = next.getX(), y = next.getY();
        if (visited[y][x]) return;

        visited[y][x] = true;
        region.add(next);

        // directions for 8 neighbors: (N, S, E, W, NE, NW, SE, SW)
        int[] dx = {1, -1, 0, 0, 1, -1, 1, -1};
        int[] dy = {0, 0, 1, -1, 1, 1, -1, -1};

        for (int i = 0; i < dx.length; i++) {
            int nx = x + dx[i];
            int ny = y + dy[i];
            if (nx >= 0 && nx < X_PIXEL && ny >= 0 && ny < Y_PIXEL) {
                addNeighbor(sandMap[ny][nx], region, type, visited);
            }
        }
    }

    // mark all sand blasted inside region
    private void markBlasted(Set<Sand> region) {
        for (Sand s : region) s.setBlasted();
        regionToBlast = region;
    }

    // blasts all the sand that is marked blasted
    // returns true if all clear
    public boolean[] blast() {
        for (Sand sand : regionToBlast) {
            sandMap[sand.getY()][sand.getX()] = null;
        }
        increaseScore(regionToBlast.size());

        boolean allClear = isSandMapEmpty();
        if (allClear) increaseScore(regionToBlast.size());
        boolean clumpClear = allPlaced();
        if (clumpClear) increaseScore(500);

        return new boolean[]{allClear, clumpClear};
    }


    // SAND PHYSICS

    // physics for sands, returns true if every sand has settled
    public boolean moveSands() {

        boolean settled = true; // assumes all sand have fallen and placed in their position

        // Create a new sandMap to store updated positions
        Sand[][] newMap = new Sand[Y_PIXEL][X_PIXEL];

        // Loop from bottom to top so falling sand doesn't interfere with others
        for (int row = 0; row < Y_PIXEL; row++) {
            for (int col = 0; col < X_PIXEL; col++) {
                Sand sand = sandMap[row][col];
                if (sand == null) continue;

                int newX = col;
                int newY = row;

                // Try to fall down
                if (row > 0 && sandMap[row - 1][col] == null) {
                    newY = row - 1;
                    settled = false; // not all sands have fallen yet
                }
                // Try to slide
                else {
                    boolean slideRight = col + 1 < X_PIXEL && row > 0 && sandMap[row - 1][col + 1] == null;
                    boolean slideLeft = col - 1 >= 0 && row > 0 && sandMap[row - 1][col - 1] == null;

                    if (slideRight || slideLeft) settled = false; // not all sands have fallen yet

                    if (slideRight && slideLeft) {
                        if (Math.random() > 0.5) newX = col + 1;
                        else newX = col - 1;
                        newY = row - 1;
                    } else if (slideRight) {
                        newX = col + 1;
                        newY = row - 1;
                    } else if (slideLeft) {
                        newX = col - 1;
                        newY = row - 1;
                    }
                }

                // Only update position if the new spot is still empty in the new map
                if (newMap[newY][newX] == null) {
                    // Update the sand object's position
                    sand.setPosition(newX, newY);
                    newMap[newY][newX] = sand;
                } else {
                    // Keep it in its old position if blocked
                    newMap[row][col] = sand;
                }
            }
        }

        // Replace old map
        sandMap = newMap;

        return settled;
    }


    // CLUMP MOVEMENTS

    // updates clump center and adds sands to board depending on input
    public void moveClumps(InputHandler inputHandler) {

        for (int i = 0; i<3; i++) {
            if (CLICKED_CLUMP[i]) {
                Clump clump = clumps[i];
                if (clump == null) {
                    CLICKED_CLUMP[i] = false;
                    continue;
                }
                if (inputHandler.isMousePressed()) {
                    clump.setCenter((int) (inputHandler.getLastMouseX() / Sand.SAND_SIDE), (int) (inputHandler.getLastMouseY() / Sand.SAND_SIDE));
                    clump.clampInsideBounds(0, -OUTLINE_PIXEL-PBCB-CLUMP_BOX_PIXEL, X_PIXEL-1, Y_PIXEL-1);
                } else {
                    CLICKED_CLUMP[i] = false; //not clicked anymore
                    if (clump.isLegalPlacement(getSandMap())) {
                        addClump(clump); // put the sands on the board
                        clumps[i] = null;
                    } else {
                        resetClumpLocation(i); //respawn the clump if illegal placement
                    }
                }

            }
        }

    }

    // adds the clump onto the board
    public void addClump(Clump clump) {
        for (Sand s : clump.getSands())  sandMap[s.getY()][s.getX()] = s;
    }

    // creates 3 clumps on below the board
    public void createClumpsBelow() {
        for (int i = 0; i<3; i++) {
            clumps[i] = new Clump(score);
            resetClumpLocation(i);
        }
    }

    // resets the selected clump's location
    public void resetClumpLocation(int i) {
        clumps[i].setCenter(CLUMP_BOXES[i].centerX() / SAND_SIDE, CLUMP_BOXES[i].centerY() / SAND_SIDE);
    }


    // DRAW METHODS

    // draws the board, sands and clumps below
    public void draw(ShapeRenderer shapeRenderer) {

        // Draw outline and background
        OUTLINE_BOX.draw(shapeRenderer, OUTLINE_COLOR);
        BOARD_BOX.draw(shapeRenderer, BOARD_COLOR);

        //draw 3 boxes below for clumps
        for (int i = 0; i<3; i++) { // 3 boxes below
            CLUMP_BOXES[i].draw(shapeRenderer, OUTLINE_COLOR);
        }

        // Draw sand pixels
        drawSands(shapeRenderer);

        shapeRenderer.end();

        //Draw y-bound
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        drawYBound(shapeRenderer);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

    }

    private static void drawYBound(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(BOUND_COLOR);
        shapeRenderer.line(0, BOUND_HEIGHT, WIDTH, BOUND_HEIGHT);
    }

    private void drawSands(ShapeRenderer shapeRenderer) {

        // draw sands on board
        for (int y = 0; y < Y_PIXEL; y++) {
            for (int x = 0; x < X_PIXEL; x++) {
                Sand sand = sandMap[y][x];
                if (sand != null) {
                    shapeRenderer.setColor(sand.getColor());
                    shapeRenderer.rect(x * SAND_SIDE, y * SAND_SIDE, SAND_SIDE, SAND_SIDE);
                }
            }
        }

        // draw sands as clumps
        for (int i = 0; i<3; i++) {
            Clump clump = clumps[i];
            if (clump == null) continue;

            if (CLICKED_CLUMP[i]) {
                clump.draw(shapeRenderer);
            } else {
                clump.drawSmall(shapeRenderer);
            }

        }

    }

}
