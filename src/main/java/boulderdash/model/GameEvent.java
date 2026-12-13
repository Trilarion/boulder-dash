package boulderdash.model;

/**
 * What a game reports to the outside.
 */
public enum GameEvent {
    DIAMOND_COLLECTED,
    WALL_BUMPED,
    /**
     * Rockford was hit by a boulder or a diamond
     */
    ROCKFORD_HIT,
    /**
     * The game was won. Reported once, after a short delay.
     */
    WON,
    /**
     * The game was lost. Reported once, after a short delay.
     */
    LOST
}
