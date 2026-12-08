package boulderdash.views;

import boulderdash.Options;
import javax.swing.*;
import java.awt.*;

/**
 * A help information view.
 */
public class HelpView extends JFrame {
    private static final int WIDTH_PIXELS = 560;
    private static final int HEIGHT_PIXELS = 150;


    /**
     * Generate the HelpView
     */
    public HelpView() {

        // initializes the view
        setVisible(true);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBounds(Options.WINDOW_X, Options.WINDOW_Y, WIDTH_PIXELS, HEIGHT_PIXELS);
        setTitle(Options.TITLE_PREFIX + "Help");

        // layouts the view
        JTextArea help = new JTextArea();
        help.setEditable(false);
        help.setText("""
                To use the editor, you should :
                - Select an item on the list,
                - Move the RED cursor with the arrows
                - To place the selected item on the field, use the space bar.
                If you want to lock the placement of the things, hit shift once (to unlock, re-hit shift)
                Then, you can save & load your creation on game.
                You have to place at least 3 diamonds and 1 rockford!
                Have fun"""); // TODO replace with string from resources (i18n)

        add(help, BorderLayout.CENTER);
    }

}
