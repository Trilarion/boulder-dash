package boulderdash.views;

import java.util.Objects;
import java.io.UncheckedIOException;
import org.jetbrains.annotations.NotNull;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Specifies the menu image
 */
public class MenuImage extends JPanel { // TODO use composition instead and inline
    private static final String PATH = "/drawable/app/menu_actual.jpg";
    private BufferedImage imageFile;

    public MenuImage() {
        try (InputStream inputStream = MenuImage.class.getResourceAsStream(PATH)) {
            Objects.requireNonNull(inputStream, "Image not found > " + PATH);
            imageFile = Objects.requireNonNull(ImageIO.read(inputStream), "Not an image > " + PATH);
        } catch (IOException e) {
            throw new UncheckedIOException("Image could not be read > " + PATH, e);
        }
    }

    /**
     * Paints the component itself
     *
     * @param g Graphics element
     */
    @Override
    protected void paintComponent(@NotNull Graphics g) {
        super.paintComponent(g);

        g.drawImage(imageFile, 0, 0, null);
    }
}