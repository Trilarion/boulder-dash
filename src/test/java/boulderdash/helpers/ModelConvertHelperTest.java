package boulderdash.helpers;

import boulderdash.exceptions.UnknownModelException;
import boulderdash.models.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModelConvertHelperTest {

    @ParameterizedTest
    @CsvSource({
            "black, boulderdash.models.EmptyModel",
            "Black, boulderdash.models.EmptyModel",
            "boulder, boulderdash.models.BoulderModel",
            "Brick Wall, boulderdash.models.BrickWallModel",
            "diamond, boulderdash.models.DiamondModel",
            "dirt, boulderdash.models.DirtModel",
            "Magic Wall, boulderdash.models.MagicWallModel",
            "rockford, boulderdash.models.RockfordModel",
            "steelwall, boulderdash.models.SteelWallModel",
            "Expanding Wall, boulderdash.models.ExpandingWallModel"
    })
    void mapsSpriteAndDisplayNamesToModels(String name, Class<?> expectedType) throws UnknownModelException {
        DisplayableElementModel model = ModelConvertHelper.toModel(name, false);

        assertInstanceOf(expectedType, model);
        assertNotNull(model.getSprite(), "sprite should be loaded from resources");
    }

    @Test
    void passesConvertibleFlagToBoulder() throws UnknownModelException {
        assertTrue(ModelConvertHelper.toModel("boulder", true).isConvertible());
        assertFalse(ModelConvertHelper.toModel("boulder", false).isConvertible());
    }

    @Test
    void unknownNameThrows() {
        UnknownModelException ex = assertThrows(UnknownModelException.class,
                () -> ModelConvertHelper.toModel("unicorn", false));
        assertTrue(ex.getMessage().contains("unicorn"));
    }

    @Test
    void diamondHasExpectedPhysicalProperties() throws UnknownModelException {
        DisplayableElementModel diamond = ModelConvertHelper.toModel("diamond", false);

        assertTrue(diamond.isDestructible());
        assertTrue(diamond.isMoving());
        assertEquals("diamond", diamond.getSpriteName());
        assertEquals(Sound.COIN, diamond.getCollideSound());
    }
}
