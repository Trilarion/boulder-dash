/**
 * The Boulder Dash game. It is a single module, the dependencies between its packages are checked by a test.
 */
module boulderdash {
    requires java.xml;
    requires javafx.controls;
    requires javafx.media;
    requires javafx.web;
    requires static org.jetbrains.annotations;

    // JavaFX creates the application class
    exports boulderdash.app to javafx.graphics;
}
