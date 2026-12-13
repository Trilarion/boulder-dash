package boulderdash;

/**
 * Constants that define the game.
 */
public final class Options {

    /**
     * Size of the sprite
     */
    public static final int SPRITE_SIZE_X = 16;
    public static final int SPRITE_SIZE_Y = 16;

    /**
     * Width of the steel wall around every level, in cells. Level files do not contain it.
     */
    public static final int BORDER_SIZE = 1;

    /**
     * Width and height of a level created in the editor, without the border
     */
    public static final int EDITOR_LEVEL_SIZE = 25;

    /**
     * Number of diamonds a level needs at least
     */
    public static final int MIN_DIAMONDS = 3;

    /**
     * Time between two ticks of the game loop (ms). The sprites are animated on every tick.
     */
    public static final int TICK_MILLIS = 25;

    /**
     * Ticks between two moves of Rockford (100 ms)
     */
    public static final int ROCKFORD_TICKS = 4;

    /**
     * Ticks between two rounds of falling and expanding elements (250 ms)
     */
    public static final int PHYSICS_TICKS = 10;

    /**
     * Ticks between the end of a game and showing its result (200 ms)
     */
    public static final int END_TICKS = 8;

    /**
     * Time one animation frame is shown (ms)
     */
    public static final int FRAME_DURATION_MILLIS = 100;

    /**
     * Position of the main windows
     */
    public static final int WINDOW_X = 100;
    public static final int WINDOW_Y = 100;

    /**
     * Space between and around buttons and texts (pixels)
     */
    public static final int SPACING = 8;

    /**
     * Start of every window title
     */
    public static final String TITLE_PREFIX = "Boulder Dash | ";

    private Options() {
    }
}
