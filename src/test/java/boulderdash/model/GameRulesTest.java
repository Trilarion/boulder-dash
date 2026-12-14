package boulderdash.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The rules as described in docs/design/overview.md. See {@link GamePlayer} for the symbols in the levels.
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
        assertEquals(List.of(GameEvent.ROCKFORD_HIT), game.events());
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

        game.press(Direction.RIGHT);
        game.tick(MOVE);

        assertPicture(game, " R.");
    }

    @Test
    void wallsAndBouldersBlockRockford() throws Exception {
        for (char blocker : "#MSo".toCharArray()) {
            GamePlayer game = GamePlayer.level("R" + blocker + ".", "...");

            game.press(Direction.RIGHT);
            game.tick(MOVE);

            assertPicture(game, "R" + blocker + ".", "...");
        }
    }

    @Test
    void bumpingIntoAWallIsReportedOncePerKeyPress() throws Exception {
        for (char wall : "#MSE".toCharArray()) {
            GamePlayer game = GamePlayer.level("R" + wall, "..");

            game.press(Direction.RIGHT);
            game.press(Direction.RIGHT);
            game.tick(MOVE);
            assertEquals(List.of(GameEvent.WALL_BUMPED), game.events(), "wall " + wall);

            game.release();
            game.press(Direction.RIGHT);
            assertEquals(List.of(GameEvent.WALL_BUMPED, GameEvent.WALL_BUMPED), game.events(), "wall " + wall);
        }
    }

    @Test
    void bumpingIsNotReportedForBouldersAndWhilePaused() throws Exception {
        GamePlayer game = GamePlayer.level("SRo", "...");

        game.press(Direction.RIGHT);
        game.togglePause();
        game.press(Direction.LEFT);

        assertTrue(game.events().isEmpty());
    }

    @Test
    void runningRockfordPushesABoulder() throws Exception {
        GamePlayer game = GamePlayer.level("R.o .", ".....");

        game.press(Direction.RIGHT);
        game.round();

        assertPicture(game, " R o.", ".....");
    }

    @Test
    void standingRockfordPushesABoulderNextToHim() throws Exception {
        GamePlayer game = GamePlayer.level("Ro .", "....");

        game.press(Direction.RIGHT);
        game.round();
        assertPicture(game, "R o.", "....");

        game.release();
        game.round();
        assertPicture(game, "R o.", "....");
    }

    @Test
    void rockfordPushesToTheLeft() throws Exception {
        GamePlayer game = GamePlayer.level(". o.R", ".....");

        game.press(Direction.LEFT);
        game.round();

        assertPicture(game, ".o R ", ".....");
    }

    @Test
    void boulderInFrontOfAnObstacleCannotBePushed() throws Exception {
        GamePlayer game = GamePlayer.level("R.o.", "....");

        game.press(Direction.RIGHT);
        game.round();

        assertPicture(game, " Ro.", "....");
    }

    @Test
    void boulderThatArrivesAfterTheKeyPressBlocksRockford() throws Exception {
        // the boulder falls on tick 10, Rockford would move on tick 12
        GamePlayer game = GamePlayer.level(" o.", "R .", "...");
        game.tick(9);
        game.press(Direction.RIGHT);
        game.tick(3);

        assertPicture(game, "  .", "Ro.", "...");
        assertTrue(game.events().isEmpty());
    }

    // diamonds and the exit

    @Test
    void lastDiamondOpensTheExitWhichWinsTheGame() throws Exception {
        // the exit can only appear on the left cell, as Rockford is on the other one
        GamePlayer game = GamePlayer.level("R*");
        assertEquals(1, game.remainingDiamonds());

        game.press(Direction.RIGHT);
        game.tick(MOVE);
        assertPicture(game, "XR");
        assertEquals(1, game.score());
        assertEquals(0, game.remainingDiamonds());
        assertEquals(List.of(GameEvent.DIAMOND_COLLECTED), game.events());

        game.press(Direction.LEFT);
        game.tick(MOVE);
        assertPicture(game, "R ");
        assertFalse(game.isRunning());
        game.tick(8);
        assertEquals(true, game.result());
    }

    @Test
    void noExitWhileDiamondsRemain() throws Exception {
        GamePlayer game = GamePlayer.level("R*.*", "....");

        game.press(Direction.RIGHT);
        game.tick(MOVE);

        assertPicture(game, " R.*", "....");
        assertEquals(1, game.remainingDiamonds());
    }

    @Test
    void aLevelWithoutRockfordCannotBePlayed() {
        assertThrows(InvalidLevelException.class, () -> GamePlayer.level("*. "));
    }

    @Test
    void exitAppearsAnywhereButNotOnRockford() throws Exception {
        Set<Position> exits = new HashSet<>();
        for (int seed = 0; seed < 200; seed++) {
            Level level = GamePlayer.parse("R*   ", "     ");
            Game game = new Game(level, new Random(seed), event -> { });
            game.run(Direction.RIGHT);
            for (int i = 0; i < MOVE; i++) {
                game.tick();
            }
            for (int x = 1; x <= 5; x++) {
                for (int y = 1; y <= 2; y++) {
                    if (level.get(x, y).getType() == ElementType.DOOR) {
                        exits.add(new Position(x, y));
                    }
                }
            }
            assertEquals(1, level.count(ElementType.DOOR));
        }
        // all ten cells, except the one with Rockford
        assertEquals(9, exits.size());
        assertFalse(exits.contains(new Position(2, 1)));
    }

    @Test
    void furtherDiamondsOpenNoSecondExit() throws Exception {
        // the boulder becomes an additional diamond
        GamePlayer game = GamePlayer.level("R* c", "...M", "... ", "....");
        game.press(Direction.RIGHT);
        game.round();
        for (Direction direction : List.of(Direction.DOWN, Direction.DOWN, Direction.RIGHT, Direction.RIGHT)) {
            game.press(direction);
            game.tick(MOVE);
        }

        assertEquals(2, game.score());
        assertEquals(1, String.join("", game.picture()).chars().filter(c -> c == 88).count());
    }

    @Test
    void exitAppearsOnceTheQuotaIsCollected() throws Exception {
        Level level = GamePlayer.parse("R***", "....");
        level.setDiamondQuota(OptionalInt.of(2));
        GamePlayer game = GamePlayer.level(level);
        assertEquals(2, game.remainingDiamonds());

        game.press(Direction.RIGHT);
        game.tick(MOVE);
        assertEquals(1, game.remainingDiamonds());
        assertEquals(0, level.count(ElementType.DOOR));

        game.press(Direction.RIGHT);
        game.tick(MOVE);
        assertEquals(0, game.remainingDiamonds());
        assertEquals(1, level.count(ElementType.DOOR));
    }

    // time limit

    private static GamePlayer withTimeLimit(int seconds, String... rows) throws InvalidLevelException {
        Level level = GamePlayer.parse(rows);
        level.setTimeLimit(OptionalInt.of(seconds));
        return GamePlayer.level(level);
    }

    @Test
    void gameIsLostWhenTheTimeIsUp() throws Exception {
        GamePlayer game = withTimeLimit(2, "R.*");
        assertEquals(OptionalInt.of(2), game.remainingSeconds());

        game.tick(1);
        assertEquals(OptionalInt.of(2), game.remainingSeconds(), "rounded up");
        game.tick(2 * Game.TICKS_PER_SECOND - 2);
        assertEquals(OptionalInt.of(1), game.remainingSeconds());
        assertTrue(game.isRunning());

        game.tick(1);
        assertEquals(OptionalInt.of(0), game.remainingSeconds());
        assertFalse(game.isRunning());
        assertEquals(List.of(GameEvent.TIME_UP), game.events());
        assertEquals(GameResult.TIME_UP, game.ending());
        assertPicture(game, "R.*");

        game.tick(Game.END_TICKS);
        assertEquals(false, game.result());
        assertEquals(List.of(GameEvent.TIME_UP), game.events());
    }

    @Test
    void timeStandsStillWhilePaused() throws Exception {
        GamePlayer game = withTimeLimit(1, "R.*");

        game.togglePause();
        game.tick(3 * Game.TICKS_PER_SECOND);
        assertTrue(game.isRunning());
        assertEquals(OptionalInt.of(1), game.remainingSeconds());

        game.togglePause();
        game.tick(Game.TICKS_PER_SECOND);
        assertFalse(game.isRunning());
    }

    @Test
    void reachingTheExitWithTheLastTickWins() throws Exception {
        GamePlayer game = withTimeLimit(1, "RX");
        game.tick(Game.TICKS_PER_SECOND - 1);
        game.press(Direction.RIGHT);

        game.tick(1 + Game.END_TICKS);

        assertEquals(true, game.result());
        assertTrue(game.events().isEmpty());
    }

    @Test
    void beingHitWithTheLastTickCountsAsHit() throws Exception {
        // the boulder falls three cells and hits in the fourth round
        GamePlayer game = withTimeLimit(1, "o", " ", " ", " ", "R");

        game.tick(Game.TICKS_PER_SECOND - 1);
        assertTrue(game.isRunning());
        game.tick(1);

        assertEquals(GameResult.ROCKFORD_HIT, game.ending());
        assertEquals(List.of(GameEvent.ROCKFORD_HIT), game.events());
    }

    @Test
    void withoutATimeLimitTheGameGoesOn() throws Exception {
        GamePlayer game = GamePlayer.level("R.*");

        game.tick(1000 * Game.TICKS_PER_SECOND);

        assertTrue(game.isRunning());
        assertTrue(game.remainingSeconds().isEmpty());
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
    // timing

    @Test
    void rockfordMovesOnMoveTicksAndBouldersFallOnPhysicsTicks() throws Exception {
        GamePlayer game = GamePlayer.level("R.o", ".. ");
        game.press(Direction.RIGHT);

        game.tick(Game.ROCKFORD_TICKS - 1);
        assertPicture(game, "R.o", ".. ");
        game.tick(1);
        assertPicture(game, " Ro", ".. ");
        game.tick(Game.PHYSICS_TICKS - Game.ROCKFORD_TICKS - 1);
        assertPicture(game, " Ro", ".. ");
        game.tick(1);
        assertPicture(game, " R ", "..o");
    }

    @Test
    void resultIsReportedOnceAfterADelayAndNothingMovesAnymore() throws Exception {
        List<GameEvent> events = new ArrayList<>();
        Level level = GamePlayer.parse("RX.o", "... ");
        Game game = new Game(level, new Random(), events::add);
        game.run(Direction.RIGHT);
        for (int i = 0; i < Game.ROCKFORD_TICKS + Game.END_TICKS - 1; i++) {
            game.tick();
        }
        assertFalse(game.isRunning());
        assertTrue(events.isEmpty());

        game.tick();
        assertEquals(List.of(GameEvent.WON), events);

        for (int i = 0; i < 20; i++) {
            game.run(Direction.RIGHT);
            game.tick();
        }
        assertEquals(List.of(GameEvent.WON), events);
        assertEquals(List.of(" R.o", "... "), GamePlayer.picture(level));
    }

    @Test
    void theSteelWallAroundTheLevelSurvivesAnExplosion() throws Exception {
        Level level = GamePlayer.parse("o", " ", "R");
        Game game = new Game(level, new Random(), event -> { });
        for (int i = 0; i < 2 * Game.PHYSICS_TICKS; i++) {
            game.tick();
        }

        assertFalse(game.isRunning());
        assertEquals(ElementType.STEEL_WALL, level.get(0, 3).getType());
        assertEquals(ElementType.STEEL_WALL, level.get(1, 4).getType());
    }
}
