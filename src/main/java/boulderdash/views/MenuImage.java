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
    private BufferedImage imageFile;

    public MenuImage() {
        String path = "/drawable/app/menu_actual.jpg"; // TODO replace with constant

        try (InputStream inputStream = MenuImage.class.getResourceAsStream(path)) {
            Objects.requireNonNull(inputStream, "Image not found > " + path);
            imageFile = Objects.requireNonNull(ImageIO.read(inputStream), "Not an image > " + path);
        } catch (IOException e) {
            throw new UncheckedIOException("Image could not be read > " + path, e);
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