package boulderdash.model;

import boulderdash.storage.LevelStore;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;

/**
 * Plays a game and shows levels as text. It is the only connection between the tests of the game rules and the
 * classes that implement them.
 * <p>
 * Levels are drawn as text, one string per row, without the steel border around the level: {@code R} Rockford,
 * {@code .} dirt, space empty, {@code o} boulder, {@code c} convertible boulder, {@code *} diamond,
 * {@code #} brick wall, {@code M} magic wall, {@code E} expanding wall, {@code S} steel wall, {@code X} exit.
 */
final class GamePlayer {

    private final List<GameEvent> events = new ArrayList<>();
    private final Game game;
    private Boolean won;

    private GamePlayer(Level level, long seed) throws InvalidLevelException {
        game = new Game(level, new Random(seed), event -> {
            switch (event) {
                case WON -> won = true;
                case LOST -> won = false;
                default -> events.add(event);
            }
        });
    }

    static GamePlayer bundledLevel(String levelId, long seed) throws Exception {
        return new GamePlayer(new LevelStore(Path.of("does-not-exist")).load(levelId), seed);
    }

    static GamePlayer level(String... rows) throws InvalidLevelException {
        return new GamePlayer(parse(rows), 0);
    }

    static GamePlayer level(Level level) throws InvalidLevelException {
        return new GamePlayer(level, 0);
    }

    static Level parse(String... rows) {
        Level level = new Level(rows[0].length(), rows.length);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                char symbol = rows[y].charAt(x);
                ElementType type = switch (symbol) {
                    case 'R' -> ElementType.ROCKFORD;
                    case '.' -> ElementType.DIRT;
                    case ' ' -> ElementType.EMPTY;
                    case 'o', 'c' -> ElementType.BOULDER;
                    case '*' -> ElementType.DIAMOND;
                    case '#' -> ElementType.BRICK_WALL;
                    case 'M' -> ElementType.MAGIC_WALL;
                    case 'E' -> ElementType.EXPANDING_WALL;
                    case 'S' -> ElementType.STEEL_WALL;
                    case 'X' -> ElementType.DOOR;
                    default -> throw new IllegalArgumentException("Unknown symbol > " + symbol);
                };
                level.set(new Position(x + Level.BORDER, y + Level.BORDER), new Element(type, symbol == 'c'));
            }
        }
        return level;
    }

    static List<String> picture(Level level) {
        List<String> rows = new ArrayList<>();
        for (int y = Level.BORDER; y < level.getHeight() - Level.BORDER; y++) {
            StringBuilder row = new StringBuilder();
            for (int x = Level.BORDER; x < level.getWidth() - Level.BORDER; x++) {
                row.append(symbol(level.get(x, y)));
            }
            rows.add(row.toString());
        }
        return rows;
    }

    private static char symbol(Element element) {
        return switch (element.getType()) {
            case ROCKFORD -> 'R';
            case DIRT -> '.';
            case EMPTY -> ' ';
            case BOULDER -> element.isConvertible() ? 'c' : 'o';
            case DIAMOND -> '*';
            case BRICK_WALL -> '#';
            case MAGIC_WALL -> 'M';
            case EXPANDING_WALL -> 'E';
            case STEEL_WALL -> 'S';
            case DOOR -> 'X';
        };
    }

    void press(Direction direction) {
        game.run(direction);
    }

    void release() {
        game.stand();
    }

    void tick(int times) {
        for (int i = 0; i < times; i++) {
            game.tick();
        }
    }

    /** Waits for the next round of falling and expanding elements, if no tick was done since the last one. */
    void round() {
        tick(Game.PHYSICS_TICKS);
    }

    void togglePause() {
        game.setPaused(!game.isPaused());
    }

    int score() {
        return game.getScore();
    }

    int remainingDiamonds() {
        return game.getRemainingDiamonds();
    }

    OptionalInt remainingSeconds() {
        return game.getRemainingSeconds();
    }

    boolean isRunning() {
        return game.isRunning();
    }

    /** True if won, false if lost, null as long as nothing was reported. */
    Boolean result() {
        return won;
    }

    /** How the game ended, null while it is running. */
    GameResult ending() {
        return game.getResult();
    }

    /** What happened, except for the result. */
    List<GameEvent> events() {
        return events;
    }

    /** The rows of the level without the border. */
    List<String> picture() {
        return picture(game.getLevel());
    }
}
