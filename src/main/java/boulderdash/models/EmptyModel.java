package boulderdash.models;

import boulderdash.helpers.Sound;
import org.jetbrains.annotations.Nullable;

/**
 * Represents "nothing".
 */
public class EmptyModel extends DisplayableElementModel {
    private static final boolean isDestructible;
    private static final boolean canMove;
    private static final boolean impactExplosive;
    private static final boolean animate;
    private static final int priority;
    private static final boolean falling;
    private static final @Nullable Sound collideSound;

    /*
      Static dataset
      Specifies the physical parameters of the object
     */
    static {
        isDestructible = false;
        canMove = false;
        impactExplosive = false;
        animate = false;
        priority = 0;
        falling = false;
        collideSound = null;
    }

    public EmptyModel() {
        super(isDestructible, canMove, ElementType.EMPTY, priority, impactExplosive, animate, falling, collideSound);
        loadSprite(getSpriteName());
    }
}
