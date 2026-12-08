package boulderdash.models;

import boulderdash.helpers.Sound;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the brick wall in the game.
 */
public class BrickWallModel extends DisplayableElementModel {
    private static final boolean isDestructible;
    private static final boolean canMove;
    private static final boolean impactExplosive;
    private static final boolean animate;
    private static final int priority;
    private static final boolean falling;
    private static final @NotNull Sound collideSound;

    /*
      Static dataset
      Specifies the physical parameters of the object
     */
    static {
        isDestructible = true;
        canMove = false;
        impactExplosive = false;
        animate = false;
        priority = 3;
        falling = false;
        collideSound = Sound.TOUCH;
    }

    public BrickWallModel() {
        super(isDestructible, canMove, ElementType.BRICK_WALL, priority, impactExplosive, animate, falling, collideSound);
        loadSprite(getSpriteName());
    }
}
