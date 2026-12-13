package boulderdash.views;

import boulderdash.Options;
import boulderdash.models.LevelModel;
import boulderdash.utils.Observer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import org.jetbrains.annotations.NotNull;

/**
 * Draws the grid of a level, and draws it again whenever the level model notifies a change.
 */
public abstract class GroundView extends Canvas implements Observer<String> {
    private final LevelModel levelModel;

    /**
     * @param levelModel Level model
     */
    public GroundView(@NotNull LevelModel levelModel) {
        super(levelModel.getSizeWidth() * Options.SPRITE_SIZE_X, levelModel.getSizeHeight() * Options.SPRITE_SIZE_Y);
        this.levelModel = levelModel;
        this.levelModel.addObserver(this);

        setFocusTraversable(true);
        // keeps the pixels of the sprites sharp on scaled displays
        getGraphicsContext2D().setImageSmoothing(false);
        draw();
    }

    /**
     * Draws the map
     */
    private void draw() {
        GraphicsContext g = getGraphicsContext2D();
        // clearing everything also drops drawing commands that were not shown yet, e.g. of a minimized window
        g.clearRect(0, 0, getWidth(), getHeight());

        for (int x = 0; x < levelModel.getSizeWidth(); x++) {
            for (int y = 0; y < levelModel.getSizeHeight(); y++) {
                g.drawImage(levelModel.getImage(x, y), x * Options.SPRITE_SIZE_X, y * Options.SPRITE_SIZE_Y);
            }
        }

        if (levelModel.getMode() == LevelModel.Mode.EDITOR && levelModel.getShowCursor()) {
            g.drawImage(
                    levelModel.getCursorImage(),
                    (levelModel.getCursorXPosition() + Options.BORDER_SIZE) * Options.SPRITE_SIZE_X,
                    (levelModel.getCursorYPosition() + Options.BORDER_SIZE) * Options.SPRITE_SIZE_Y
            );
        }
    }

    /**
     * Updates the view
     */
    @Override
    public void update(@NotNull String notification) {
        draw();
    }

    public LevelModel getLevelModel() {
        return levelModel;
    }
}
