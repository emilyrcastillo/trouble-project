/*
 Purpose: The purpose of this program is to let 2 to 4 people play the board game Trouble in an
 actual window instead of the console. Before the game starts, the players pick how many of them
 there are and which color each one wants. Then each turn the current player clicks Roll, and if
 any of their pieces can legally move, they click the highlighted piece they want to move. The
 rules themselves (rolling, legal moves, bumping, extra turn on a 6, winning) are NOT in here,
 they live in TroubleGame. This class only builds the window and connects the clicks to the game.
 There is also a developer mode dropdown so we can pick the next roll during the demo instead of
 sitting there waiting on a 6.
*/
package gui;

import game.TroubleGame;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/*
 The TroubleGUI class is here to be the window itself. It EXTENDS JFrame (the same way the frames
 in the Liang Swing chapters do), so a TroubleGUI IS a JFrame and gets every window method for
 free (setTitle, pack, setVisible and so on). Its constructor makes the game and puts the board,
 the Roll button and the status line into the window, and main is the one that shows it.
*/
public class TroubleGUI extends JFrame {

    // These constants are here to improve readability and give names to the text the window shows,
    // so none of it is hard-coded down in the methods
    private static final String WINDOW_TITLE = "Trouble";
    private static final String ROLL_BUTTON_TEXT = "Roll";
    private static final String SETUP_TITLE = "Trouble Setup";
    private static final String DEV_LABEL_TEXT = "Dev roll:";

    // the choices for how many people are playing. Trouble needs at least 2 and the board only
    // has 4 corners, so these are the ONLY options
    private static final String[] PLAYER_COUNT_CHOICES = {"2", "3", "4"};

    // flips developer mode on and off. When it is true, the dev roll dropdown shows up next to
    // the Roll button. Switching it to false hides the dropdown so every roll is random again
    private static final boolean DEVELOPER_MODE = true;

    // the choices in the dev roll dropdown, which rolls whatever you've selected. There's no zero
    // roll, so "Random" takes index 0, and then the six numbers go after it so each one's index IS
    // its number (index 1 is "1", index 6 is "6") without having to use any math
    private static final String[] DEV_ROLL_CHOICES = {"Random", "1", "2", "3", "4", "5", "6"};

    // the index of "Random" in that dropdown, which means "just roll the real die"
    private static final int RANDOM_CHOICE = 0;

    // game, status and board are fields: they live in the class itself and not inside a method,
    // so every method in here can use them (a value handed in from outside would be a parameter).
    // the game itself. Every rule lives in here and the window only ever asks it to do things
    private final TroubleGame game;

    // the status line is just text that goes on the screen for the user while they're playing
    // the game. It sits along the top and says what just happened and whose turn it is
    private final JLabel status;

    // the board that draws the track, the home and finish spots, and all of the pieces
    private final BoardPanel board;

    // the developer mode dropdown for picking the next roll. It always gets made so the Roll
    // button can check it, but it only gets put on the screen when DEVELOPER_MODE is true
    private final JComboBox<String> devRollBox;

