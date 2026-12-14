package boulderdash.model;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Changes a level: a cursor moves over it and places elements.
 */
public final class LevelEditor {

    /**
     * Width and height of a new level, without the steel wall around it
     */
    static final int NEW_LEVEL_SIZE = 25;

    /**
     * Number of diamonds a level needs at least
     */
    static final int MIN_DIAMONDS = 3;

    private final Level level;
    private Position cursor = new Position(Level.BORDER, Level.BORDER);
    private @Nullable ElementType pickedType;
    private boolean continuous;

    /**
     * @param level Level to change
     */
    public LevelEditor(@NotNull Level level) {
        this.level = level;
    }

    /**
     * @return A new level, full of dirt
     */
    public static @NotNull Level createNewLevel() {
        return new Level(NEW_LEVEL_SIZE, NEW_LEVEL_SIZE);
    }

    public @NotNull Level getLevel() {
        return level;
    }

    public @NotNull Position getCursor() {
        return cursor;
    }

    /**
     * @param pickedType Element to place, null for none
     */
    public void setPickedType(@Nullable ElementType pickedType) {
        this.pickedType = pickedType;
    }

    /**
     * Moves the cursor, unless it is at the edge of the level
     *
     * @param direction Direction
     */
    public void moveCursor(@NotNull Direction direction) {
        Position next = cursor.next(direction);
        if (level.isInside(next)) {
            cursor = next;
        }
        placeIfContinuous();
    }

    /**
     * Switches continuous placement on or off, which places the picked element wherever the cursor goes
     */
    public void toggleContinuous() {
        continuous = !continuous;
        placeIfContinuous();
    }

    private void placeIfContinuous() {
        if (continuous) {
            place();
        }
    }

    /**
     * Places the picked element at the cursor. There can be only one Rockford in a level.
     */
    public void place() {
        if (pickedType == null || pickedType == ElementType.ROCKFORD && level.findRockford().isPresent()) {
            return;
        }
        level.set(cursor, new Element(pickedType));
    }

    /**
     * Checks whether the level has everything that is needed to save it
     *
     * @throws InvalidLevelException if something is missing, or more diamonds are needed than there are
     */
    public void validate() throws InvalidLevelException {
        if (level.count(ElementType.DIAMOND) < MIN_DIAMONDS) {
            throw new InvalidLevelException("Add at least " + MIN_DIAMONDS + " diamonds!");
        }
        if (level.findRockford().isEmpty()) {
            throw new InvalidLevelException("Add Rockford on the map!");
        }
        int available = countAvailableDiamonds();
        if (level.getDiamondQuota().orElse(0) > available) {
            throw new InvalidLevelException("The level has only " + available + " diamonds to collect!");
        }
    }

    /**
     * @return Number of diamonds in the level, with those a magic wall can make
     */
    private int countAvailableDiamonds() {
        int diamonds = level.count(ElementType.DIAMOND);
        if (level.count(ElementType.MAGIC_WALL) == 0) {
            return diamonds;
        }
        for (int x = 0; x < level.getWidth(); x++) {
            for (int y = 0; y < level.getHeight(); y++) {
                Element element = level.get(x, y);
                if (element.getType() == ElementType.BOULDER && element.isConvertible()) {
                    diamonds++;
                }
            }
        }
        return diamonds;
    }
}
