package boulderdash.controllers;

import boulderdash.models.LevelModel;

/**
 * Updates position of all elements displayed on the map, according to their
 * next potential position. Each object has a weight, which is used to compare
 * their power to destroy in the food chain. Sorry for that Darwinism.
 */
public class RockfordUpdateController {
    private final LevelModel levelModel;
    private int rockfordPositionX;
    private int rockfordPositionY;
    private boolean rockfordHasMoved;

    /**
     * @param levelModel Level model
     */
    public RockfordUpdateController(LevelModel levelModel) {
        this.levelModel = levelModel;
        rockfordHasMoved = false;
    }

    /**
     * Applies the latest move of Rockford, if there is one. It is dropped if something has moved into the way
     * since the key was pressed. Called by the game loop.
     */
    public void applyPendingMove() {
        if (rockfordHasMoved) {
            if (levelModel.canRockfordEnter(rockfordPositionX, rockfordPositionY)) {
                levelModel.setPositionOfRockford(rockfordPositionX, rockfordPositionY);
            }
            rockfordHasMoved = false;
        }
    }

    /**
     * Moves Rockford on the next move tick of the game loop
     *
     * @param rockfordPositionX Next horizontal position on the grid
     * @param rockfordPositionY Next vertical position on the grid
     */
    public void moveRockford(int rockfordPositionX, int rockfordPositionY) {
        this.rockfordPositionX = rockfordPositionX;
        this.rockfordPositionY = rockfordPositionY;
        rockfordHasMoved = true;
    }
}
