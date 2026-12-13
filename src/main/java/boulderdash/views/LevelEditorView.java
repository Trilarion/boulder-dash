package boulderdash.views;

import boulderdash.Options;
import boulderdash.helpers.ErrorReporter;
import boulderdash.exceptions.LevelLoadException;
import boulderdash.controllers.LevelEditorController;
import boulderdash.controllers.NavigationBetweenViewController;
import boulderdash.helpers.LevelSelectorHelper;
import boulderdash.models.LevelModel;
import boulderdash.ui.UIHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Specifies the level editor view.
 */
public class LevelEditorView extends Stage {
    private final NavigationBetweenViewController nav;
    private final @NotNull LevelEditorGroundView fieldPanel;
    private final ComboBox<String> menuLevelSelector;
    private @Nullable String selectedLevel;
    // level picked in the selector that could not be loaded, the editor still shows the previous one
    private @Nullable String unloadableLevel;

    private String pickedBlockValue;

    public LevelEditorView(LevelEditorController levelEditorController, LevelModel levelModel, NavigationBetweenViewController nav) {
        this.nav = nav;

        // initializes the view layout
        setTitle(Options.TITLE_PREFIX + "Level Editor");
        getIcons().add(AppIcon.load());
        UIHelper.exitOnClose(this);

        // List of levels. Nothing is selected for a new level, so that every level can be picked.
        menuLevelSelector = LevelSelectorHelper.createLevelList();
        menuLevelSelector.getSelectionModel().clearSelection();
        menuLevelSelector.setOnAction(e -> menuLevelSelectorChanged());

        // Field + select panels
        fieldPanel = new LevelEditorGroundView(levelModel, this);
        menuLevelSelector.setOnHidden(e -> fieldPanel.requestFocus());

        // Add actions
        HBox actionsComponent = new HBox(Options.SPACING,
                menuLevelSelector,
                UIHelper.createButton("Save", levelEditorController::save),
                UIHelper.createButton("Delete", levelEditorController::delete),
                UIHelper.createButton("New level", levelEditorController::newLevel),
                UIHelper.createButton("Menu", levelEditorController::showMenu),
                UIHelper.createButton("Help", levelEditorController::showHelp));
        actionsComponent.setPadding(new Insets(Options.SPACING));
        // the arrow keys and space belong to the game field
        actionsComponent.getChildren().forEach(node -> node.setFocusTraversable(false));

        VBox selectPanel = new VBox(new AssetsLevelEditorComponent(this), actionsComponent);
        selectPanel.setAlignment(Pos.CENTER);

        // Add top components
        BorderPane root = new BorderPane(fieldPanel);
        root.setLeft(selectPanel);

        // the window takes the size of its content and is centered
        setScene(new Scene(root));
        setResizable(false);

        fieldPanel.requestFocus();
    }

    /**
     * Gets the level editor field view
     *
     * @return Level editor field view
     */
    public LevelEditorGroundView getLevelEditorGroundView() {
        return fieldPanel;
    }

    /**
     * Gets picked block value
     *
     * @return Picked block value
     */
    public String getPickedBlockValue() {
        return pickedBlockValue;
    }

    /**
     * Sets picked block value
     *
     * @param pickedBlockValue Picked block value
     */
    public void setPickedBlockValue(String pickedBlockValue) {
        this.pickedBlockValue = pickedBlockValue;
    }

    /**
     * Opens a level in a new editor window and closes this one
     *
     * @param selectedLevelValue Level to open, null for a new one
     * @return False if the level could not be loaded, the current one then stays open
     */
    public boolean openedLevelChange(@Nullable String selectedLevelValue) {
        LevelModel pickedLevelModel;

        if (selectedLevelValue != null && !selectedLevelValue.isEmpty()) {
            // Load existing model
            try {
                pickedLevelModel = new LevelModel(selectedLevelValue, nav.getAudioLoadHelper(), LevelModel.Mode.EDITOR);
            } catch (LevelLoadException e) {
                ErrorReporter.report("The level could not be opened", e);
                return false;
            }
        } else {
            // New blank model for editor
            pickedLevelModel = new LevelModel(nav.getAudioLoadHelper());
        }

        pickedLevelModel.setShowCursor(true);
        pickedLevelModel.setMode(LevelModel.Mode.EDITOR);

        // Hide old view
        close();

        LevelEditorView nextView = new LevelEditorController(pickedLevelModel, nav).getLevelEditorView();
        nextView.selectedLevel = selectedLevelValue;
        nextView.menuLevelSelector.setValue(selectedLevelValue);
        nextView.show();
        return true;
    }

    /**
     * Menu level selector change handler
     */
    private void menuLevelSelectorChanged() {
        String selectedLevelValue = menuLevelSelector.getValue();

        unloadableLevel = null;

        // Nothing selected, as for a new level, or value didn't change?
        if (selectedLevelValue == null || selectedLevelValue.equals(selectedLevel)) {
            return;
        }

        if (!openedLevelChange(selectedLevelValue)) {
            unloadableLevel = selectedLevelValue;
        }
    }

    /**
     * Gets the level that the delete action applies to. This is the opened level, or the one picked in
     * the selector if it could not be loaded, as it could not be removed otherwise.
     *
     * @return Level to delete, null for a level that was never saved
     */
    public @Nullable String getLevelToDelete() {
        return unloadableLevel != null ? unloadableLevel : selectedLevel;
    }

    /**
     * Gets selected level
     *
     * @return Selected level
     */
    public String getSelectedLevel() {
        return selectedLevel;
    }
}
