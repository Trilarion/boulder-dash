package boulderdash.models;

import boulderdash.helpers.Sound;
import org.jetbrains.annotations.Nullable;

/**
 * Represents escape door.
 * <p>
 * A level has at most one exit door. It appears once the diamonds are collected; level files
 * and the editor cannot place one.
 */
public class DoorModel extends DisplayableElementModel {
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

    public DoorModel() {
        super(isDestructible, canMove, ElementType.DOOR, priority, impactExplosive, animate, falling, collideSound);
        loadSprite(getSpriteName());
    }
}
