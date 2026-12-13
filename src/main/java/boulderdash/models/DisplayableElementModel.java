package boulderdash.models;

import boulderdash.helpers.Sound;
import java.util.Objects;
import java.io.UncheckedIOException;
import java.io.InputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import java.io.IOException;

/**
 * Represents a abstract displayable element
 */
public abstract class DisplayableElementModel {
    /**
     * Distance between two frames on a sprite sheet (pixels)
     */
    protected static final int FRAME_SPACING = 24;
    private static final String IMAGE_DIRECTORY = "/drawable/field/";
    private static final String IMAGE_EXTENSION = ".gif";
    private static final @NotNull String groupName;
    private static final @NotNull String stateValue;

    /*
      Static dataset
     */
    static {
        groupName = "field";
        stateValue = "initial";
    }

    private final boolean destructible;
    private final boolean moving;
    private final ElementType type;
    private boolean animate;
    private boolean impactExplosive;
    private int priority;
    private @Nullable Image sprite;
    private boolean falling;
    private boolean convertible;
    private Sound collideSound;

    /**
     * @param destructible    Object destructible?
     * @param moving          Object is moving?
     * @param spriteName      Object sprite name?
     * @param priority        Object priority?
     * @param impactExplosive Object explodes on impact?
     * @param animate         Object can be animated?
     */
    public DisplayableElementModel(boolean destructible, boolean moving, ElementType type, int priority, boolean impactExplosive, boolean animate, boolean falling, Sound collideSound, boolean convertible) {
        this.moving = moving;
        this.destructible = destructible;
        this.type = type;
        this.priority = priority;
        this.animate = animate;
        this.impactExplosive = impactExplosive;
        this.falling = falling;
        this.convertible = convertible;
        this.collideSound = collideSound;
    }

    public DisplayableElementModel(boolean destructible, boolean moving, ElementType type, int priority, boolean impactExplosive, boolean animate, boolean falling, Sound collideSound) {
        this(
                destructible, moving, type, priority, impactExplosive, animate, falling, collideSound, false
        );
    }

    /**
     * Gets the group name value
     *
     * @return Group name value
     */
    public static String getGroupName() {
        return groupName;
    }

    /**
     * Gets the state value
     *
     * @return State value
     */
    public static String getStateValue() {
        return stateValue;
    }

    /**
     * Gets the 'destructible' value
     *
     * @return Whether object is destructible or not
     */
    public boolean isDestructible() {
        return destructible;
    }

    /**
     * Gets the 'moving' value
     *
     * @return Whether object is moving or not
     */
    public boolean isMoving() {
        return moving;
    }

    /**
     * Gets the sprite name value
     *
     * @return Sprite name value
     */
    public String getSpriteName() {
        return type.spriteName();
    }

    /**
     * @return Kind of the element
     */
    public ElementType getType() {
        return type;
    }

    /**
     * Gets the priority of the object
     *
     * @return Object priority
     */
    public int getPriority() {
        return priority;
    }

    /**
     * Sets the priority of the object
     *
     * @param priority Object priority
     */
    public void setPriority(int priority) {
        this.priority = priority;
    }

    /**
     * Gets the 'animate' value
     *
     * @return Whether object is animated or not
     */
    public boolean isAnimate() {
        return animate;
    }

    /**
     * Sets the 'animate' value
     */
    public void setAnimate(boolean animate) {
        this.animate = animate;
    }

    /**
     * Gets the 'impact explosive' value
     *
     * @return Whether object explodes on impact or not
     */
    public boolean isImpactExplosive() {
        return impactExplosive;
    }

    /**
     * Sets the 'impact explosive' value
     */
    public void setImpactExplosive(boolean impactExplosive) {
        this.impactExplosive = impactExplosive;
    }

    /**
     * Gets the sprite
     *
     * @return Sprite object
     */
    public Image getSprite() {
        return sprite;
    }

    /**
     * Sets the sprite
     *
     * @param sprite Sprite object
     */
    public void setSprite(Image sprite) {
        this.sprite = sprite;
    }

    /**
     * Loads the target sprite
     *
     * @param spriteName Sprite name
     * @return Sprite object
     */
    public @NotNull Image loadSprite(String spriteName) {
        String path = IMAGE_DIRECTORY + spriteName + IMAGE_EXTENSION;

        try (InputStream inputStream = DisplayableElementModel.class.getResourceAsStream(path)) {
            Objects.requireNonNull(inputStream, "Image not found > " + path);
            Image image = new Image(inputStream);
            if (image.isError()) {
                throw new IOException("Not an image > " + path, image.getException());
            }
            sprite = image;
        } catch (IOException e) {
            throw new UncheckedIOException("Image could not be read > " + path, e);
        }

        return sprite;
    }

    /**
     * Grabs the sprite from the large image containing all the static sprites items
     *
     * @param spriteSheet Sprite sheet instance
     * @param x           Sub image horizontal offset on sprite sheet
     * @param y           Sub image vertical offset on sprite sheet
     * @param width       Sub image width on sprite sheet
     * @param height      Sub image height on sprite sheet
     * @return Target sub image
     */
    public Image grabSprite(@NotNull Image spriteSheet, int x, int y, int width, int height) {
        Image subImage = new WritableImage(spriteSheet.getPixelReader(), x, y, width, height);

        sprite = subImage;
        return subImage;
    }

    /**
     * Gets the falling state of the object
     *
     * @return Whether object is falling or not
     */
    public boolean isFalling() {
        return falling;
    }

    /**
     * Sets the falling state of the object
     *
     * @param falling Whether object is falling or not
     */
    public void setFalling(boolean falling) {
        this.falling = falling;
    }

    /**
     * Gets the collide-sound of the object
     *
     * @return Collide sound
     */
    public Sound getCollideSound() {
        return collideSound;
    }

    /**
     * Sets the collide-sound of the object
     *
     * @param collideSound Collide sound
     */
    public void setCollideSound(Sound collideSound) {
        this.collideSound = collideSound;
    }

    /**
     * Gets the convertible value of the object
     *
     * @return Convertible value
     */
    public boolean isConvertible() {
        return convertible;
    }

    /**
     * Sets the convertible value of the object
     *
     * @param convertible Convertible value
     */
    public void setConvertibleValue(boolean convertible) {
        this.convertible = convertible;
    }

    /**
     * Function to update the sprites
     *
     * @param currentTimeMillis Current time in milliseconds
     */
    public void update(long currentTimeMillis) {
    }
}
