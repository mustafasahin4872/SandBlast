package entity;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import environment.Board;

import java.util.HashSet;
import java.util.Set;

import static entity.Sand.SAND_SIDE;
import static entity.Sand.getSandColor;

// after the clump is picked, the center of deployment is taken from mouse input
public class Clump {


    // CLUMP CONSTANTS

    // square clump side pixel number, must be an odd number
    public static final int SCSP = 9;

    // the clump sandType: T and L shapes, Horizontal and Square.
    // all sandType are made of 4 small square clumps

    public enum clumpType { T, L1, L2, H, S }

    private static final int PINK_LIMIT = 20000;


    // DATA FIELDS

    private int centerX, centerY;
    private final clumpType clumpType;
    private final Sand.sandType sandType;
    private final Set<Sand> sands = new HashSet<>(4*SCSP*SCSP);


    //CONSTRUCTOR

    // generates a random clump, adds pink color depending on the score
    public Clump(int score) {
        this.sandType = getRandomSandType(score > PINK_LIMIT);
        this.clumpType = getRandomClumpType();
        fillClump();
    }


    // RANDOM SELECTORS

    private Sand.sandType getRandomSandType(boolean pinkAdded) {
        double random = Math.random();
        Sand.sandType randomSandType;

        if (pinkAdded) {
            if (random < 0.2) {
                randomSandType = Sand.sandType.RED;
            } else if (random < 0.4) {
                randomSandType = Sand.sandType.BLUE;
            } else if (random <0.6) {
                randomSandType = Sand.sandType.PINK;
            } else if (random < 0.8) {
                randomSandType = Sand.sandType.GREEN;
            } else {
                randomSandType = Sand.sandType.YELLOW;
            }
        } else {
            if (random < 0.25) {
                randomSandType = Sand.sandType.RED;
            } else if (random < 0.5) {
                randomSandType = Sand.sandType.BLUE;
            } else if (random <0.75) {
                randomSandType = Sand.sandType.GREEN;
            } else {
                randomSandType = Sand.sandType.YELLOW;
            }
        }



        return randomSandType;
    }

    private clumpType getRandomClumpType() {
        double random = Math.random();
        clumpType randomClumpType;
        if (random < 0.2) {
            randomClumpType = clumpType.T;
        } else if (random < 0.4) {
            randomClumpType = clumpType.L1;
        } else if (random <0.6) {
            randomClumpType = clumpType.L2;
        } else if (random < 0.8) {
            randomClumpType = clumpType.H;
        } else {
            randomClumpType = clumpType.S;
        }
        return randomClumpType;
    }


    // GETTERS AND SETTERS

    public int getCenterX() {
        return centerX;
    }

    public int getCenterY() {
        return centerY;
    }

    public Set<Sand> getSands() {
        return sands;
    }

    public Sand.sandType getSandType() {
        return sandType;
    }


    // ADDING SAND

    //fills clump with sand based on the clump type
    public void fillClump() {

        Set<Sand> clump1, clump2, clump3, clump4;

        clump1 = switch (clumpType) {
            case H -> getSmallSquareClump(centerX - (SCSP/2 + SCSP), centerY);
            case S -> getSmallSquareClump(centerX - (SCSP/2), centerY - (SCSP/2));
            case T, L1, L2 -> getSmallSquareClump(centerX-SCSP, centerY - (SCSP/2));
        };

        clump2 = switch (clumpType) {
            case H -> getSmallSquareClump(centerX - (SCSP/2), centerY);
            case S -> getSmallSquareClump(centerX + (SCSP/2+1), centerY - (SCSP/2));
            case T, L1, L2 -> getSmallSquareClump(centerX, centerY - (SCSP/2));
        };

        clump3 = switch (clumpType) {
            case H -> getSmallSquareClump(centerX + (SCSP/2+1), centerY);
            case S -> getSmallSquareClump(centerX - (SCSP/2), centerY + (SCSP/2+1));
            case T, L1, L2 -> getSmallSquareClump(centerX+SCSP, centerY - (SCSP/2));
        };

        clump4 = switch (clumpType) {
            case H -> getSmallSquareClump(centerX + (SCSP/2+1+SCSP), centerY);
            case S -> getSmallSquareClump(centerX + (SCSP/2+1), centerY + (SCSP/2+1));
            case T -> getSmallSquareClump(centerX, centerY + (SCSP/2+1));
            case L1 -> getSmallSquareClump(centerX-SCSP, centerY + (SCSP/2+1));
            case L2 -> getSmallSquareClump(centerX+SCSP, centerY + (SCSP/2+1));
        };

        sands.addAll(clump1);
        sands.addAll(clump2);
        sands.addAll(clump3);
        sands.addAll(clump4);
    }

