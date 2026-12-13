package boulderdash.models;

import boulderdash.helpers.Sound;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a ExpandingWall in the game.
 */
public class ExpandingWallModel extends DisplayableElementModel {
    private static final boolean destructible;
    private static final boolean canMove;
    private static final boolean impactExplosive;
    private static final boolean animate;
    private static final int priority;
    private static final boolean falling;
    private static final @NotNull Sound collideSound;

    /*
     * Static dataset
     * Specifies the physical parameters of the object
     */
    static {
        destructible = false;
        canMove = false;
        impactExplosive = false;
        animate = false;
        priority = 10;
        falling = false;
        collideSound = Sound.TOUCH;
    }

    public ExpandingWallModel() {
        super(destructible, canMove, ElementType.EXPANDING_WALL, priority, impactExplosive, animate, falling, collideSound);
        loadSprite(getSpriteName());
    }
}