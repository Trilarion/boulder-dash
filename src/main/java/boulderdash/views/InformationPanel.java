package boulderdash.views;

import boulderdash.Options;
import boulderdash.models.GameInformationModel;
import boulderdash.models.LevelModel;
import boulderdash.utils.Observer;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.jetbrains.annotations.NotNull;

/**
 * Information panel element.
 */
public class InformationPanel extends StackPane implements Observer<String> {
    private final GameInformationModel gameInformationModel;
    private final @NotNull Label text = new Label();

    public InformationPanel(@NotNull LevelModel levelModel) {
        gameInformationModel = levelModel.getGameInformationModel();
        gameInformationModel.addObserver(this);

        setBackground(Background.fill(Color.WHITE));
        setPadding(new Insets(Options.SPACING));
        getChildren().add(text);
        updateText();
    }

    /**
     * Updates the panel
     */
    @Override
    public void update(@NotNull String notification) {
        updateText();
    }

    private void updateText() {
        text.setText("Score : " + gameInformationModel.getScore()
                + "\nRemaining diamonds : " + gameInformationModel.getRemainingDiamonds());
    }
}
