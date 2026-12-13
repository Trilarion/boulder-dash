package boulderdash.controllers;

import boulderdash.controllers.GamePlayer.Move;
import boulderdash.exceptions.LevelLoadException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules as described in docs/overview.md. See {@link GamePlayer} for the symbols in the levels.
 */
class GameRulesTest {

    /** Ticks until a pressed key moves Rockford, counted from the start of the game. */
    private static final int MOVE = 4;

    private static void assertPicture(GamePlayer game, String... rows) {
        assertEquals(String.join("|\n", rows), String.join("|\n", game.picture()));
    }

    // falling and rolling

    @Test
    void bouldersAndDiamondsFallOneCellPerRound() throws Exception {
        GamePlayer game = GamePlayer.level("o*R", "  .", "  .");

        game.round();
        assertPicture(game, "  R", "o*.", "  .");

        game.round();
        assertPicture(game, "  R", "  .", "o*.");

        game.round();
        assertPicture(game, "  R", "  .", "o*.");
    }

    @Test
    void dirtHoldsUpWhatLiesOnIt() throws Exception {
        GamePlayer game = GamePlayer.level("o*R", "...");

        game.round();

        assertPicture(game, "o*R", "...");
    }

    @Test
    void boulderOnABoulderRollsLeftFirst() throws Exception {
        GamePlayer game = GamePlayer.level(" o R", " o .", "....");

        game.round();

        assertPicture(game, "   R", "oo .", "....");
    }

    @Test
    void boulderRollsRightIfTheLeftIsBlocked() throws Exception {
        GamePlayer game = GamePlayer.level(" o R", "So .", "....");

        game.round();

        assertPicture(game, "   R", "Soo.", "....");
    }

    @Test
    void nothingRollsOffADiamond() throws Exception {
        GamePlayer game = GamePlayer.level(" o R", " * .", "....");

        game.round();

        assertPicture(game, " o R", " * .", "....");
    }

    // hitting Rockford

    @Test
    void fallingBoulderExplodesRockfordAndItsSurroundings() throws Exception {
        GamePlayer game = GamePlayer.level("..o..", ".. ..", "..R..", ".....", ".....");

        game.round();
        assertTrue(game.isRunning());
        game.round();

        assertPicture(game, ".. ..", ".   .", ".   .", ".   .", ".....");
        assertFalse(game.isRunning());
        game.tick(8);
        assertEquals(false, game.result());
        assertEquals(List.of("DIE"), game.sounds());
    }

    @Test
    void restingBoulderDoesNotHurtRockford() throws Exception {
        GamePlayer game = GamePlayer.level(" o ", " R ", "...");

        game.round();
        game.round();

        assertPicture(game, " o ", " R ", "...");
        assertTrue(game.isRunning());
    }

    // magic wall

    @Test
    void convertibleBoulderBecomesADiamondBelowAMagicWall() throws Exception {
        GamePlayer game = GamePlayer.level("ccR", "MM.", " ..", "...");

        game.round();

        assertPicture(game, "  R", "MM.", "**.", "...");
    }

    @Test
    void otherBoulderDisappearsInAMagicWall() throws Exception {
        GamePlayer game = GamePlayer.level("oR", "M.", " .", "..");

        game.round();

        assertPicture(game, " R", "M.", " .", "..");
    }

    @Test
    void magicWallNeedsSpaceBelowAndIgnoresDiamonds() throws Exception {
        GamePlayer game = GamePlayer.level("c*R", "MM.", "S .", "...");

        game.round();

        assertPicture(game, "c*R", "MM.", "S .", "...");
    }

    // smashing

    @Test
    void fallingBoulderSmashesABrickWallAndDisappears() throws Exception {
        GamePlayer game = GamePlayer.level("o R", "  .", "#*.", "...");

        game.round();
        assertPicture(game, "  R", "o .", "#*.", "...");
        game.round();

        assertPicture(game, "  R", "  .", " *.", "...");
    }

    @Test
    void fallingDiamondSmashesADiamond() throws Exception {
        GamePlayer game = GamePlayer.level("* R", "  .", "* .", "...");

        game.round();
        game.round();

        assertPicture(game, "  R", "  .", "  .", "...");
    }

    @Test
    void restingBoulderSmashesNothing() throws Exception {
        GamePlayer game = GamePlayer.level("ooR", "#*.", "...");

        game.round();

        assertPicture(game, "ooR", "#*.", "...");
    }

    // moving and pushing

