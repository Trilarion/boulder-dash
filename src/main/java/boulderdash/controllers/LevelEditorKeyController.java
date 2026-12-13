package boulderdash.controllers;

import boulderdash.models.LevelModel;
import boulderdash.views.LevelEditorView;
import javafx.scene.input.KeyEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Manages the key-events controller.
 */
public class LevelEditorKeyController {
    private final LevelModel levelModel;
    private final LevelEditorView levelEditorView;
    private boolean capLocks;

    /**
     * @param levelModel      Level model
     * @param levelEditorView Level editor view
     */
    public LevelEditorKeyController(LevelModel levelModel, LevelEditorView levelEditorView) {
        this.levelModel = levelModel;
        capLocks = false;
        this.levelEditorView = levelEditorView;
    }

    /**
     * Handles the 'key pressed' event
     *
     * @param e Key event
     */
    public void keyPressed(@NotNull KeyEvent e) {
        switch (e.getCode()) {
            case UP -> levelModel.decrementCursorYPosition();
            case DOWN -> levelModel.incrementCursorYPosition();
            case LEFT -> levelModel.decrementCursorXPosition();
            case RIGHT -> levelModel.incrementCursorXPosition();
            case SPACE -> levelModel.triggerBlockChange(levelEditorView.getPickedBlockValue());
            case SHIFT -> capLocks = !capLocks;
            default -> {
            }
        }

        // Hold block change (quick edit)
        if (capLocks) {
            levelModel.triggerBlockChange(levelEditorView.getPickedBlockValue());
        }

        // otherwise the arrow keys would also move the keyboard focus
        e.consume();
    }
}
