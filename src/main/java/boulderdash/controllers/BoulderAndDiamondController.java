package boulderdash.controllers;

import boulderdash.models.ElementType;
import boulderdash.helpers.Sound;
import boulderdash.helpers.AudioLoadHelper;
import boulderdash.models.DirtModel;
import boulderdash.models.DisplayableElementModel;
import boulderdash.models.LevelModel;

/**
 * Updates position of all elements displayed on the map, according to their
 * next potential position. Each object has a weight, which is used to compare
 * their power to destroy in the food chain.
 */
public class BoulderAndDiamondController {
    private final LevelModel levelModel;
    private final AudioLoadHelper audioLoadHelper;
    // cells that received an element in the current round, so that it does not act again in that round
    private boolean[][] handled;

    /**
     * @param levelModel Level model
     */
    public BoulderAndDiamondController(LevelModel levelModel, AudioLoadHelper audioLoadHelper) {
        this.levelModel = levelModel;
        this.audioLoadHelper = audioLoadHelper;
    }

    /**
     * Makes boulders and diamonds fall and walls expand, one round. Called by the game loop. Every element
     * acts at most once per round.
     */
    public void step() {
        handled = new boolean[levelModel.getSizeWidth()][levelModel.getSizeHeight()];
        /*
         * Scan the ground to detect the boulders & the diamonds, then make them
         * fall if necessary
         * Note: scan of the ground upside down: we want things to fall slowly!
         */
        for (int x = levelModel.getSizeWidth() - 1; x >= 0; x--) {
            for (int y = levelModel.getSizeHeight() - 1; y >= 0; y--) {
                if (handled[x][y]) {
                    continue;
                }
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
                    expandWall(x, y);
                }
            }
        }
    }

    /**
     * Marks a cell that received an element in this round
     *
     * @param x Horizontal position
     * @param y Vertical position
     */
    private void markHandled(int x, int y) {
        handled[x][y] = true;
    }

    /**
     * Expand the wall at left & right
     *
     * @param x Horizontal position
     * @param y Vertical position
     */
    private void expandWall(int x, int y) {
        if (levelModel.getGroundLevelModel()[x - 1][y].getType() == ElementType.EMPTY) {
            levelModel.expandThisWallToLeft(x, y);
            markHandled(x - 1, y);
        }
        if (levelModel.getGroundLevelModel()[x + 1][y].getType() == ElementType.EMPTY) {
            levelModel.expandThisWallToRight(x, y);
            markHandled(x + 1, y);
        }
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
            markHandled(x, y + 1);
        } else if (typeBelow == ElementType.BOULDER) {
            // Boulders have to roll if they hit another boulder
            if (levelModel.getGroundLevelModel()[x - 1][y + 1].getType() == ElementType.EMPTY) {
                levelModel.makeThisBoulderSlideLeft(x, y);
                markHandled(x - 1, y + 1);
            } else if (levelModel.getGroundLevelModel()[x + 1][y + 1].getType() == ElementType.EMPTY) {
                levelModel.makeThisBoulderSlideRight(x, y);
                markHandled(x + 1, y + 1);
            }
        } else if (typeBelow == ElementType.ROCKFORD && levelModel.getGroundLevelModel()[x][y].isFalling()) {
            levelModel.explodeGround(x, y + 1);

            audioLoadHelper.playSound(Sound.DIE);
            levelModel.setGameRunning(false);
        } else if (typeBelow == ElementType.MAGIC_WALL) {
            if (levelModel.getGroundLevelModel()[x][y].getType() == ElementType.BOULDER
                    && (levelModel.getGroundLevelModel()[x][y + 2].getType() == ElementType.DIRT ||
                    levelModel.getGroundLevelModel()[x][y + 2].getType() == ElementType.EMPTY)) {
                if (levelModel.getGroundLevelModel()[x][y].isConvertible()) {
                    levelModel.transformThisBoulderIntoADiamond(x, y);
                    markHandled(x, y + 2);
                } else {
                    levelModel.deleteThisBoulder(x, y);
                }
            }
        } else if (elementBelow.isDestructible() && typeBelow != ElementType.DIRT && levelModel.getGroundLevelModel()[x][y].isFalling()) {
            levelModel.explodeThisBrickWall(x, y);
        } else if (typeLeft == ElementType.ROCKFORD && levelModel.getRockford().isRunningRight() && levelModel.getGroundLevelModel()[x + 1][y].getType() == ElementType.EMPTY) {
            levelModel.moveThisBoulderToRight(x, y);
            markHandled(x + 1, y);
        } else if (typeRight == ElementType.ROCKFORD && levelModel.getRockford().isRunningLeft() && levelModel.getGroundLevelModel()[x - 1][y].getType() == ElementType.EMPTY) {
            levelModel.moveThisBoulderToLeft(x, y);
            markHandled(x - 1, y);
        } else {
            levelModel.getGroundLevelModel()[x][y].setFalling(false);
        }
    }
}
