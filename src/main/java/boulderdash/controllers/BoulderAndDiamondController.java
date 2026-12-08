package boulderdash.controllers;

import boulderdash.models.ElementType;
import boulderdash.helpers.Sound;
import boulderdash.Options;
import boulderdash.helpers.AudioLoadHelper;
import boulderdash.models.DirtModel;
import boulderdash.models.DisplayableElementModel;
import boulderdash.models.LevelModel;

/**
 * Updates position of all elements displayed on the map, according to their
 * next potential position. Each object has a weight, which is used to compare
 * their power to destroy in the food chain.
 */
public class BoulderAndDiamondController implements Runnable {
    private static final int DEATH_DELAY_MILLIS = 25;
    private final LevelModel levelModel;
    private final AudioLoadHelper audioLoadHelper;

    /**
     * @param levelModel Level model
     */
    public BoulderAndDiamondController(LevelModel levelModel, AudioLoadHelper audioLoadHelper) {
        this.levelModel = levelModel;
        this.audioLoadHelper = audioLoadHelper;

        // Start thread
        Thread elementMovingThread = new Thread(this);
        elementMovingThread.start();
    }

    /**
     * Watches for elements to be moved
     */
    public void run() {
        while (levelModel.isGameRunning()) {
            if (!levelModel.getGamePaused()) {
                /**
                 * Scan the ground to detect the boulders & the diamonds, then make them
                 * fall if necessary
                 * Note: scan of the ground upside down: we want things to fall slowly!
                 */
                for (int x = levelModel.getSizeWidth() - 1; x >= 0; x--) {
                    for (int y = levelModel.getSizeHeight() - 1; y >= 0; y--) {
                        // Gets the type of actual DisplayableElementModel object scanned
                        DisplayableElementModel elementModel = levelModel.getGroundLevelModel()[x][y];

                        if (elementModel == null) {
                            elementModel = new DirtModel();
                        }

                        ElementType type = elementModel.getType();

                        // If it is a boulder or a diamond...
                        if (type == ElementType.BOULDER || type == ElementType.DIAMOND) {
                            manageFall(x, y);
                        } else if (type == ElementType.EXPANDING_WALL) {
                            if (expandWall(x, y)) {
                                x -= 1; // TODO assignment to loop variable, is this good?
                            }
                        }
                    }
                }
            }
            try {
                Thread.sleep(Options.PHYSICS_DELAY_MILLIS); // TODO is this best practice? what to do better than sleep(time)
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /**
     * Expand the wall at left & right
     *
     * @param x Horizontal position
     * @param y Vertical position
     * @return Whether the wall expanded to the left only
     */
    private boolean expandWall(int x, int y) {
        boolean toLeft = levelModel.getGroundLevelModel()[x - 1][y].getType() == ElementType.EMPTY;
        boolean toRight = levelModel.getGroundLevelModel()[x + 1][y].getType() == ElementType.EMPTY;

        if (toLeft) {
            levelModel.expandThisWallToLeft(x, y);
        }
        if (toRight) {
            levelModel.expandThisWallToRight(x, y);
        }
        return toLeft && !toRight;
    }

    /**
     * Manages the fall of elements
     *
     * @param x Horizontal position
     * @param y Vertical position
     */
    private void manageFall(int x, int y) {
        // Get informed about Rockford surroundings
        DisplayableElementModel elementBelow = levelModel.getGroundLevelModel()[x][y + 1];
        DisplayableElementModel elementLeft = levelModel.getGroundLevelModel()[x - 1][y];
        DisplayableElementModel elementRight = levelModel.getGroundLevelModel()[x + 1][y];

        ElementType typeBelow = elementBelow.getType();
        ElementType typeLeft = elementLeft.getType();
        ElementType typeRight = elementRight.getType();

        // Then, process in case of the surrounding
        if (typeBelow == ElementType.EMPTY) {
            levelModel.makeThisDisplayableElementFall(x, y);
        } else if (typeBelow == ElementType.BOULDER) {
            // Boulders have to roll if they hit another boulder
            if (levelModel.getGroundLevelModel()[x - 1][y + 1].getType() == ElementType.EMPTY) {
                levelModel.makeThisBoulderSlideLeft(x, y);
            } else if (levelModel.getGroundLevelModel()[x + 1][y + 1].getType() == ElementType.EMPTY) {
                levelModel.makeThisBoulderSlideRight(x, y);
            }
        } else if (typeBelow == ElementType.ROCKFORD && levelModel.getGroundLevelModel()[x][y].isFalling()) {
            levelModel.explodeGround(x, y + 1);

            audioLoadHelper.playSound(Sound.DIE);

            try {
                Thread.sleep(DEATH_DELAY_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            levelModel.setGameRunning(false);
        } else if (typeBelow == ElementType.MAGIC_WALL) {
            if (levelModel.getGroundLevelModel()[x][y].getType() == ElementType.BOULDER
                    && (levelModel.getGroundLevelModel()[x][y + 2].getType() == ElementType.DIRT ||
                    levelModel.getGroundLevelModel()[x][y + 2].getType() == ElementType.EMPTY)) {
                if (levelModel.getGroundLevelModel()[x][y].isConvertible()) {
                    levelModel.transformThisBoulderIntoADiamond(x, y);
                } else {
                    levelModel.deleteThisBoulder(x, y);
                }
            }
        } else if (elementBelow.isDestructible() && typeBelow != ElementType.DIRT && levelModel.getGroundLevelModel()[x][y].isFalling()) {
            levelModel.explodeThisBrickWall(x, y);
        } else if (typeLeft == ElementType.ROCKFORD && levelModel.getRockford().isRunningRight() && levelModel.getGroundLevelModel()[x + 1][y].getType() == ElementType.EMPTY) {
            levelModel.moveThisBoulderToRight(x, y);
        } else if (typeRight == ElementType.ROCKFORD && levelModel.getRockford().isRunningLeft() && levelModel.getGroundLevelModel()[x - 1][y].getType() == ElementType.EMPTY) {
            levelModel.moveThisBoulderToLeft(x, y);
        } else {
            levelModel.getGroundLevelModel()[x][y].setFalling(false);
        }
    }
}
