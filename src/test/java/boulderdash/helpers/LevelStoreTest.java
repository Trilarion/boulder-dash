package boulderdash.helpers;

import boulderdash.models.DisplayableElementModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LevelStoreTest {

    @TempDir
    Path userDir;

    @Test
    void listsBundledLevelsWhenUserDirectoryIsMissing() throws Exception {
        LevelStore store = new LevelStore(userDir.resolve("does-not-exist"));

        assertEquals(List.of("01", "02", "03", "04", "05"), store.listLevelIds());
        assertEquals("06", store.nextFreeLevelId());
    }

    @Test
    void listsUserLevelsSortedNumerically() throws Exception {
        Files.writeString(userDir.resolve("level12.xml"), "<bd-level/>");
        Files.writeString(userDir.resolve("level07.xml"), "<bd-level/>");
        Files.writeString(userDir.resolve("notes.txt"), "ignored");
        LevelStore store = new LevelStore(userDir);

        assertEquals(List.of("01", "02", "03", "04", "05", "07", "12"), store.listLevelIds());
        assertEquals("13", store.nextFreeLevelId());
    }

    @Test
    void userLevelTakesPrecedenceOverBundledLevel() throws IOException {
        Files.writeString(userDir.resolve("level01.xml"), "user copy");
        LevelStore store = new LevelStore(userDir);

        try (InputStream in = store.openLevel("01")) {
            assertEquals("user copy", new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
        assertTrue(store.isBundled("01"));
        assertTrue(store.isUserLevel("01"));
    }

    @Test
    void unknownLevelOpensAsNull() throws IOException {
        assertNull(new LevelStore(userDir).openLevel("77"));
    }

    @Test
    void rejectsIdentifiersThatAreNotNumbers() {
        LevelStore store = new LevelStore(userDir);

        assertThrows(IllegalArgumentException.class, () -> store.getUserLevelPath("../evil"));
        assertThrows(IllegalArgumentException.class, () -> store.getUserLevelPath("level01"));
    }

    @Test
    void deletingRemovesOnlyTheUserCopy() throws IOException {
        Files.writeString(userDir.resolve("level01.xml"), "user copy");
        LevelStore store = new LevelStore(userDir);

        assertTrue(store.deleteUserLevel("01"));
        assertFalse(store.isUserLevel("01"));
        assertTrue(store.isBundled("01"));
        assertFalse(store.deleteUserLevel("01"), "nothing left to delete");
    }

    @Test
    void savedNewLevelCanBeLoadedBack() throws Exception {
        LevelStore store = new LevelStore(userDir.resolve("created/on/save"));
        DisplayableElementModel[][] grid = new LevelLoadHelper(store, "02").getGroundGrid();

        LevelSaveHelper save = new LevelSaveHelper(store, grid);

        assertTrue(save.isSaved());
        assertEquals("06", save.getLevelId());
        assertTrue(Files.isRegularFile(store.getUserLevelPath("06")));
        assertTrue(store.listLevelIds().contains("06"));

        LevelLoadHelper loaded = new LevelLoadHelper(store, "06");
        LevelLoadHelper original = new LevelLoadHelper(store, "02");
        assertEquals(original.getWidthSizeValue(), loaded.getWidthSizeValue());
        assertEquals(original.getHeightSizeValue(), loaded.getHeightSizeValue());
        assertEquals(original.getDiamondsToCatch(), loaded.getDiamondsToCatch());
        assertEquals(original.getRockfordPositionX(), loaded.getRockfordPositionX());
        assertEquals(original.getRockfordPositionY(), loaded.getRockfordPositionY());
        assertTrue(loaded.getDateCreatedValue().isPresent());
    }

    @Test
    void resavingKeepsTheCreationDate() throws Exception {
        LevelStore store = new LevelStore(userDir);
        DisplayableElementModel[][] grid = new LevelLoadHelper(store, "01").getGroundGrid();
        Files.writeString(store.getUserLevelPath("09"), """
                <?xml version="1.0"?>
                <bd-level><date><created>2020-05-05T05:05:05Z</created></date></bd-level>
                """);

        assertTrue(new LevelSaveHelper(store, "09", grid).isSaved());

        LevelLoadHelper loaded = new LevelLoadHelper(store, "09");
        assertEquals(Instant.parse("2020-05-05T05:05:05Z"), loaded.getDateCreatedValue().orElseThrow());
        assertTrue(loaded.getDateModifiedValue().orElseThrow().isAfter(Instant.parse("2026-01-01T00:00:00Z")));
    }
}
