package boulderdash.controllers;

import boulderdash.helpers.AudioLoadHelper;
import boulderdash.helpers.LevelStore;
import boulderdash.helpers.Sound;
import boulderdash.models.DisplayableElementModel;
import boulderdash.models.DoorModel;
import boulderdash.models.ElementType;
import boulderdash.models.LevelModel;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Plays a game without windows and sound. It is the only connection between the tests of the game rules and
 * the classes that implement them.
 * <p>
 * Levels are drawn as text, one string per row, without the steel border around the level: {@code R} Rockford,
 * {@code .} dirt, space empty, {@code o} boulder, {@code c} convertible boulder, {@code *} diamond,
 * {@code #} brick wall, {@code M} magic wall, {@code E} expanding wall, {@code S} steel wall, {@code X} exit.
 */
final class GamePlayer {

    enum Move {
        UP, DOWN, LEFT, RIGHT
    }

    private static final String PICTURE_LEVEL_ID = "99";

    private final List<String> sounds = new ArrayList<>();
    private final LevelModel level;
    private final GameKeyController keys;
    private final GameLoop loop;
    private Boolean won;

    private GamePlayer(String levelId, long seed) throws Exception {
        AudioLoadHelper audio = new AudioLoadHelper() {
            @Override
            public void playSound(Sound sound) {
                sounds.add(sound.name());
            }
        };
        level = new LevelModel(levelId, audio, LevelModel.Mode.GAME, new Random(seed));
        RockfordUpdateController rockford = new RockfordUpdateController(level);
        keys = new GameKeyController(level, rockford);
        loop = new GameLoop(level, rockford, new BoulderAndDiamondController(level, audio), result -> won = result);
    }

    static GamePlayer bundledLevel(String levelId, long seed) throws Exception {
        return new GamePlayer(levelId, seed);
    }

    static GamePlayer level(String... rows) throws Exception {
        Path directory = Files.createTempDirectory("boulderdash");
        String previous = System.setProperty(LevelStore.DIRECTORY_PROPERTY, directory.toString());
        Path file = directory.resolve("level" + PICTURE_LEVEL_ID + ".xml");
        try {
            Files.writeString(file, toXml(rows));
            GamePlayer player = new GamePlayer(PICTURE_LEVEL_ID, 0);
            for (int y = 0; y < rows.length; y++) {
                for (int x = 0; x < rows[y].length(); x++) {
                    if (rows[y].charAt(x) == 'X') {
                        player.level.getGroundLevelModel()[x + 1][y + 1] = new DoorModel();
                    }
                }
            }
            return player;
        } finally {
            if (previous == null) {
                System.clearProperty(LevelStore.DIRECTORY_PROPERTY);
            } else {
                System.setProperty(LevelStore.DIRECTORY_PROPERTY, previous);
            }
            Files.deleteIfExists(file);
            Files.delete(directory);
        }
    }

    private static String toXml(String... rows) {
        StringBuilder xml = new StringBuilder("<bd-level><size><width>" + rows[0].length() + "</width><height>"
                + rows.length + "</height></size><grid state=\"initial\">");
        for (int y = 0; y < rows.length; y++) {
            xml.append("<line index=\"").append(y).append("\">");
            for (int x = 0; x < rows[y].length(); x++) {
                char symbol = rows[y].charAt(x);
                String name = switch (symbol) {
                    case 'R' -> "rockford";
                    case '.' -> "dirt";
                    case 'o', 'c' -> "boulder";
                    case '*' -> "diamond";
                    case '#' -> "brickwall";
                    case 'M' -> "magicwall";
                    case 'E' -> "expandingwall";
                    case 'S' -> "steelwall";
                    default -> "black";
                };
                xml.append("<item index=\"").append(x).append("\"><sprite name=\"").append(name)
                        .append(symbol == 'c' ? "\" convertible=\"1" : "").append("\"/></item>");
            }
            xml.append("</line>");
        }
        return xml.append("</grid></bd-level>").toString();
    }

    void press(Move move) {
        KeyCode code = KeyCode.valueOf(move.name());
        keys.keyPressed(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }

    void release() {
        keys.keyReleased(new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.UP, false, false, false, false));
    }

    void tick(int times) {
        for (int i = 0; i < times; i++) {
            loop.tick();
        }
    }

    /** Waits for the next round of falling and expanding elements, if no tick was done since the last one. */
    void round() {
        tick(10);
    }

    void togglePause() {
        level.setGamePaused(!level.getGamePaused());
    }

    int score() {
        return level.getGameInformationModel().getScore();
    }

    int remainingDiamonds() {
        return level.getGameInformationModel().getRemainingDiamonds();
    }

    boolean isRunning() {
        return level.isGameRunning();
    }

    /** True if won, false if lost, null as long as nothing was reported. */
    Boolean result() {
        return won;
    }

    List<String> sounds() {
        return sounds;
    }

    /** The rows of the level without the border. */
    List<String> picture() {
        List<String> rows = new ArrayList<>();
        for (int y = 1; y < level.getSizeHeight() - 1; y++) {
            char[] row = new char[level.getSizeWidth() - 2];
            for (int x = 0; x < row.length; x++) {
                row[x] = symbol(level.getDisplayableElement(x + 1, y));
            }
            rows.add(new String(row));
        }
        return rows;
    }

    private static char symbol(DisplayableElementModel element) {
        ElementType type = element == null ? ElementType.DIRT : element.getType();
        return switch (type) {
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
            case CURSOR -> throw new IllegalStateException("Cursor on the grid");
        };
    }
}
