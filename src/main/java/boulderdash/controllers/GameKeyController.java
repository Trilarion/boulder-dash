package boulderdash.controllers;

import boulderdash.models.LevelModel;
import boulderdash.models.RockfordModel;
import javafx.scene.input.KeyEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Manages the key-events controller.
 */
public class GameKeyController {
    private final LevelModel levelModel;
    private final @NotNull RockfordUpdateController rockfordUpdateController;

    /**
     * @param levelModel               Level model
     * @param rockfordUpdateController Applies the moves of Rockford on the game loop
     */
    public GameKeyController(LevelModel levelModel, @NotNull RockfordUpdateController rockfordUpdateController) {
        this.levelModel = levelModel;
        this.rockfordUpdateController = rockfordUpdateController;
    }

    /**
     * Handles the 'key pressed' event
     *
     * @param e Key event
     */
    public void keyPressed(@NotNull KeyEvent e) {
        RockfordModel rockford = levelModel.getRockford();

        switch (e.getCode()) {
            case UP -> move(0, -1, rockford::startRunningUp);
            case DOWN -> move(0, 1, rockford::startRunningDown);
            case LEFT -> move(-1, 0, rockford::startRunningLeft);
            case RIGHT -> move(1, 0, rockford::startRunningRight);
            default -> {
            }
        }

        // otherwise the arrow keys would also move the keyboard focus
        e.consume();
    }

    /**
     * Moves Rockford, if nothing is in the way
     *
     * @param dx           Horizontal step
     * @param dy           Vertical step
     * @param startRunning Starts the animation in this direction
     */
    private void move(int dx, int dy, Runnable startRunning) {
        int x = levelModel.getRockfordPositionX() + dx;
        int y = levelModel.getRockfordPositionY() + dy;

        if (levelModel.getGroundLevelModel()[x][y].getPriority() < levelModel.getRockford().getPriority()) {
            rockfordUpdateController.moveRockford(x, y);
            startRunning.run();
        }
    }

    /**
     * Handles the 'key released' event
     *
     * @param e Key event
     */
    public void keyReleased(@NotNull KeyEvent e) {
        levelModel.getRockford().startStaying();
    }
}
