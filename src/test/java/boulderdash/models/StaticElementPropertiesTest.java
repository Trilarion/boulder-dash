package boulderdash.models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the physical parameters that each concrete element declares in its static dataset.
 */
class StaticElementPropertiesTest {

    static Stream<Arguments> elements() {
        return Stream.of(
                Arguments.of(new BoulderModel(false), false, true, 2, "boulder", "die"),
                Arguments.of(new DiamondModel(), true, true, 0, "diamond", "coin"),
                Arguments.of(new DoorModel(), false, false, 0, "door", null),
                Arguments.of(new MagicWallModel(), false, false, 3, "magicwall", "touch"),
                Arguments.of(new ExpandingWallModel(), false, false, 10, "expandingwall", null),
                Arguments.of(new CursorModel(), false, false, 0, "cursor", null),
                Arguments.of(new EmptyModel(), false, false, 0, "black", null),
                Arguments.of(new BrickWallModel(), true, false, 3, "brickwall", "touch"),
                Arguments.of(new SteelWallModel(), false, false, 3, "steelwall", "touch"),
                Arguments.of(new DirtModel(), true, false, 0, "dirt", null)
        );
    }

    @ParameterizedTest(name = "{4} has destructible/moving/priority/sound as declared")
    @MethodSource("elements")
    void declaresExpectedPhysicalProperties(DisplayableElementModel element,
                                            boolean destructible,
                                            boolean moving,
                                            int priority,
                                            String spriteName,
                                            String collideSound) {
        assertEquals(destructible, element.isDestructible());
        assertEquals(moving, element.isMoving());
        assertEquals(priority, element.getPriority());
        assertEquals(spriteName, element.getSpriteName());
        assertEquals(collideSound, element.getCollideSound());
    }

    @ParameterizedTest(name = "{4} loads a sprite from resources")
    @MethodSource("elements")
    void loadsSpriteFromResources(DisplayableElementModel element,
                                  boolean destructible,
                                  boolean moving,
                                  int priority,
                                  String spriteName,
                                  String collideSound) {
        assertNotNull(element.getSprite());
    }

    @Test
    void boulderConvertibleFlagIsPassedThrough() {
        assertTrue(new BoulderModel(true).isConvertible());
        assertFalse(new BoulderModel(false).isConvertible());
    }

    @Test
    void doorIsNotAnimatedAndNotFalling() {
        DoorModel door = new DoorModel();

        assertFalse(door.isAnimate());
        assertFalse(door.isFalling());
        assertFalse(door.isImpactExplosive());
    }

    @Test
    void boulderAnimatesButDoesNotExplodeOnImpact() {
        BoulderModel boulder = new BoulderModel(false);

        assertTrue(boulder.isAnimate());
        assertFalse(boulder.isImpactExplosive());
    }
}
