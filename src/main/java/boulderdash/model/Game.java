package boulderdash.model;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalInt;
import java.util.function.Consumer;
import java.util.random.RandomGenerator;

/**
 * A game on a level, with all the rules. It advances in ticks and does not measure real time. It is not thread
 * safe.
 */
public final class Game {

    /**
     * Rate at which {@link #tick()} has to be called
     */
    public static final int TICKS_PER_SECOND = 40;

    /**
     * Ticks between two moves of Rockford
     */
    static final int ROCKFORD_TICKS = 4;

    /**
     * Ticks between two rounds of falling and expanding elements
     */
    static final int PHYSICS_TICKS = 10;

    /**
     * Ticks between the end of a game and reporting its result, so that the final state can be seen
     */
    static final int END_TICKS = 8;

    private final Level level;
    private final RandomGenerator random;
    private final Consumer<GameEvent> listener;

    // null while the game is running
    private @Nullable GameResult result;
    private boolean paused;
    private long ticks;
    private int endTicksLeft = END_TICKS;
    private int score;
    private int remainingDiamonds;
    // a level has at most one exit door, see openExit()
    private boolean exitOpen;

    private Position rockford;
    // null while Rockford stands
    private @Nullable Direction direction;
    private @Nullable Position pendingMove;
    // direction in which Rockford bumped into a wall, so that a held key is reported only once
    private @Nullable Direction bumpedDirection;
    // cells that received an element in the current round, so that it does not act again in that round
    private boolean[][] handled;

    /**
     * @param level    Level, is changed by the game
     * @param random   Decides where the exit appears
     * @param listener Is told about what happens
     * @throws InvalidLevelException if there is no Rockford in the level
     */
    public Game(@NotNull Level level, @NotNull RandomGenerator random, @NotNull Consumer<GameEvent> listener)
            throws InvalidLevelException {
        this.level = level;
        this.random = random;
        this.listener = listener;
        remainingDiamonds = level.getDiamondQuota().orElseGet(() -> level.count(ElementType.DIAMOND));
        rockford = level.findRockford().orElseThrow(() -> new InvalidLevelException("The level has no Rockford"));
    }

    public @NotNull Level getLevel() {
        return level;
    }

    /**
     * @return Number of collected diamonds
     */
    public int getScore() {
        return score;
    }

    /**
     * @return Number of diamonds to collect until the exit appears
     */
    public int getRemainingDiamonds() {
        return remainingDiamonds;
    }

    /**
     * @return Seconds until the game is lost, rounded up, empty if the level has no time limit
     */
    public @NotNull OptionalInt getRemainingSeconds() {
        OptionalInt timeLimit = level.getTimeLimit();
        return timeLimit.isEmpty() ? timeLimit
                : OptionalInt.of((int) (timeLimit.getAsInt() - ticks / TICKS_PER_SECOND));
    }

    /**
     * @return Direction in which Rockford runs, null if he stands
     */
    public @Nullable Direction getRockfordDirection() {
        return direction;
    }

    /**
     * @return Number of ticks that were played, without the time the game was paused
     */
    public long getTicks() {
        return ticks;
    }

    /**
     * @return Whether the game is neither won nor lost, also while it is paused
     */
    public boolean isRunning() {
        return result == null;
    }

