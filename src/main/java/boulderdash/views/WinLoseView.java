package boulderdash.views;

import javax.swing.*;

public class WinLoseView extends JFrame {
    private static final int X = 300;
    private static final int Y = 300;
    private static final int WIDTH_PIXELS = 250;
    private static final int HEIGHT_PIXELS = 100;


    /**
     * Generate the WinLoseView
     *
     * @param won Whether the player won the game
     */
    public WinLoseView(boolean won) {
        // initializes the view
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBounds(X, Y, WIDTH_PIXELS, HEIGHT_PIXELS);
        setTitle("END OF THE GAME ! ");

        // Creates the view layout
        JTextArea help = new JTextArea();
        help.setEditable(false);
        if (won)
            help.setText("You win the game!");
        else
            help.setText("You lose the game! Try again!");

        add(help);

        setVisible(true);
    }

}
