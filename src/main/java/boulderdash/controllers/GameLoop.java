package boulderdash.controllers;

import boulderdash.Options;
import boulderdash.models.LevelModel;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.util.function.Consumer;

/**
 * Runs a game: on every tick of a Swing timer, so on the event thread, it moves Rockford, makes boulders and
 * diamonds fall and animates the sprites. As all of this happens on the event thread, the model is never
 * changed while it is painted.
 */
public class GameLoop {
    private final LevelModel levelModel;
    private final RockfordUpdateController rockfordUpdateController;
    private final BoulderAndDiamondController boulderAndDiamondController;
    private final Consumer<Boolean> onGameOver;
    private final Timer timer;
    private long tickCount;
    private int endTicksLeft = Options.END_TICKS;

    /**
     * @param levelModel                  Level model of the game
     * @param rockfordUpdateController    Applies the moves of Rockford
     * @param boulderAndDiamondController Makes boulders and diamonds fall
     * @param onGameOver                  Called once when the game ended by itself, with true if it was won
     */
    public GameLoop(@NotNull LevelModel levelModel, @NotNull RockfordUpdateController rockfordUpdateController,
                    @NotNull BoulderAndDiamondController boulderAndDiamondController,
                    @NotNull Consumer<Boolean> onGameOver) {
        this.levelModel = levelModel;
        this.rockfordUpdateController = rockfordUpdateController;
        this.boulderAndDiamondController = boulderAndDiamondController;
        this.onGameOver = onGameOver;
        timer = new Timer(Options.TICK_MILLIS, e -> tick());
    }

    /**
     * Starts the game
     */
    public void start() {
        timer.start();
    }

    /**
     * Stops the game, without reporting a result
     */
    public void stop() {
        timer.stop();
    }

    /**
     * Advances the game by one tick. Once the game has ended, it reports the result after a short delay, so
     * that the final state can be seen, and stops.
     */
    void tick() {
        if (!levelModel.isGameRunning()) {
            if (endTicksLeft > 0 && --endTicksLeft == 0) {
                stop();
                onGameOver.accept(!levelModel.getRockford().getHasExploded());
            }
            return;
        }
        if (levelModel.getGamePaused()) {
            return;
        }

        tickCount++;
        if (tickCount % Options.ROCKFORD_TICKS == 0) {
            rockfordUpdateController.applyPendingMove();
        }
        if (levelModel.isGameRunning() && tickCount % Options.PHYSICS_TICKS == 0) {
            boulderAndDiamondController.step();
        }
        levelModel.animateSprites();
    }
}