    /**
     * @return How the game ended, null while it is running
     */
    public @Nullable GameResult getResult() {
        return result;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    /**
     * Turns Rockford in a direction. He moves there with the next move tick, if nothing is in the way. He also turns
     * if there is, as this is how he pushes a boulder.
     *
     * @param newDirection Direction
     */
    public void run(@NotNull Direction newDirection) {
        if (!isRunning()) {
            return;
        }
        direction = newDirection;

        Position target = rockford.next(newDirection);
        ElementType type = level.get(target).getType();
        if (type.isEnterable()) {
            pendingMove = target;
            bumpedDirection = null;
        } else if (type.isWall() && !paused && bumpedDirection != newDirection) {
            bumpedDirection = newDirection;
            listener.accept(GameEvent.WALL_BUMPED);
        }
    }

    /**
     * Lets Rockford stand. A move that is already due is still done.
     */
    public void stand() {
        direction = null;
        bumpedDirection = null;
    }

    /**
     * Advances the game by one tick. Nothing changes while it is paused. Once it has ended, the result is reported
     * after a short delay.
     */
    public void tick() {
        if (!isRunning()) {
            if (endTicksLeft > 0 && --endTicksLeft == 0) {
                listener.accept(result == GameResult.WON ? GameEvent.WON : GameEvent.LOST);
            }
            return;
        }
        if (paused) {
            return;
        }

        ticks++;
        if (ticks % ROCKFORD_TICKS == 0) {
            moveRockford();
        }
        if (isRunning() && ticks % PHYSICS_TICKS == 0) {
            doRound();
        }
        // last, so that a game won with the last tick stays won
        if (isRunning() && isTimeUp()) {
            result = GameResult.TIME_UP;
            listener.accept(GameEvent.TIME_UP);
        }
    }

    private boolean isTimeUp() {
        OptionalInt remainingSeconds = getRemainingSeconds();
        return remainingSeconds.isPresent() && remainingSeconds.getAsInt() <= 0;
    }

    /**
     * Does the latest move of Rockford, if there is one. It is dropped if something has moved into the way since it
     * was requested.
     */
    private void moveRockford() {
        Position target = pendingMove;
        pendingMove = null;
        if (target == null || !level.get(target).getType().isEnterable()) {
            return;
        }

        ElementType entered = level.get(target).getType();
        move(rockford, target);
        rockford = target;

        if (entered == ElementType.DIAMOND) {
            score++;
            remainingDiamonds = Math.max(0, remainingDiamonds - 1);
            listener.accept(GameEvent.DIAMOND_COLLECTED);
            if (remainingDiamonds == 0 && !exitOpen) {
                openExit();
            }
        } else if (entered == ElementType.DOOR) {
            result = GameResult.WON;
        }
    }

    /**
     * Puts the exit door on a random cell, but not where Rockford is.
     * <p>
     * A level has at most one exit door. A second one is not allowed, also not when further diamonds are collected
     * later, for example ones made by a magic wall.
     */
    private void openExit() {
        Position exit;
        do {
            int x = Level.BORDER + random.nextInt(level.getWidth() - 2 * Level.BORDER);
            int y = Level.BORDER + random.nextInt(level.getHeight() - 2 * Level.BORDER);
            exit = new Position(x, y);
        } while (exit.equals(rockford));

        level.set(exit, new Element(ElementType.DOOR));
        exitOpen = true;
    }

    /**
     * Makes boulders and diamonds fall and walls expand. Every element acts at most once. The cells are examined from
     * the bottom to the top, so that things fall only one cell.
     */
    private void doRound() {
        handled = new boolean[level.getWidth()][level.getHeight()];
        for (int x = level.getWidth() - 1; x >= 0; x--) {
            for (int y = level.getHeight() - 1; y >= 0; y--) {
                if (handled[x][y]) {
                    continue;
                }
                ElementType type = level.get(x, y).getType();
                if (type.canFall()) {
                    updateFallingElement(new Position(x, y));
                } else if (type == ElementType.EXPANDING_WALL) {
                    expandWall(new Position(x, y));
                }
            }
        }
    }

    private void expandWall(Position wall) {
        for (Direction side : new Direction[]{Direction.LEFT, Direction.RIGHT}) {
            Position next = wall.next(side);
            if (isEmpty(next)) {
                level.set(next, new Element(ElementType.EXPANDING_WALL));
                markHandled(next);
            }
        }
    }

    /**
     * Lets a boulder or diamond do the first thing that applies
     */
    private void updateFallingElement(Position position) {
        Element element = level.get(position);
        Position below = position.next(Direction.DOWN);
        Position left = position.next(Direction.LEFT);
        Position right = position.next(Direction.RIGHT);
        ElementType typeBelow = level.get(below).getType();

        if (typeBelow == ElementType.EMPTY) {
            fall(position, below);
        } else if (typeBelow == ElementType.BOULDER) {
            if (isEmpty(left.next(Direction.DOWN))) {
                fall(position, left.next(Direction.DOWN));
            } else if (isEmpty(right.next(Direction.DOWN))) {
                fall(position, right.next(Direction.DOWN));
            }
        } else if (typeBelow == ElementType.ROCKFORD && element.isFalling()) {
            explode(below);
        } else if (typeBelow == ElementType.MAGIC_WALL) {
            passMagicWall(position, below.next(Direction.DOWN));
        } else if (typeBelow.isSmashable() && element.isFalling()) {
            clear(position);
            clear(below);
        } else if (isPushed(Direction.RIGHT, left, right)) {
            push(position, right);
        } else if (isPushed(Direction.LEFT, right, left)) {
            push(position, left);
        } else {
            element.setFalling(false);
        }
    }

    private void fall(Position from, Position to) {
        level.get(from).setFalling(true);
        move(from, to);
        markHandled(to);
    }

    private boolean isPushed(Direction pushDirection, Position pusher, Position target) {
        return direction == pushDirection && level.get(pusher).getType() == ElementType.ROCKFORD && isEmpty(target);
    }

    private void push(Position from, Position to) {
        move(from, to);
        markHandled(to);
    }

    /**
     * Lets a boulder pass through a magic wall, if there is space below it. A convertible one becomes a diamond, any
     * other disappears. Diamonds do not pass.
     */
    private void passMagicWall(Position position, Position behindWall) {
        Element element = level.get(position);
        ElementType typeBehindWall = level.get(behindWall).getType();
        if (element.getType() != ElementType.BOULDER
                || (typeBehindWall != ElementType.DIRT && typeBehindWall != ElementType.EMPTY)) {
            return;
        }
        clear(position);
        if (element.isConvertible()) {
            level.set(behindWall, new Element(ElementType.DIAMOND));
            markHandled(behindWall);
        }
    }

    /**
     * Rockford is hit: he and everything around him is destroyed, and the game is lost
     */
    private void explode(Position center) {
        for (int x = center.x() - 1; x <= center.x() + 1; x++) {
            for (int y = center.y() - 1; y <= center.y() + 1; y++) {
                Position position = new Position(x, y);
                if (level.isInside(position)) {
                    clear(position);
                }
            }
        }
        result = GameResult.ROCKFORD_HIT;
        listener.accept(GameEvent.ROCKFORD_HIT);
    }

    private boolean isEmpty(Position position) {
        return level.get(position).getType() == ElementType.EMPTY;
    }

    private void clear(Position position) {
        level.set(position, new Element(ElementType.EMPTY));
    }

    private void move(Position from, Position to) {
        level.set(to, level.get(from));
        clear(from);
    }

    private void markHandled(Position position) {
        handled[position.x()][position.y()] = true;
    }
}
