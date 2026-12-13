package boulderdash.views;

import boulderdash.controllers.GameController;
import boulderdash.controllers.GameKeyController;
import boulderdash.models.LevelModel;
import org.jetbrains.annotations.NotNull;

/**
 * Game field view for the game itself.
 */
public class GameGroundView extends GroundView {

    /**
     * @param gameController Game controller
     * @param levelModel     Level model
     */
    public GameGroundView(@NotNull GameController gameController, LevelModel levelModel) {
        super(levelModel);

        GameKeyController keyController = new GameKeyController(levelModel, gameController.getRockfordUpdateController());
        setOnKeyPressed(keyController::keyPressed);
        setOnKeyReleased(keyController::keyReleased);
    }
}
