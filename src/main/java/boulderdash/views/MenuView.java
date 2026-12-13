package boulderdash.views;

import boulderdash.Options;
import boulderdash.controllers.NavigationBetweenViewController;
import boulderdash.helpers.LevelSelectorHelper;
import org.jetbrains.annotations.NotNull;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Objects;

/**
 * Menu view
 */
public class MenuView extends JFrame {
    private static final String MENU_IMAGE_PATH = "/drawable/app/menu_actual.jpg";
    private final JComboBox<String> menuLevelSelector;

    public MenuView(NavigationBetweenViewController navigationBetweenViewController) {

        // initialize the view
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setBounds(Options.WINDOW_X, Options.WINDOW_Y, Options.WINDOW_WIDTH, Options.WINDOW_HEIGHT);
        setTitle(Options.TITLE_PREFIX + "Menu");

        // create the view layout
        menuLevelSelector = LevelSelectorHelper.createLevelList();

        JPanel targetPanel = new JPanel();

        add(createMenuImage(), BorderLayout.CENTER);
        add(targetPanel, BorderLayout.SOUTH);

        @NotNull JPanel actionPanel = new JPanel();
        // add some buttons on the actionPanel
        JButton button2 = new JButton("Game");
        button2.addActionListener(navigationBetweenViewController);
        button2.setActionCommand(NavigationBetweenViewController.GAME_COMMAND);

        actionPanel.add(button2);

        JButton button1 = new JButton("Editor");
        button1.addActionListener(navigationBetweenViewController);
        button1.setActionCommand(NavigationBetweenViewController.EDITOR_COMMAND);

        actionPanel.add(button1);

        JButton button = new JButton("Quit");
        button.addActionListener(navigationBetweenViewController);
        button.setActionCommand(NavigationBetweenViewController.QUIT_COMMAND);

        actionPanel.add(button);

        targetPanel.add(menuLevelSelector, BorderLayout.NORTH);
        targetPanel.add(actionPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    /**
     * Creates the menu image, aligned to the top-left corner.
     *
     * @return Label showing the menu image
     */
    private static JLabel createMenuImage() {
        BufferedImage image;
        try (InputStream inputStream = MenuView.class.getResourceAsStream(MENU_IMAGE_PATH)) {
            Objects.requireNonNull(inputStream, "Image not found > " + MENU_IMAGE_PATH);
            image = Objects.requireNonNull(ImageIO.read(inputStream), "Not an image > " + MENU_IMAGE_PATH);
        } catch (IOException e) {
            throw new UncheckedIOException("Image could not be read > " + MENU_IMAGE_PATH, e);
        }
        JLabel label = new JLabel(new ImageIcon(image));
        label.setHorizontalAlignment(SwingConstants.LEFT);
        label.setVerticalAlignment(SwingConstants.TOP);
        return label;
    }

    /**
     * Gets the selected level identifier!
     *
     * @return Level identifier
     */
    public String getLevelIdentifier() {
        return (String) menuLevelSelector.getSelectedItem();
    }
}
