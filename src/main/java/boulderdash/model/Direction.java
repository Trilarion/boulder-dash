package boulderdash.model;

/**
 * The directions in which Rockford can move.
 */
public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * @return Horizontal step, in cells
     */
    public int dx() {
        return dx;
    }

    /**
     * @return Vertical step, in cells
     */
    public int dy() {
        return dy;
    }
}