    // creates a small square clump, this is the building block of all clumps
    private Set<Sand> getSmallSquareClump(int midX, int midY) {
        Set<Sand> smallClump = new HashSet<>();
        for (int col = -SCSP/2; col< SCSP/2+1; col++) {
            int y = midY + col;
            for (int row = -SCSP/2; row< SCSP/2+1; row++) {
                int x = midX + row;
                smallClump.add(new Sand(sandType, x, y));
            }
        }
        return smallClump;
    }


    // MOVING THE CLUMP

    public void setCenter(int centerX, int centerY) {
        int deltaX = centerX-this.centerX;
        int deltaY = centerY-this.centerY;
        this.centerX = centerX;
        this.centerY = centerY;
        for (Sand sand : sands) sand.setPosition(sand.getX()+deltaX, sand.getY() + deltaY);
    }


    // POSITION CHECKS

    private int leftmostPixel() {
        return switch (clumpType) {
            case T, L1, L2 -> centerX - 3*SCSP/2;
            case S -> centerX - SCSP/2 - SCSP/2;
            case H -> centerX - SCSP - SCSP/2 - SCSP/2;
        };
    }

    private int rightmostPixel() {
        return switch (clumpType) {
            case T, L1, L2 -> centerX + 3*SCSP/2;
            case S -> centerX + SCSP;
            case H -> centerX + SCSP * 2;
        };
    }

    private int highestPixel() {
        return switch (clumpType) {
            case T, L1, L2, S -> centerY + SCSP;
            case H -> centerY + SCSP/2;
        };
    }

    private int lowestPixel() {
        return switch (clumpType) {
            case H -> centerY - SCSP/2;
            case S, L1, L2, T -> centerY - SCSP/2 - SCSP/2;
        };
    }

    public boolean clumpInsideBoard() {
        return leftmostPixel()>=0 && rightmostPixel()<Board.X_PIXEL && lowestPixel()>=0 && highestPixel()<Board.Y_PIXEL;
    }

    // checks if clump is inside the board and does not intersect with other sand
    public boolean isLegalPlacement(Sand[][] sandMap) {
        if (!clumpInsideBoard()) return false;
        for (Sand s : sands) {
            if (sandMap[s.getY()][s.getX()] != null) return false;
        }
        return true;
    }

    public void clampInsideBounds(int minX, int minY, int maxX, int maxY) {

        int dx = 0, dy = 0;

        if (rightmostPixel() > maxX) {
            dx = maxX - rightmostPixel();
        } else if (leftmostPixel() < minX) {
            dx = minX - leftmostPixel();
        }

        if (highestPixel() > maxY) {
            dy = maxY - highestPixel();
        } else if (lowestPixel() < minY) {
            dy = minY - lowestPixel();
        }

        setCenter(getCenterX() + dx, getCenterY() + dy);

    }


    // DRAW METHODS

    public void draw(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(getSandColor(sandType));
        for (Sand sand : sands) {
            shapeRenderer.rect(sand.getX() * SAND_SIDE, sand.getY() * SAND_SIDE, SAND_SIDE, SAND_SIDE);
        }
    }

    public void drawSmall(ShapeRenderer shapeRenderer) {

        shapeRenderer.setColor(getSandColor(sandType));

        float sandSide = SAND_SIDE/2f;
        for (Sand sand : sands) {
            float dx = centerX - sand.getX(), dy = centerY - sand.getY();
            shapeRenderer.rect((centerX - dx/2) * SAND_SIDE, (centerY - dy/2) * SAND_SIDE, sandSide, sandSide);
        }

    }

}
