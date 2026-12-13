package boulderdash.models;

import boulderdash.exceptions.LevelConstraintNotRespectedException;
import boulderdash.helpers.AudioLoadHelper;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the editor-mode grid logic of LevelModel. Editor mode starts no threads and
 * plays no sound, so the audio helper is not needed and is passed as null.
 */
class LevelModelEditorTest {

    private static LevelModel newEditorLevel() {
        return new LevelModel(null);
    }

    private static int countSprites(LevelModel level, String spriteName) {
        int count = 0;
        DisplayableElementModel[][] grid = level.getGroundLevelModel();
        for (DisplayableElementModel[] column : grid) {
            for (DisplayableElementModel element : column) {
                if (element != null && spriteName.equals(element.getSpriteName())) {
                    count++;
                }
            }
        }
        return count;
    }

    @Test
    void editorLevelIsA25SquareFieldWithSteelBorderAndDirtInside() {
        LevelModel level = newEditorLevel();
        DisplayableElementModel[][] grid = level.getGroundLevelModel();

        assertEquals(LevelModel.Mode.EDITOR, level.getMode());
        assertEquals(27, level.getSizeWidth());
        assertEquals(27, level.getSizeHeight());
        assertInstanceOf(SteelWallModel.class, grid[0][0]);
        assertInstanceOf(SteelWallModel.class, grid[26][26]);
        assertInstanceOf(SteelWallModel.class, grid[0][13]);
        assertInstanceOf(SteelWallModel.class, grid[13][26]);
        assertInstanceOf(DirtModel.class, grid[1][1]);
        assertInstanceOf(DirtModel.class, grid[25][25]);
    }

    @Test
    void emptyEditorLevelHasNoDiamondsAndFailsConstraints() {
        LevelModel level = newEditorLevel();

        assertEquals(0, level.countDiamonds());
        LevelConstraintNotRespectedException ex = assertThrows(LevelConstraintNotRespectedException.class,
                level::checkConstraints);
        assertEquals("Add at least 3 diamonds!", ex.getMessage());
    }

    @Test
    void constraintsRequireRockfordEvenWithEnoughDiamonds() {
        LevelModel level = newEditorLevel();
        DisplayableElementModel[][] grid = level.getGroundLevelModel();
        grid[2][2] = new DiamondModel();
        grid[3][3] = new DiamondModel();
        grid[4][4] = new DiamondModel();

        LevelConstraintNotRespectedException ex = assertThrows(LevelConstraintNotRespectedException.class,
                level::checkConstraints);
        assertEquals("Add Rockford on the map!", ex.getMessage());
    }

    @Test
    void constraintsPassWithThreeDiamondsAndRockford() throws LevelConstraintNotRespectedException {
        LevelModel level = newEditorLevel();
        DisplayableElementModel[][] grid = level.getGroundLevelModel();
        grid[2][2] = new DiamondModel();
        grid[3][3] = new DiamondModel();
        grid[4][4] = new DiamondModel();
        grid[5][5] = new RockfordModel();

        level.checkConstraints();

        assertTrue(level.isRockfordInModel());
        assertEquals(3, level.countDiamonds());
    }

    @Test
    void triggerBlockChangePlacesModelAtCursor() {
        LevelModel level = newEditorLevel();

        level.triggerBlockChange("diamond");

        // The cursor starts at (0, 0), which maps to grid cell (1, 1) because of the border.
        assertInstanceOf(DiamondModel.class, level.getGroundLevelModel()[1][1]);
    }

    @Test
    void triggerBlockChangeFollowsTheCursor() {
        LevelModel level = newEditorLevel();
        level.incrementCursorXPosition();
        level.incrementCursorXPosition();
        level.incrementCursorYPosition();

        level.triggerBlockChange("boulder");

        assertInstanceOf(BoulderModel.class, level.getGroundLevelModel()[3][2]);
    }

    @Test
    void triggerBlockChangeIgnoresEmptyAndNullValues() {
        LevelModel level = newEditorLevel();

        level.triggerBlockChange(null);
        level.triggerBlockChange("");

        assertInstanceOf(DirtModel.class, level.getGroundLevelModel()[1][1]);
    }

    @Test
    void triggerBlockChangeWithUnknownNameFailsAndLeavesGridUnchanged() {
        LevelModel level = newEditorLevel();
        DisplayableElementModel before = level.getGroundLevelModel()[1][1];

        assertThrows(IllegalStateException.class, () -> level.triggerBlockChange("unicorn"));

        assertSame(before, level.getGroundLevelModel()[1][1]);
    }

    @Test
    void secondRockfordIsRefusedWhileOneIsAlreadyPlaced() {
        LevelModel level = newEditorLevel();

        level.triggerBlockChange("rockford");
        level.incrementCursorXPosition();
        level.triggerBlockChange("rockford");

        assertEquals(1, countSprites(level, "rockford"));
    }

    @Test
    void cursorStopsAtTheEdgesOfThePlayingField() {
        LevelModel level = newEditorLevel();

        for (int i = 0; i < 100; i++) {
            level.incrementCursorXPosition();
            level.incrementCursorYPosition();
        }
        assertEquals(24, level.getCursorXPosition());
        assertEquals(24, level.getCursorYPosition());

        for (int i = 0; i < 100; i++) {
            level.decrementCursorXPosition();
            level.decrementCursorYPosition();
        }
        assertEquals(0, level.getCursorXPosition());
        assertEquals(0, level.getCursorYPosition());
    }

