package boulderdash.views;

import boulderdash.Options;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * A help information view.
 */
public class HelpView extends Stage {

    /**
     * Generate the HelpView
     */
    public HelpView() {
        setTitle(Options.TITLE_PREFIX + "Help");
        getIcons().add(AppIcon.load());

        // layouts the view
        Label help = new Label("""
                To use the editor, you should :
                - Select an item on the list,
                - Move the RED cursor with the arrows
                - To place the selected item on the field, use the space bar.
                If you want to lock the placement of the things, hit shift once (to unlock, re-hit shift)
                Then, you can save & load your creation on game.
                You have to place at least 3 diamonds and 1 rockford!
                Have fun""");
        help.setPadding(new Insets(Options.SPACING));

        setScene(new Scene(help));
        setResizable(false);
        setX(Options.WINDOW_X);
        setY(Options.WINDOW_Y);

        show();
    }
}