    @Test
    void rockfordDigsDirtAndLeavesEmptySpace() throws Exception {
        GamePlayer game = GamePlayer.level("R..");

        game.press(Move.RIGHT);
        game.tick(MOVE);

        assertPicture(game, " R.");
    }

    @Test
    void wallsAndBouldersBlockRockford() throws Exception {
        for (char blocker : "#MSo".toCharArray()) {
            GamePlayer game = GamePlayer.level("R" + blocker + ".", "...");

            game.press(Move.RIGHT);
            game.tick(MOVE);

            assertPicture(game, "R" + blocker + ".", "...");
        }
    }

    @Test
    void bumpingIntoAWallMakesOneSoundPerKeyPress() throws Exception {
        for (char wall : "#MSE".toCharArray()) {
            GamePlayer game = GamePlayer.level("R" + wall, "..");

            game.press(Move.RIGHT);
            game.press(Move.RIGHT);
            game.tick(MOVE);
            assertEquals(List.of("TOUCH"), game.sounds(), "wall " + wall);

            game.release();
            game.press(Move.RIGHT);
            assertEquals(List.of("TOUCH", "TOUCH"), game.sounds(), "wall " + wall);
        }
    }

    @Test
    void bumpingIsSilentForBouldersAndWhilePaused() throws Exception {
        GamePlayer game = GamePlayer.level("SRo", "...");

        game.press(Move.RIGHT);
        game.togglePause();
        game.press(Move.LEFT);

        assertTrue(game.sounds().isEmpty());
    }

    @Test
    void runningRockfordPushesABoulder() throws Exception {
        GamePlayer game = GamePlayer.level("R.o .", ".....");

        game.press(Move.RIGHT);
        game.round();

        assertPicture(game, " R o.", ".....");
    }

    @Test
    void standingRockfordPushesABoulderNextToHim() throws Exception {
        GamePlayer game = GamePlayer.level("Ro .", "....");

        game.press(Move.RIGHT);
        game.round();
        assertPicture(game, "R o.", "....");

        game.release();
        game.round();
        assertPicture(game, "R o.", "....");
    }

    @Test
    void rockfordPushesToTheLeft() throws Exception {
        GamePlayer game = GamePlayer.level(". o.R", ".....");

        game.press(Move.LEFT);
        game.round();

        assertPicture(game, ".o R ", ".....");
    }

    @Test
    void boulderInFrontOfAnObstacleCannotBePushed() throws Exception {
        GamePlayer game = GamePlayer.level("R.o.", "....");

        game.press(Move.RIGHT);
        game.round();

        assertPicture(game, " Ro.", "....");
    }

    @Test
    void boulderThatArrivesAfterTheKeyPressBlocksRockford() throws Exception {
        // the boulder falls on tick 10, Rockford would move on tick 12
        GamePlayer game = GamePlayer.level(" o.", "R .", "...");
        game.tick(9);
        game.press(Move.RIGHT);
        game.tick(3);

        assertPicture(game, "  .", "Ro.", "...");
        assertTrue(game.sounds().isEmpty());
    }

    // diamonds and the exit

    @Test
    void lastDiamondOpensTheExitWhichWinsTheGame() throws Exception {
        // the exit can only appear on the left cell, as Rockford is on the other one
        GamePlayer game = GamePlayer.level("R*");
        assertEquals(1, game.remainingDiamonds());

        game.press(Move.RIGHT);
        game.tick(MOVE);
        assertPicture(game, "XR");
        assertEquals(1, game.score());
        assertEquals(0, game.remainingDiamonds());
        assertEquals(List.of("COIN"), game.sounds());

        game.press(Move.LEFT);
        game.tick(MOVE);
        assertPicture(game, "R ");
        assertFalse(game.isRunning());
        game.tick(8);
        assertEquals(true, game.result());
    }

    @Test
    void noExitWhileDiamondsRemain() throws Exception {
        GamePlayer game = GamePlayer.level("R*.*", "....");

        game.press(Move.RIGHT);
        game.tick(MOVE);

        assertPicture(game, " R.*", "....");
        assertEquals(1, game.remainingDiamonds());
    }

    @Test
    void aLevelWithoutRockfordCannotBePlayed() {
        assertThrows(LevelLoadException.class, () -> GamePlayer.level("*. "));
    }

    // pause

    @Test
    void nothingHappensWhilePaused() throws Exception {
        GamePlayer game = GamePlayer.level("oR", " .");

        game.togglePause();
        game.round();
        assertPicture(game, "oR", " .");

        game.togglePause();
        game.round();
        assertPicture(game, " R", "o.");
    }
}
