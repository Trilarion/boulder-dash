package boulderdash.views;

import boulderdash.Options;
import boulderdash.models.LevelModel;
import boulderdash.ui.UIHelper;
import boulderdash.utils.Observer;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;

/**
 * FieldView, created by controller; we notice that we don't need to make
 * levelModel observable; Because of the sprites we have to refresh the game
 * windows very often so don't need of observers/observable mechanism
 * <p>
 * This view is basically drawing into the Frame the levelModel.
 */
public abstract class GroundView extends JPanel implements Observer<String> {
    private final LevelModel levelModel;

    /**
     * @param levelModel Level model
     */
    public GroundView(LevelModel levelModel) {
        this.levelModel = levelModel;
        this.levelModel.addObserver(this);
    }

    /**
     * Paints the map
     *
     * @param g Map graphical object
     */
    public void paint(@NotNull Graphics g) {
        int width = levelModel.getSizeWidth();
        int height = levelModel.getSizeHeight();
        /*
          Draws the map

          @param width  Map width
         * @param height Map height
         * @param g      Map graphical object
         */

        // Draw items
        if (levelModel.getMode() == LevelModel.Mode.GAME) {
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    g.drawImage(levelModel.getImage(x, y), (x * Options.SPRITE_SIZE_X), (y * Options.SPRITE_SIZE_Y), this);
                }
            }

            if (!levelModel.isGameRunning()) {
                if (!levelModel.getRockford().getHasExploded()) {
                    UIHelper.displayWin();
                } else {
                    UIHelper.displayLose();
                }
            }
        } else {
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    g.drawImage(levelModel.getImage(x, y), (x * Options.SPRITE_SIZE_X), (y * Options.SPRITE_SIZE_Y), this);
                }
            }
            if (levelModel.getShowCursor()) {
                g.drawImage(
                        levelModel.getCursorImage(),
                        ((levelModel.getCursorXPosition() + Options.BORDER_SIZE) * Options.SPRITE_SIZE_X),
                        ((levelModel.getCursorYPosition() + Options.BORDER_SIZE) * Options.SPRITE_SIZE_Y),
                        this
                );
            }
        }
    }

    /**
     * Updates the view
     */
    @Override
    public void update(@NotNull String notification) {
        repaint();
    }

    public LevelModel getLevelModel() {
        return levelModel;
    }
}