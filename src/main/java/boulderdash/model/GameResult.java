package boulderdash.model;

/**
 * How a game ended.
 */
public enum GameResult {
    WON,
    /**
     * Lost, as Rockford was hit by a boulder or a diamond
     */
    ROCKFORD_HIT,
    /**
     * Lost, as the time limit of the level was reached
     */
    TIME_UP
}
