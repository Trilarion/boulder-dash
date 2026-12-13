package boulderdash.controllers;

import boulderdash.Options;
import boulderdash.models.LevelModel;
import javafx.animation.AnimationTimer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Runs a game: on every tick, on the JavaFX thread, it moves Rockford, makes boulders and diamonds fall and
 * animates the sprites. As all of this happens on the JavaFX thread, the model is never changed while it is
 * painted.
 */
public class GameLoop {
    private static final long TICK_NANOS = TimeUnit.MILLISECONDS.toNanos(Options.TICK_MILLIS);
    /**
     * Ticks that can be made up for if the loop is late. Further ones are dropped, so that the game does not
     * jump ahead after the application was blocked, e.g. while the computer was asleep.
     */
    private static final int MAX_LATE_TICKS = 2;

    private final LevelModel levelModel;
    private final RockfordUpdateController rockfordUpdateController;
    private final BoulderAndDiamondController boulderAndDiamondController;
    private final Consumer<Boolean> onGameOver;
    // null while the loop is not running
    private @Nullable AnimationTimer timer;
    private long nextTickTime;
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
    }

    /**
     * Starts the game
     */
    public void start() {
        nextTickTime = System.nanoTime() + TICK_NANOS;
        // created here, as it needs a running JavaFX application, unlike the rest of the loop
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // called for every displayed frame, not at the rate of the ticks
                advanceTo(System.nanoTime());
            }
        };
        timer.start();
    }

    /**
     * Stops the game, without reporting a result
     */
    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    /**
     * Does the ticks that are due
     *
     * @param time Current time (ns)
     */
    private void advanceTo(long time) {
        for (int i = dueTicks(nextTickTime, time); i > 0 && timer != null; i--) {
            nextTickTime += TICK_NANOS;
            tick();
        }
        if (time - nextTickTime >= 0) {
            // too late to catch up, drop the missed ticks
            nextTickTime = time + TICK_NANOS;
        }
    }

    /**
     * Gets how many ticks to do now, at most one regular tick and {@link #MAX_LATE_TICKS} late ones
     *
     * @param nextTickTime Time of the next tick (ns)
     * @param time         Current time (ns)
     * @return Number of ticks
     */
    static int dueTicks(long nextTickTime, long time) {
        long late = time - nextTickTime;
        return late < 0 ? 0 : (int) Math.min(late / TICK_NANOS, MAX_LATE_TICKS) + 1;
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
