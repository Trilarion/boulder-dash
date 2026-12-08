package boulderdash.helpers;

import java.util.List;
import java.io.IOException;
import boulderdash.views.LevelEditorView;
import boulderdash.views.MenuLevelSelector;
import org.jetbrains.annotations.NotNull;

/**
 * Level selector helper
 */
public class LevelSelectorHelper {
    private final LevelEditorView levelEditorView;

    public LevelSelectorHelper(LevelEditorView levelEditorView) {
        this.levelEditorView = levelEditorView;
    }

    /**
     * Lists available levels and store them in instance context
     *
     * @return Available levels
     */
    private static String @NotNull [] listAvailableLevels() {
        LevelStore levelStore = LevelStore.getDefault();
        List<String> levelIds;
        try {
            levelIds = levelStore.listLevelIds();
        } catch (IOException e) {
            ErrorReporter.report("Saved levels could not be listed in " + levelStore.userLevelDirectory(), e);
            levelIds = levelStore.listBundledLevelIds();
        }
        return levelIds.toArray(String[]::new);
    }

    /**
     * Creates the level list
     *
     * @return Level list selector
     */
    public @NotNull MenuLevelSelector createLevelList() { // TODO this can become static and later go into a helper class
        String[] availableLevels = listAvailableLevels();

        // Proceed available levels listing
        MenuLevelSelector menuLevelList = new MenuLevelSelector(availableLevels, levelEditorView);

        if (availableLevels.length > 0) {
            menuLevelList.setChoiceValue(availableLevels[0]);
            menuLevelList.setSelectedIndex(0);
        }

        menuLevelList.addActionListener(menuLevelList);

        return menuLevelList;
    }
}