    /*
     The TroubleGUI constructor is here to build everything that goes inside of the window: the
     game, the status line, the board, the Roll button and the dev roll dropdown.
     The constructor only goes one time, so that it sets everything up for that object to be
     created. It has the same name as the class and no return type, and it doesn't return
     anything at all (nothing comes back).
     The order matters: the status line asks the game whose turn it is, so the game has to exist
     first, and the board needs both of them.
     It says throws Exception since making the game can throw one, and instead of catching it
     here, it passes it back up to main to deal with.
     parameters: 1 is the colors that got picked, in the order the players will take turns
    */
    public TroubleGUI(String[] playerColors) throws Exception {
        // makes the game itself with ONLY the colors that were picked
        game = new TroubleGame(playerColors);

        // makes the status line, which starts off by telling the first player to roll. There's no
        // getName() here: putting the player right next to a String makes Java call Emily's
        // toString() on its own, so it says "Red player" the same way all of her messages do
        status = new JLabel(game.getCurrentPlayer() + "'s turn. Click Roll.");

        // DARK MODE for the status line: a JLabel is see-through by default, so setOpaque(true) is
        // needed before its background color actually shows. If it's at 100% opacity, you can't
        // see through it at all. The colors come from BoardPanel's constants so the window matches
        status.setOpaque(true);
        status.setBackground(BoardPanel.BACKGROUND_COLOR);
        status.setForeground(BoardPanel.LINE_COLOR);

        // makes the board. It gets handed the game so it knows what to draw, and the status line
        // so it can update the message after a piece gets clicked
        board = new BoardPanel(game, status);

        // makes the dev roll dropdown out of the choices from up top
        devRollBox = new JComboBox<String>(DEV_ROLL_CHOICES);

        // makes the Roll button
        JButton rollButton = new JButton(ROLL_BUTTON_TEXT);

        // Registers a listener with the Roll button, the same way the Liang chapters do it.
        // ActionListener is the INTERFACE and actionPerformed is the one method it makes us
        // write, done in a nameless (anonymous) class right on the spot. When that action
        // listener notices the button got clicked, it immediately sends it to actionPerformed,
        // and then actionPerformed does the roll.
        rollButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // which dropdown choice is picked right now. Since "Random" is at index 0, any
                // other index is the exact number the roll should be
                int choice = devRollBox.getSelectedIndex();

                // both rolls can throw an Exception, so they get tried, and if one does throw,
                // the exception's message goes on the status line instead of crashing the program
                try {
                    // if "Random" is picked (or developer mode is off, which leaves it on Random),
                    // the normal roll runs and the real die gets rolled
                    if (choice == RANDOM_CHOICE) {
                        status.setText(game.roll());
                    // otherwise the OVERLOADED roll runs with the number that was picked.
                    // Override is the same name and the same parameters, overload is when you
                    // change the parameters, and roll(choice) takes an int where roll() takes none
                    } else {
                        status.setText(game.roll(choice));
                    }
                } catch (Exception ex) {
                    // a roll threw, so its error message goes on the status line instead
                    status.setText(ex.getMessage());
                }

                // asks Swing to redraw the board so the newly movable pieces show up highlighted
                board.repaint();
            }
        });

        // a plain panel to hold the controls next to each other along the bottom
        JPanel controls = new JPanel();

        // gives the controls panel the same dark background as the board
        controls.setBackground(BoardPanel.BACKGROUND_COLOR);

        // puts the Roll button into that panel
        controls.add(rollButton);

        // ONLY when developer mode is on, the dropdown and its label go in next to the button
        if (DEVELOPER_MODE) {
            JLabel devLabel = new JLabel(DEV_LABEL_TEXT);

            // light text so the label can actually be read on the dark background
            devLabel.setForeground(BoardPanel.LINE_COLOR);
            controls.add(devLabel);
            controls.add(devRollBox);
        }

        // BorderLayout splits the window into zones, so the status line sits along the top
        // (NORTH), the board takes up the middle (CENTER) and the controls sit along the bottom
        // (SOUTH). add can be called with no object in front of it since a TroubleGUI IS a JFrame
        add(status, BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);
    }

    /*
     The main method is here to be the starting point of the program. It asks the players for
     their colors, makes the window, and then gives it its finishing touches before showing it.
    */
    public static void main(String[] args) {
        // askPlayerColors pops up the boxes and returns an array of the colors that got picked
        String[] playerColors = askPlayerColors();

        // making the game can throw an Exception (like a bad color list), so building the
        // window gets tried, and if it throws, a little error box shows the message instead
        try {
            // makes a new instance of TroubleGUI, which runs its constructor (and JFrame's first,
            // thanks to the invisible super()) and builds everything inside of the window
            TroubleGUI frame = new TroubleGUI(playerColors);

            // setTitle is inherited from JFrame since a TroubleGUI IS a JFrame. It puts our
            // constant up in the title bar, so the title is always the same
            frame.setTitle(WINDOW_TITLE);

            // sizes the window to fit what is inside of it so nothing gets cut off
            frame.pack();

            // centers the window relative to nothing (null), which means the middle of the screen
            frame.setLocationRelativeTo(null);

            // EXIT_ON_CLOSE is a constant inside of JFrame. It makes the X actually end the program
            // instead of just hiding the window while it keeps running in the background
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // everything was built out of sight, so true is what finally shows the window
            frame.setVisible(true);
        } catch (Exception ex) {
            // the game couldn't be made, so a little error box pops up with the reason instead
            // of the window
            JOptionPane.showMessageDialog(null, ex.getMessage(), WINDOW_TITLE,
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /*
     The askPlayerColors method is here to pop up two kinds of little dialog boxes before the
     game starts. It asks how many players you want, and then it asks about the colors you want
     to choose (one box per player). A color that already got picked gets taken off the list, so two
     players can never end up with the same color.
     If a box gets closed or canceled instead of answered, it just falls back to the first choice
     so the program has a fighting chance of starting anyway.
     returns the picked colors in turn order back to main.
    */
    private static String[] askPlayerColors() {
        // asks how many people are playing using a dropdown of the choices from up top
        Object countAnswer = JOptionPane.showInputDialog(null, "How many players?", SETUP_TITLE,
                JOptionPane.QUESTION_MESSAGE, null, PLAYER_COUNT_CHOICES, PLAYER_COUNT_CHOICES[0]);

        // falls back to the smallest game if the box got canceled (it hands back null then)
        if (countAnswer == null) {
            countAnswer = PLAYER_COUNT_CHOICES[0];
        }

        // turns the answer back into a number so it can size the array of colors
        int playerCount = Integer.parseInt(countAnswer.toString());

        // the array that holds each player's color, in the order they will take turns
        String[] playerColors = new String[playerCount];

        // a list of the colors nobody has picked yet. It starts with all 4 of them in it
        ArrayList<String> colorsLeft = new ArrayList<String>();

        // fills that list using the game's own color list so the names always match the game's
        for (String color : TroubleGame.COLORS) {
            colorsLeft.add(color);
        }

        // asks each player for their color one at a time
        for (int playerNum = 0; playerNum < playerCount; playerNum++) {
            // turns the list of colors still left into an array, which the dropdown needs
            String[] choices = colorsLeft.toArray(new String[0]);

            // asks this player for their color using a dropdown of ONLY the colors still left
            Object colorAnswer = JOptionPane.showInputDialog(null,
                    "Player " + (playerNum + 1) + ", pick your color:", SETUP_TITLE,
                    JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);

            // falls back to the first color left if this box got canceled
            if (colorAnswer == null) {
                colorAnswer = choices[0];
            }

            // saves the color for this player
            playerColors[playerNum] = colorAnswer.toString();

            // takes that color off the list since you don't want to pick the same color twice
            colorsLeft.remove(playerColors[playerNum]);
        }

        // sends the picked colors back to main
        return playerColors;
    }
}
