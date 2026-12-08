package boulderdash.views;

import boulderdash.Options;
import boulderdash.helpers.ErrorReporter;
import boulderdash.exceptions.LevelLoadException;
import boulderdash.controllers.LevelEditorController;
import boulderdash.controllers.NavigationBetweenViewController;
import boulderdash.helpers.LevelSelectorHelper;
import boulderdash.models.LevelModel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

/**
 * Specifies the level editor view.
 */
public class LevelEditorView extends JFrame {
    private static final int WIDTH_PIXELS = 984;
    private static final int HEIGHT_PIXELS = 454;
    private final NavigationBetweenViewController nav;
    private final @NotNull LevelEditorGroundView fieldPanel;
    private final MenuLevelSelector menuLevelSelector;
    private @Nullable String selectedLevel;
    // level picked in the selector that could not be loaded, the editor still shows the previous one
    private @Nullable String unloadableLevel;
    private LevelEditorController levelEditorController;
    private LevelModel levelModel;

    private String pickedBlockValue;

    public LevelEditorView(LevelEditorController levelEditorController, LevelModel levelModel, NavigationBetweenViewController nav) {
        this.levelEditorController = levelEditorController;
        this.levelModel = levelModel;
        this.nav = nav;

        // initializes the view layout
        setFocusable(true);
        setVisible(false);
        setResizable(false);
        setSize(WIDTH_PIXELS, HEIGHT_PIXELS);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle(Options.TITLE_PREFIX + "Level Editor");

        setIconImage(AppIcon.load());
        // Creates the view layout
        // List of levels
        LevelSelectorHelper levelSelectorHelper = new LevelSelectorHelper(this);
        menuLevelSelector = levelSelectorHelper.createLevelList();

        // Field + select panels
        fieldPanel = new LevelEditorGroundView(this.levelModel, this);
        JPanel selectPanel = new JPanel();

        AssetsLevelEditorComponent assetsComponent = new AssetsLevelEditorComponent(this);
        JPanel actionsComponent = new JPanel();

        // Add actions
        actionsComponent.add(menuLevelSelector);
        actionsComponent.add(createButton(LevelEditorController.SAVE_COMMAND, "Save"));
        actionsComponent.add(createButton(LevelEditorController.DELETE_COMMAND, "Delete"));
        actionsComponent.add(createButton(LevelEditorController.NEW_COMMAND, "New level"));
        actionsComponent.add(createButton(LevelEditorController.MENU_COMMAND, "Menu"));
        actionsComponent.add(createButton(LevelEditorController.HELP_COMMAND, "Help"));

        // Add select panel subcomponents
        selectPanel.setLayout(new BoxLayout(selectPanel, BoxLayout.Y_AXIS));

        selectPanel.add(assetsComponent);
        selectPanel.add(actionsComponent);

        // Add top components
        add(fieldPanel, BorderLayout.CENTER);
        add(selectPanel, BorderLayout.WEST);

        fieldPanel.grabFocus();
    }

    /**
     * Creates the given button
     *
     * @param id   Button identifier
     * @param name Button name
     * @return Created button
     */
    public @NotNull JButton createButton(String id, String name) {
        JButton button = new JButton(name);
        button.addActionListener(levelEditorController);
        button.setActionCommand(id);

        return button;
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
     * Change opened level
     *
     * @param selectedLevelValue Selected level value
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
        levelModel = pickedLevelModel;

        // Hide old view
        levelEditorController.getLevelEditorView().dispose();

        levelEditorController = new LevelEditorController(levelModel, nav);

        levelEditorController.getLevelEditorView().selectedLevel = selectedLevelValue;
        levelEditorController.getLevelEditorView().setVisible(true);
        levelEditorController.getLevelEditorView().fieldPanel.grabFocus();

        levelEditorController.getLevelEditorView().menuLevelSelector.setChoiceValue(selectedLevelValue);
        levelEditorController.getLevelEditorView().menuLevelSelector.setSelectedValue(selectedLevelValue);
        return true;
    }

    /**
     * Menu level selector change handler
     *
     * @param changedSelector Changed selector
     */
    public void menuLevelSelectorChanged(@NotNull MenuLevelSelector changedSelector) {
        String selectedLevelValue = changedSelector.getChoiceValue();

        unloadableLevel = null;

        // Value didn't change?
        if (selectedLevelValue.equals(selectedLevel)) {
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