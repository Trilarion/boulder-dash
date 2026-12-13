package boulderdash.client.view;

import boulderdash.model.Direction;
import boulderdash.model.Level;
import boulderdash.model.Position;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Draws a level.
 */
final class LevelCanvas extends Canvas {
    private final Sprites sprites = new Sprites();

    LevelCanvas() {
        setFocusTraversable(true);
        // keeps the pixels of the sprites sharp on scaled displays
        getGraphicsContext2D().setImageSmoothing(false);
    }

    /**
     * Draws a level of a game
     *
     * @param level             Level
     * @param rockfordDirection Direction in which Rockford runs, null if he stands
     * @param tick              Ticks since the start of the game
     */
    void draw(@NotNull Level level, @Nullable Direction rockfordDirection, long tick) {
        fitTo(level);
        GraphicsContext g = getGraphicsContext2D();
        // clearing everything also drops drawing commands that were not shown yet, e.g. of a minimized window
        g.clearRect(0, 0, getWidth(), getHeight());

        for (int x = 0; x < level.getWidth(); x++) {
            for (int y = 0; y < level.getHeight(); y++) {
                g.drawImage(sprites.get(level.get(x, y).getType(), rockfordDirection, tick),
                        x * Sprites.SIZE, y * Sprites.SIZE);
            }
        }
    }

    /**
     * Draws a level with the cursor of the editor
     *
     * @param level  Level
     * @param cursor Position of the cursor
     */
    void draw(@NotNull Level level, @NotNull Position cursor) {
        draw(level, null, 0);
        getGraphicsContext2D().drawImage(sprites.cursor(), cursor.x() * Sprites.SIZE, cursor.y() * Sprites.SIZE);
    }

    /**
     * Takes the size of the level, and adapts the window to it
     */
    private void fitTo(Level level) {
        double width = level.getWidth() * Sprites.SIZE;
        double height = level.getHeight() * Sprites.SIZE;
        if (width == getWidth() && height == getHeight()) {
            return;
        }
        setWidth(width);
        setHeight(height);
        if (getScene() != null && getScene().getWindow() != null) {
            getScene().getWindow().sizeToScene();
        }
    }
}
