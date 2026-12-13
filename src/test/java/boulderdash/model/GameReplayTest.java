package boulderdash.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Plays the bundled levels with a simple automatic player and compares the course of the games with the
 * recorded ones in {@code src/test/resources/replay}. This shows whether a change altered the game.
 * <p>
 * The player only depends on the level and on a seed. If a change of the rules is intended, copy the new
 * recording from {@code build/replay} to the resources.
 */
class GameReplayTest {

    private static final int GAMES_PER_LEVEL = 8;
    private static final int MAX_TICKS = 4000;
    private static final int TICKS_PER_LINE = 50;
    private static final double RANDOM_MOVES = 0.15;

    @ParameterizedTest
    @ValueSource(strings = {"01", "02", "03", "04", "05"})
    void gamesRunAsRecorded(String levelId) throws Exception {
        List<String> actual = new ArrayList<>();
        for (int seed = 0; seed < GAMES_PER_LEVEL; seed++) {
            actual.add("game " + seed);
            play(levelId, seed, actual);
        }

        String name = "level" + levelId + ".txt";
        Path recording = Files.createDirectories(Path.of("build", "replay")).resolve(name);
        Files.write(recording, actual);

        try (InputStream in = GameReplayTest.class.getResourceAsStream("/replay/" + name)) {
            assertNotNull(in, "No recording, the new one is in " + recording);
            List<String> expected = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            assertLinesMatch(expected.stream().map(Pattern::quote).toList(), actual);
        }
    }

    private static void play(String levelId, long seed, List<String> log) throws Exception {
        GamePlayer game = GamePlayer.bundledLevel(levelId, seed);
        Random random = new Random(seed);

        int nextKey = 0;
        for (int tick = 0; tick < MAX_TICKS && game.result() == null; tick++) {
            if (tick == nextKey && game.isRunning()) {
                Direction move = random.nextDouble() < RANDOM_MOVES
                        ? Direction.values()[random.nextInt(4)] : towardsTarget(game.picture());
                if (move == null || random.nextInt(10) == 0) {
                    game.release();
                } else {
                    game.press(move);
                }
                // not in step with the ticks on which Rockford moves
                nextKey = tick + 1 + random.nextInt(8);
            }
            game.tick(1);
            if (tick % TICKS_PER_LINE == 0) {
                log.add(line(tick, game));
            }
        }
        log.add("result " + game.result() + " " + line(MAX_TICKS, game));
        log.addAll(game.picture());
    }

    private static String line(int tick, GamePlayer game) {
        return tick + " score " + game.score() + " remaining " + game.remainingDiamonds()
                + " sounds " + game.events().size()
                + " grid " + Integer.toHexString(String.join("\n", game.picture()).hashCode());
    }

    /** First move of a shortest way through dirt and empty space to the exit, or to a diamond if there is none. */
    private static Direction towardsTarget(List<String> picture) {
        int width = picture.getFirst().length();
        int height = picture.size();
        String all = String.join("", picture);
        char target = all.indexOf('X') >= 0 ? 'X' : '*';
        int start = all.indexOf('R');
        if (start < 0) {
            return null;
        }

        Direction[] firstMove = new Direction[all.length()];
        boolean[] seen = new boolean[all.length()];
        Deque<Integer> queue = new ArrayDeque<>(List.of(start));
        seen[start] = true;
        while (!queue.isEmpty()) {
            int cell = queue.remove();
            for (Direction move : Direction.values()) {
                int x = cell % width + (move == Direction.LEFT ? -1 : move == Direction.RIGHT ? 1 : 0);
                int y = cell / width + (move == Direction.UP ? -1 : move == Direction.DOWN ? 1 : 0);
                if (x < 0 || y < 0 || x >= width || y >= height) {
                    continue;
                }
                int next = y * width + x;
                char symbol = all.charAt(next);
                if (seen[next] || (symbol != target && ". *".indexOf(symbol) < 0)) {
                    continue;
                }
                seen[next] = true;
                firstMove[next] = cell == start ? move : firstMove[cell];
                if (symbol == target) {
                    return firstMove[next];
                }
                queue.add(next);
            }
        }
        return null;
    }
}
