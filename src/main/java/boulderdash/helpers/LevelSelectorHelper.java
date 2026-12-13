package boulderdash.helpers;

import java.util.List;
import java.io.IOException;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

/**
 * Level selector helper
 */
public final class LevelSelectorHelper {

    private LevelSelectorHelper() {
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
     * Creates the level list. The first level, if any, is selected.
     *
     * @return Level list selector
     */
    public static @NotNull JComboBox<String> createLevelList() {
        return new JComboBox<>(listAvailableLevels());
    }
}
