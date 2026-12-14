package boulderdash.client.viewmodel;

import boulderdash.client.service.AudioService;
import boulderdash.client.service.DialogService;
import boulderdash.client.service.HelpPage;
import boulderdash.client.service.Navigator;
import boulderdash.model.Direction;
import boulderdash.model.ElementType;
import boulderdash.model.InvalidLevelException;
import boulderdash.model.Level;
import boulderdash.model.LevelEditor;
import boulderdash.model.Position;
import boulderdash.storage.LevelLoadException;
import boulderdash.storage.LevelStore;
import javafx.beans.property.ReadOnlyLongProperty;
import javafx.beans.property.ReadOnlyLongWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.OptionalInt;

/**
 * The level editor: opens, changes, saves and deletes levels.
 */
public final class EditorViewModel {
    private final LevelStore store;
    private final DialogService dialogs;
    private final Navigator navigator;

    private LevelEditor editor;
    private @Nullable ElementType pickedType;
    // null for a level that was never saved
    private @Nullable String openedLevel;

    private final ObservableList<String> levels = FXCollections.observableArrayList();
    private final StringProperty selectedLevel = new SimpleStringProperty();
    private final StringProperty diamondQuota = new SimpleStringProperty("");
    private final StringProperty timeLimit = new SimpleStringProperty("");
    private final ReadOnlyLongWrapper revision = new ReadOnlyLongWrapper();

    /**
     * Starts with a new level
     */
    public EditorViewModel(@NotNull LevelStore store, @NotNull AudioService audio, @NotNull DialogService dialogs,
                           @NotNull Navigator navigator) {
        this.store = store;
        this.dialogs = dialogs;
        this.navigator = navigator;

        levels.setAll(LevelLists.available(store, dialogs));
        selectedLevel.addListener((property, previous, selected) -> selectionChanged(selected));
        newLevel();
        audio.stopMusic();
    }

    /**
     * @return Identifiers of the levels
     */
    public @NotNull ObservableList<String> getLevels() {
        return levels;
    }

    /**
     * Selecting a level opens it. If it cannot be loaded it stays selected, so that it can be deleted, but the level
     * opened before stays open.
     *
     * @return Identifier of the selected level, null for a level that was never saved
     */
    public @NotNull StringProperty selectedLevelProperty() {
        return selectedLevel;
    }

    /**
     * @return Number of diamonds to collect as entered by the user, empty for all. Is checked when the level is saved.
     */
    public @NotNull StringProperty diamondQuotaProperty() {
        return diamondQuota;
    }

    /**
     * @return Time limit in seconds as entered by the user, empty for none. Is checked when the level is saved.
     */
    public @NotNull StringProperty timeLimitProperty() {
        return timeLimit;
    }

    /**
     * @return Changes whenever the level has to be drawn again
     */
    public @NotNull ReadOnlyLongProperty revisionProperty() {
        return revision.getReadOnlyProperty();
    }

    public @NotNull Level getLevel() {
        return editor.getLevel();
    }

    public @NotNull Position getCursor() {
        return editor.getCursor();
    }

    /**
     * @param type Element to place
     */
    public void pick(@NotNull ElementType type) {
        pickedType = type;
        editor.setPickedType(type);
    }

    public void moveCursor(@NotNull Direction direction) {
        editor.moveCursor(direction);
        redraw();
    }

    /**
     * Places the picked element at the cursor
     */
    public void place() {
        editor.place();
        redraw();
    }

    /**
     * Switches continuous placement on or off
     */
    public void toggleContinuous() {
        editor.toggleContinuous();
        redraw();
    }

    public void newLevel() {
        edit(null, LevelEditor.createNewLevel());
    }

    /**
     * Saves the level, a new one under a new identifier. A changed bundled level becomes a user level that takes
     * precedence.
     */
    public void save() {
        try {
            OptionalInt quota = parse(diamondQuota.get(), "number of diamonds needed");
            OptionalInt seconds = parse(timeLimit.get(), "time limit");
            editor.getLevel().setDiamondQuota(quota);
            editor.getLevel().setTimeLimit(seconds);
            editor.validate();
            String levelId = openedLevel != null ? openedLevel : store.nextFreeLevelId();
            store.save(levelId, editor.getLevel());
            dialogs.showInfo("Level " + levelId + " saved");
            open(levelId);
            updateLevels();
        } catch (InvalidLevelException e) {
            dialogs.showWarning(e.getMessage());
        } catch (IOException e) {
            dialogs.showError("Level could not be saved to " + store.userLevelDirectory(), e);
        }
    }

    /**
     * Deletes the selected level. Levels that ship with the game cannot be deleted, only the changes to them.
     */
    public void delete() {
        String levelId = selectedLevel.get();
        if (levelId == null) {
            dialogs.showInfo("Level not yet saved, no need to delete it!");
            return;
        }
        if (!store.isUserLevel(levelId)) {
            dialogs.showInfo("Level " + levelId + " ships with the game and can't be deleted.");
            return;
        }

        try {
            store.deleteUserLevel(levelId);
        } catch (IOException e) {
            dialogs.showError("Level could not be deleted", e);
            return;
        }

        if (store.isBundled(levelId)) {
            dialogs.showInfo("Your changes to level " + levelId + " were deleted, the original level is back.");
            open(levelId);
        } else {
            dialogs.showInfo("Level deleted!");
            newLevel();
        }
        updateLevels();
    }

    public void showHelp() {
        navigator.showHelp(HelpPage.EDITOR);
    }

    /**
     * Leaves the editor and goes back to the menu
     */
    public void showMenu() {
        navigator.showMenu();
    }

    private void selectionChanged(@Nullable String selected) {
        // nothing to do for a new level, or if the selection only follows the opened level
        if (selected != null && !selected.equals(openedLevel)) {
            open(selected);
        }
    }

    private void open(String levelId) {
        try {
            edit(levelId, store.load(levelId));
        } catch (LevelLoadException e) {
            dialogs.showError("The level could not be opened", e);
        }
    }

    private void edit(@Nullable String levelId, Level level) {
        editor = new LevelEditor(level);
        editor.setPickedType(pickedType);
        openedLevel = levelId;
        selectedLevel.set(levelId);
        diamondQuota.set(format(level.getDiamondQuota()));
        timeLimit.set(format(level.getTimeLimit()));
        redraw();
    }

    private static String format(OptionalInt value) {
        return value.isPresent() ? String.valueOf(value.getAsInt()) : "";
    }

    private static OptionalInt parse(String text, String name) throws InvalidLevelException {
        if (text.isBlank()) {
            return OptionalInt.empty();
        }
        try {
            int value = Integer.parseInt(text.strip());
            if (value >= 1) {
                return OptionalInt.of(value);
            }
        } catch (NumberFormatException ignored) {
            // reported below
        }
        throw new InvalidLevelException("The " + name + " has to be a whole number of at least 1, or empty!");
    }

    /**
     * Lists the levels that exist now. The selection stays.
     */
    private void updateLevels() {
        String selected = selectedLevel.get();
        levels.setAll(LevelLists.available(store, dialogs));
        selectedLevel.set(selected);
    }

    private void redraw() {
        revision.set(revision.get() + 1);
    }
}
