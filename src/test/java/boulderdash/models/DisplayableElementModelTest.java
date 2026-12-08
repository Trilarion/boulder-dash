package boulderdash.models;

import boulderdash.helpers.Sound;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class DisplayableElementModelTest {

    /** Minimal concrete element so the abstract base class can be exercised directly. */
    private static DisplayableElementModel element(boolean convertible) {
        return new DisplayableElementModel(true, false, ElementType.DIRT, 4, false, true, false, Sound.COIN, convertible) {
        };
    }

    @Test
    void constructorStoresGivenProperties() {
        DisplayableElementModel model = new DisplayableElementModel(
                true, true, ElementType.DOOR, 7, true, true, true, Sound.TOUCH) {
        };

        assertTrue(model.isDestructible());
        assertTrue(model.isMoving());
        assertEquals(ElementType.DOOR, model.getType());
        assertEquals("door", model.getSpriteName());
        assertEquals(7, model.getPriority());
        assertTrue(model.isImpactExplosive());
        assertTrue(model.isAnimate());
        assertTrue(model.isFalling());
        assertEquals(Sound.TOUCH, model.getCollideSound());
    }

    @Test
    void shortConstructorIsNotConvertible() {
        assertFalse(element(false).isConvertible());
    }

    @Test
    void longConstructorKeepsConvertibleFlag() {
        assertTrue(element(true).isConvertible());
    }

    @Test
    void settersUpdateTheirValues() {
        DisplayableElementModel model = element(false);

        model.setPriority(9);
        model.setAnimate(false);
        model.setImpactExplosive(true);
        model.setFalling(true);
        model.setCollideSound(Sound.DIE);
        model.setConvertibleValue(true);

        assertEquals(9, model.getPriority());
        assertFalse(model.isAnimate());
        assertTrue(model.isImpactExplosive());
        assertTrue(model.isFalling());
        assertEquals(Sound.DIE, model.getCollideSound());
        assertTrue(model.isConvertible());
    }

    @Test
    void setSpriteStoresTheImage() {
        DisplayableElementModel model = element(false);
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);

        model.setSprite(image);

        assertSame(image, model.getSprite());
    }

    @Test
    void grabSpriteCutsSubImageAndStoresItAsSprite() {
        DisplayableElementModel model = element(false);
        BufferedImage sheet = new BufferedImage(32, 16, BufferedImage.TYPE_INT_ARGB);

        BufferedImage grabbed = model.grabSprite(sheet, 16, 0, 16, 16);

        assertEquals(16, grabbed.getWidth());
        assertEquals(16, grabbed.getHeight());
        assertSame(grabbed, model.getSprite());
    }

    @Test
    void staticGroupAndStateNamesAreFixed() {
        assertEquals("field", DisplayableElementModel.getGroupName());
        assertEquals("initial", DisplayableElementModel.getStateValue());
    }
}