    @Test
    void cursorMovesNotifyObservers() {
        LevelModel level = newEditorLevel();
        AtomicInteger notifications = new AtomicInteger();
        level.addObserver(n -> notifications.incrementAndGet());

        level.incrementCursorXPosition();
        level.decrementCursorYPosition();

        assertEquals(2, notifications.get());
    }

    @Test
    void placingAnElementNotifiesObservers() {
        LevelModel level = newEditorLevel();
        AtomicInteger notifications = new AtomicInteger();
        level.addObserver(n -> notifications.incrementAndGet());

        level.triggerBlockChange("diamond");

        assertEquals(1, notifications.get());
    }

    @Test
    void makeFallMovesElementOneRowDown() {
        LevelModel level = newEditorLevel();
        DisplayableElementModel[][] grid = level.getGroundLevelModel();
        BoulderModel boulder = new BoulderModel(false);
        grid[5][5] = boulder;

        level.makeThisDisplayableElementFall(5, 5);

        assertSame(boulder, grid[5][6]);
        assertTrue(boulder.isFalling());
        assertInstanceOf(EmptyModel.class, grid[5][5]);
    }

    @Test
    void boulderSlidesDiagonallyLeftAndRight() {
        LevelModel level = newEditorLevel();
        DisplayableElementModel[][] grid = level.getGroundLevelModel();
        BoulderModel left = new BoulderModel(false);
        BoulderModel right = new BoulderModel(false);
        grid[5][5] = left;
        grid[10][10] = right;

        level.makeThisBoulderSlideLeft(5, 5);
        level.makeThisBoulderSlideRight(10, 10);

        assertSame(left, grid[4][6]);
        assertSame(right, grid[11][11]);
        assertInstanceOf(EmptyModel.class, grid[5][5]);
        assertInstanceOf(EmptyModel.class, grid[10][10]);
    }

    @Test
    void boulderMovesHorizontally() {
        LevelModel level = newEditorLevel();
        DisplayableElementModel[][] grid = level.getGroundLevelModel();
        BoulderModel boulder = new BoulderModel(false);
        grid[5][5] = boulder;

        level.moveThisBoulderToRight(5, 5);
        assertSame(boulder, grid[6][5]);
        assertInstanceOf(EmptyModel.class, grid[5][5]);

        level.moveThisBoulderToLeft(6, 5);
        assertSame(boulder, grid[5][5]);
        assertInstanceOf(EmptyModel.class, grid[6][5]);
    }

    @Test
    void boulderCanTurnIntoADiamondTwoRowsBelow() {
        LevelModel level = newEditorLevel();
        DisplayableElementModel[][] grid = level.getGroundLevelModel();
        grid[5][5] = new BoulderModel(false);

        level.transformThisBoulderIntoADiamond(5, 5);

        assertInstanceOf(DiamondModel.class, grid[5][7]);
        assertInstanceOf(EmptyModel.class, grid[5][5]);
    }

    @Test
    void deleteBoulderLeavesEmptySpace() {
        LevelModel level = newEditorLevel();
        level.getGroundLevelModel()[5][5] = new BoulderModel(false);

        level.deleteThisBoulder(5, 5);

        assertInstanceOf(EmptyModel.class, level.getGroundLevelModel()[5][5]);
    }

    @Test
    void brickWallExplodesIntoTheCellAndTheOneBelow() {
        LevelModel level = newEditorLevel();
        DisplayableElementModel[][] grid = level.getGroundLevelModel();
        grid[5][5] = new BrickWallModel();
        grid[5][6] = new BrickWallModel();

        level.explodeThisBrickWall(5, 5);

        assertInstanceOf(EmptyModel.class, grid[5][5]);
        assertInstanceOf(EmptyModel.class, grid[5][6]);
    }

    @Test
    void expandingWallGrowsLeftAndRight() {
        LevelModel level = newEditorLevel();
        DisplayableElementModel[][] grid = level.getGroundLevelModel();

        level.expandThisWallToLeft(5, 5);
        level.expandThisWallToRight(10, 10);

        assertInstanceOf(ExpandingWallModel.class, grid[4][5]);
        assertInstanceOf(ExpandingWallModel.class, grid[11][10]);
    }

    @Test
    void animateSpritesReplacesMissingCellWithDirt() {
        LevelModel level = newEditorLevel();
        level.getGroundLevelModel()[3][3] = null;

        level.animateSprites();

        assertInstanceOf(DirtModel.class, level.getGroundLevelModel()[3][3]);
    }

    @Test
    void getImageFallsBackToDirtForEmptyCell() {
        LevelModel level = newEditorLevel();
        level.getGroundLevelModel()[3][3] = null;

        assertNotNull(level.getImage(3, 3));
        assertNotNull(level.getCursorImage());
    }

    @Test
    void pauseFlagIsStored() {
        LevelModel level = newEditorLevel();
        assertFalse(level.getGamePaused());

        level.setGamePaused(true);

        assertTrue(level.getGamePaused());
    }

    @Test
    void rockfordPositionCanBeUpdated() {
        LevelModel level = newEditorLevel();

        level.updateRockfordPosition(7, 8);

        assertEquals(7, level.getRockfordPositionX());
        assertEquals(8, level.getRockfordPositionY());
    }
}
