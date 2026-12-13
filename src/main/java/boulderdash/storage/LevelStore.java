package boulderdash.storage;

import boulderdash.model.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Loads and saves levels. Single place that knows where level files live.
 * <p>
 * Bundled levels are read-only classpath resources ({@code /levels/levelNN.xml}).
 * Levels saved from the editor go to a writable user directory, by default
 * {@code ~/.boulderdash/levels}, overridable with the system property {@value #DIRECTORY_PROPERTY}.
 * A user level with the same identifier as a bundled one takes precedence over it.
 * <p>
 * A level identifier is the number part of the file name, e.g. {@code "01"} for {@code level01.xml}.
 *
 * @param userLevelDirectory Directory where user levels are read from and saved to
 */
public record LevelStore(@NotNull Path userLevelDirectory) {
    /**
     * System property that overrides the user level directory.
     */
    public static final String DIRECTORY_PROPERTY = "boulderdash.levels.dir";

    private static final String BUNDLED_LEVEL_DIRECTORY = "/levels/";
    private static final List<String> BUNDLED_LEVEL_IDS = List.of("01", "02", "03", "04", "05");
    private static final Pattern LEVEL_ID = Pattern.compile("[0-9]+");
    private static final Pattern LEVEL_FILE_NAME = Pattern.compile("level([0-9]+)\\.xml");

    /**
     * Gets the store used by the game, see the class description for the directory
     *
     * @return Default level store
     */
    public static @NotNull LevelStore getDefault() {
        String configured = System.getProperty(DIRECTORY_PROPERTY);
        if (configured != null && !configured.isBlank()) {
            return new LevelStore(Path.of(configured));
        }
        return new LevelStore(Path.of(System.getProperty("user.home"), ".boulderdash", "levels"));
    }

    /**
     * Gets the file name of a level
     *
     * @param levelId Level identifier
     * @return File name, e.g. level01.xml
     */
    private static @NotNull String fileName(@NotNull String levelId) {
        if (!LEVEL_ID.matcher(levelId).matches()) {
            throw new IllegalArgumentException("Invalid level identifier > " + levelId);
        }
        return "level" + levelId + ".xml";
    }

    /**
     * Gets the path a user level is saved to
     *
     * @param levelId Level identifier
     * @return Path in the user level directory
     */
    @NotNull Path getUserLevelPath(@NotNull String levelId) {
        return userLevelDirectory.resolve(fileName(levelId));
    }

    /**
     * @param levelId Level identifier
     * @return Whether the level ships with the game
     */
    public boolean isBundled(@NotNull String levelId) {
        return LevelStore.class.getResource(BUNDLED_LEVEL_DIRECTORY + fileName(levelId)) != null;
    }

    /**
     * @param levelId Level identifier
     * @return Whether a user saved version of the level exists
     */
    public boolean isUserLevel(@NotNull String levelId) {
        return Files.isRegularFile(getUserLevelPath(levelId));
    }

    /**
     * Loads a level, preferring the user saved version over the bundled one
     *
     * @param levelId Level identifier
     * @return Level
     * @throws LevelLoadException if the level does not exist, cannot be read or has invalid content
     */
    public @NotNull Level load(@NotNull String levelId) throws LevelLoadException {
        try (InputStream content = open(levelId)) {
            if (content == null) {
                throw new LevelLoadException("Level not found");
            }
            return LevelReader.read(content);
        } catch (IOException | LevelLoadException e) {
            throw new LevelLoadException("Level " + levelId + " could not be loaded", e);
        }
    }

    private @Nullable InputStream open(String levelId) throws IOException {
        Path userLevel = getUserLevelPath(levelId);
        if (Files.isRegularFile(userLevel)) {
            return Files.newInputStream(userLevel);
        }
        return LevelStore.class.getResourceAsStream(BUNDLED_LEVEL_DIRECTORY + fileName(levelId));
    }

    /**
     * Saves a level to the user level directory. An existing file is only replaced once the new content has been
     * written completely.
     *
     * @param levelId Level identifier
     * @param level   Level
     */
    public void save(@NotNull String levelId, @NotNull Level level) throws IOException {
        Path target = getUserLevelPath(levelId);
        Files.createDirectories(userLevelDirectory);

        byte[] content = LevelWriter.write(level, Instant.now());
        Path temporary = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            Files.write(temporary, content);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    /**
     * Lists the levels that ship with the game, in ascending order
     *
     * @return Level identifiers
     */
    public @NotNull List<String> listBundledLevelIds() {
        return BUNDLED_LEVEL_IDS.stream().filter(this::isBundled).toList();
    }

    /**
     * Lists all available levels, bundled and user saved, in ascending order
     *
     * @return Level identifiers
     * @throws IOException if the user level directory cannot be read
     */
    public @NotNull List<String> listLevelIds() throws IOException {
        SortedSet<String> ids = new TreeSet<>(LevelStore::compareIds);
        ids.addAll(listBundledLevelIds());

        if (Files.isDirectory(userLevelDirectory)) {
            try (DirectoryStream<Path> files = Files.newDirectoryStream(userLevelDirectory, "level*.xml")) {
                for (Path file : files) {
                    Matcher matcher = LEVEL_FILE_NAME.matcher(file.getFileName().toString());
                    if (matcher.matches() && Files.isRegularFile(file)) {
                        ids.add(matcher.group(1));
                    }
                }
            } catch (DirectoryIteratorException e) {
                throw e.getCause();
            }
        }

        return List.copyOf(ids);
    }

    /**
     * Finds an identifier that is not used by any bundled or user level
     *
     * @return New level identifier, at least two digits
     * @throws IOException if the user level directory cannot be read, as a free identifier is then unknown
     */
    public @NotNull String nextFreeLevelId() throws IOException {
        int highest = 0;
        for (String id : listLevelIds()) {
            highest = Math.max(highest, Integer.parseInt(id));
        }
        return String.format("%02d", highest + 1);
    }

    /**
     * Deletes the user saved version of a level. Bundled levels cannot be deleted.
     *
     * @param levelId Level identifier
     * @return Whether a file was deleted
     */
    public boolean deleteUserLevel(@NotNull String levelId) throws IOException {
        return Files.deleteIfExists(getUserLevelPath(levelId));
    }

    private static int compareIds(String a, String b) {
        int byNumber = Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
        return byNumber != 0 ? byNumber : a.compareTo(b);
    }
}
