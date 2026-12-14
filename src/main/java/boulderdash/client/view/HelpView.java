package boulderdash.client.view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * The help of the level editor.
 */
public final class HelpView extends Stage {

    public HelpView() {
        ViewSupport.initialize(this, "Help");
        ViewSupport.placeTopLeft(this);

        // layouts the view
        Label help = new Label("""
                To use the editor, you should :
                - Select an item on the list,
                - Move the RED cursor with the arrows
                - To place the selected item on the field, use the space bar.
                If you want to lock the placement of the things, hit shift once (to unlock, re-hit shift)
                Then, you can save & load your creation on game.
                You have to place at least 3 diamonds and 1 rockford!
                Diamonds needed : how many diamonds open the exit. Leave it empty to require all of them.
                Time limit : seconds until the game is lost. Leave it empty for no limit.
                Press Enter or click on the level to go back to the cursor.
                Have fun""");
        help.setPadding(new Insets(ViewSupport.SPACING));

        setScene(new Scene(help));
    }
}
