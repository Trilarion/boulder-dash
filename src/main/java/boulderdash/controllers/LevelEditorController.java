package boulderdash.controllers;

import boulderdash.helpers.AudioLoadHelper;
import boulderdash.helpers.ErrorReporter;
import boulderdash.exceptions.LevelConstraintNotRespectedException;
import boulderdash.helpers.LevelSaveHelper;
import boulderdash.helpers.LevelStore;
import boulderdash.models.LevelModel;
import boulderdash.ui.UIHelper;
import boulderdash.views.HelpView;
import boulderdash.views.LevelEditorView;

import java.io.IOException;

/**
 * Manages the level editor controller.
 */
public class LevelEditorController {
    private final LevelModel levelModel;
    private final NavigationBetweenViewController nav;
    private final LevelEditorView levelEditorView;

    /**
     * @param levelModel Level model
     */
    public LevelEditorController(LevelModel levelModel, NavigationBetweenViewController nav) {
        this.levelModel = levelModel;
        this.levelModel.setShowCursor(true);

        this.nav = nav;
        this.nav.getAudioLoadHelper().stopMusic();

        levelEditorView = new LevelEditorView(this, levelModel, nav);

        // Pre-bind event watcher (hack to fix a Java issue)
        this.levelModel.decrementCursorXPosition();
    }

    /**
     * Leaves the editor and goes back to the menu
     */
    public void showMenu() {
        nav.setMenuView();
        levelEditorView.close();
        nav.getAudioLoadHelper().startMusic(AudioLoadHelper.GAME_MUSIC);
    }

    /**
     * Saves the level, a new one under a new identifier
     */
    public void save() {
        // Check constraints
        try {
            levelModel.checkConstraints();

            // Save action (direct save)
            String levelId = levelEditorView.getSelectedLevel();
            LevelSaveHelper levelSave;

            if (levelId == null || levelId.isEmpty()) {
                // Create a new level
                levelSave = new LevelSaveHelper(levelModel.getGroundLevelModel());
            } else {
                // Overwrite existing level (a bundled level gets a user copy that takes precedence)
                levelSave = new LevelSaveHelper(levelId, levelModel.getGroundLevelModel());
            }

            showInfo("Level " + levelSave.getLevelId() + " saved");
            levelEditorView.openedLevelChange(levelSave.getLevelId());
        } catch (LevelConstraintNotRespectedException e) {
            UIHelper.showMessage(levelEditorView, "Error", e.getMessage());
        } catch (IOException e) {
            ErrorReporter.report("Level could not be saved to " + LevelStore.getDefault().userLevelDirectory(), e);
        }
        levelEditorView.getLevelEditorGroundView().requestFocus();
    }

    /**
     * Deletes the level. Levels that ship with the game cannot be deleted, only the changes to them.
     */
    public void delete() {
        deleteLevel(levelEditorView.getLevelToDelete());
        levelEditorView.getLevelEditorGroundView().requestFocus();
    }

    private void deleteLevel(String levelId) {
        if (levelId == null || levelId.isEmpty()) {
            showInfo("Level not yet saved, no need to delete it!");
            return;
        }

        LevelStore levelStore = LevelStore.getDefault();
        boolean bundled = levelStore.isBundled(levelId);

        if (!levelStore.isUserLevel(levelId)) {
            showInfo("Level " + levelId + " ships with the game and can't be deleted.");
            return;
        }

        try {
            levelStore.deleteUserLevel(levelId);
        } catch (IOException e) {
            showInfo("Level could not be deleted: " + e.getMessage());
            return;
        }

        if (bundled) {
            showInfo("Your changes to level " + levelId + " were deleted, the original level is back.");
            levelEditorView.openedLevelChange(levelId);
        } else {
            showInfo("Level deleted!");
            levelEditorView.openedLevelChange(null);
        }
    }

    private void showInfo(String message) {
        UIHelper.showMessage(levelEditorView, "Info", message);
    }

    /**
     * Opens the help
     */
    public void showHelp() {
        new HelpView();
        levelEditorView.getLevelEditorGroundView().requestFocus();
    }

    /**
     * Starts a new level
     */
    public void newLevel() {
        levelEditorView.openedLevelChange(null);
    }

    /**
     * Gets the level editor view
     *
     * @return Level editor view
     */
    public LevelEditorView getLevelEditorView() {
        return levelEditorView;
    }
}
