package boulderdash.views;

import java.awt.*;
import java.util.Objects;

/**
 * The icon of the application windows.
 */
final class AppIcon {
    private static final String PATH = "/drawable/app/app_icon.png";

    private AppIcon() {
    }

    static Image load() {
        return Toolkit.getDefaultToolkit().getImage(Objects.requireNonNull(AppIcon.class.getResource(PATH), "Image not found > " + PATH));
    }
}
