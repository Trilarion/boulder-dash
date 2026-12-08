package boulderdash.views;

import boulderdash.Options;
import boulderdash.controllers.GameController;
import boulderdash.models.LevelModel;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;

/**
 * Specifies the game view itself.
 */
public class GameView extends JFrame {
    private final @NotNull GameGroundView gameGroundView;

    /**
     * @param gameController Game controller
     * @param levelModel     Level model
     */
    public GameView(GameController gameController, @NotNull LevelModel levelModel) {

        setVisible(false);
        setResizable(false);

        // UI parameters
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setBounds(Options.WINDOW_X, Options.WINDOW_Y, Options.WINDOW_WIDTH, Options.WINDOW_HEIGHT);

        // App parameters
        setTitle(Options.TITLE_PREFIX + "Game");

        setIconImage(AppIcon.load());

        // view layout
        gameGroundView = new GameGroundView(gameController, levelModel);
        @NotNull JPanel actionPanel = new JPanel();
        JPanel informationPanel = new InformationPanel(levelModel);
        informationPanel.setBackground(Color.white);


        // Add some buttons on the informationPanel
        JButton button2 = new JButton("Restart");
        button2.addActionListener(gameController);
        button2.setActionCommand(GameController.RESTART_COMMAND);

        actionPanel.add(button2);
        JButton button1 = new JButton("Pause");
        button1.addActionListener(gameController);
        button1.setActionCommand(GameController.PAUSE_COMMAND);

        actionPanel.add(button1);
        JButton button = new JButton("Menu");
        button.addActionListener(gameController);
        button.setActionCommand(GameController.MENU_COMMAND);

        actionPanel.add(button);

        add(actionPanel, BorderLayout.SOUTH);
        add(informationPanel, BorderLayout.NORTH);
        add(gameGroundView, BorderLayout.CENTER);

        gameGroundView.grabFocus();
    }

    /**
     * Gets the game field view
     *
     * @return Game field view
     */
    public GameGroundView getGameFieldView() {
        return gameGroundView;
    }

}