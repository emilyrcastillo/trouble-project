package gui;

import piece.Piece;
import player.Player;
import game.TroubleGame;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.JLabel;
import javax.swing.JPanel;

/*
 The BoardPanel class is here to be the actual board on the screen. It draws the track, the home
 and finish spots and every piece, and it turns a mouse click on a highlighted piece into a move.
 It EXTENDS JPanel (inheritance), so a BoardPanel IS a JPanel, and it OVERRIDES paintComponent.
 Swing only knows it has "a JPanel", but dynamic binding makes it run OUR paintComponent anyway
 (the real object decides, not the label).
 The board is a square ring of 28 spaces, 7 per side, with each player's start space on a corner.
*/
public class BoardPanel extends JPanel {

    // These constants are here to improve readability and give names to every size and distance
    // on the board, so no pixel numbers are hard-coded down in the methods.
    // how many track spaces go along one side of the square (28 spaces / 4 sides = 7)
    private static final int SPACES_PER_SIDE = TroubleGame.SPACES_BETWEEN_STARTS;

    // how many pixels apart the centers of two neighboring track spaces are
    private static final int SPACING = 50;

    // how wide an empty space's circle is
    private static final int SPACE_SIZE = 40;

    // how wide a piece is (a little smaller than a space so the space's outline still shows)
    private static final int PIECE_SIZE = 30;

    // the empty room left around the track so the home spots fit outside the corners
    private static final int MARGIN = 100;

    // how wide AND how tall the whole board is, built from the numbers above
    private static final int PANEL_SIZE = MARGIN * 2 + SPACING * SPACES_PER_SIDE;

    // how far the home spots sit outside their corner, and how far apart the home spots are
    private static final int HOME_OFFSET = 50;
    private static final int HOME_GAP = 32;

    // how far apart the finish spots are as they run diagonally toward the middle
    private static final int FINISH_GAP = 36;

    // how much smaller a home or finish spot is than a track space
    private static final int SPOT_SHRINK = 8;

    // how wide the white ring behind a piece that can move is
    private static final int HIGHLIGHT_SIZE = PIECE_SIZE + 10;

    // the brightest a color channel (red, green or blue) can be, which is pure white
    private static final int FULL_BRIGHTNESS = 255;

    // DARK MODE colors, kept as constants in ONE place so the whole look can be changed here.
    // They are public so TroubleGUI can use the same ones for the status line and the controls.
    // the dark charcoal behind everything, so it is easier on the eyes than plain white
    public static final Color BACKGROUND_COLOR = new Color(30, 32, 38);

    // the light gray used for outlines and for all the text
    public static final Color LINE_COLOR = new Color(200, 202, 210);

    // the white ring behind a piece that can move, so it stands out against the dark background
    private static final Color HIGHLIGHT_COLOR = Color.WHITE;

    // the outline around every piece so its edge stays crisp
    private static final Color PIECE_OUTLINE_COLOR = Color.BLACK;

    // the game this board shows. The board ONLY reads it and asks it to move pieces, every rule
    // stays inside the game
    private final TroubleGame game;

    // the status line at the top of the window, which gets updated after every move
    private final JLabel status;

    /*
     The BoardPanel constructor is here to remember the game and the status line, size the board,
     give it the dark background, and start listening for mouse clicks.
     parameters: 1 is the game to draw, 2 is the status line to update after a move
    */
    public BoardPanel(TroubleGame game, JLabel status) {
        // remembers the game so every method in here can see it
        this.game = game;

        // remembers the status line so handleClick can update it later
        this.status = status;

        // tells the window how big the board wants to be (frame.pack() uses this)
        setPreferredSize(new Dimension(PANEL_SIZE, PANEL_SIZE));

        // paints the dark mode background behind everything
        setBackground(BACKGROUND_COLOR);

        // MouseAdapter is an ABSTRACT class that implements the MouseListener interface with
        // empty methods, so we make a nameless (anonymous) subclass right here and override
        // ONLY mousePressed. Mouse pressed just means the beginning of when you press down. You
        // don't need to have let go by then, it's just going to initiate. Mouse clicked needs the
        // full cycle, and Java throws it out if the mouse moves even a little in between
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // hands where the mouse was pressed over to handleClick
                handleClick(e.getX(), e.getY());
            }
        });
    }

    /*
     The handleClick method is here to figure out if the click landed on a piece that can move,
     and if it did, ask the game to move it and redraw the board. Clicking anywhere else does
     nothing on purpose.
     parameters: 1 is the x of the click, 2 is the y of the click
    */
    private void handleClick(int clickX, int clickY) {
        // the piece that got clicked. It stays null until a movable piece is actually found
        Piece clicked = null;

        // This loop runs once for every piece the game says can move right now, so a piece that
        // can't move can never be picked
        for (Piece piece : movablePieces()) {
            // if the click is within the piece's radius (half its width) from its center, the
            // click landed inside that piece's circle
            if (distance(clickX, clickY, pieceX(piece), pieceY(piece)) <= PIECE_SIZE / 2) {
                clicked = piece;
            }
        }

        // ONLY when a movable piece was actually clicked does anything happen
        if (clicked != null) {
            // movePiece can throw an Exception, so it gets tried, and if it does throw, the
            // exception's message goes on the status line instead of crashing the program
            try {
                // asks the game to move it and puts the game's message on the status line
                status.setText(game.movePiece(clicked));
            } catch (Exception ex) {
                // the move threw, so its error message goes on the status line instead
                status.setText(ex.getMessage());
            }

            // asks Swing to redraw the board so the piece shows up in its new spot
            repaint();
        }
    }

    /*
     The paintComponent method is here to draw the whole board. We never call it ourselves,
     Swing calls it whenever the board needs drawing, and repaint() is how we ask Swing to do it.
     It OVERRIDES JPanel's version, which is why it has @Override.
     parameters: 1 is the Graphics object Swing hands us to draw with
    */
    @Override
    protected void paintComponent(Graphics g) {
        // lets JPanel do its own drawing first, which wipes the board clean with the background.
        // Without it, you'd see the new stuff overlaid on top of the old stuff and it would look
        // funky
        super.paintComponent(g);

        // draws the 28 spaces of the track
        drawTrack(g);

        // draws the empty home and finish spots for all 4 colors
        drawHomeAndFinishSpots(g);

        // draws the pieces LAST so they sit on top of the spots. Drawing them first would be like
        // putting stickers up and then putting the board over them, you'd never even see them
        drawPieces(g);
    }

    /*
     The drawTrack method is here to draw the 28 track spaces as outlined circles. Each player's
     start space (every 7th one) gets filled in with a light version of that player's color.
     parameters: 1 is the Graphics object to draw with
    */
    private void drawTrack(Graphics g) {
        // This loop runs once for every space on the track, spaceDex being the current space
        for (int spaceDex = 0; spaceDex < TroubleGame.TRACK_SPACES; spaceDex++) {
            // every 7th space (0, 7, 14, 21) is a start space, so it gets filled with its color.
            // spaceDex / SPACES_PER_SIDE says which corner it is, which is also which color
            if (spaceDex % SPACES_PER_SIDE == 0) {
                g.setColor(lighter(colorOf(TroubleGame.COLORS[spaceDex / SPACES_PER_SIDE])));
                fillCircle(g, spaceX(spaceDex), spaceY(spaceDex), SPACE_SIZE);
            }

            // every space gets the light gray outline
            g.setColor(LINE_COLOR);
            drawCircle(g, spaceX(spaceDex), spaceY(spaceDex), SPACE_SIZE);
        }
    }

    /*
     The drawHomeAndFinishSpots method is here to draw the 4 home spots (outlined) and the 4
     finish spots (filled in) for EVERY color, even ones nobody picked, so the board always
     looks complete.
     parameters: 1 is the Graphics object to draw with
    */
    private void drawHomeAndFinishSpots(Graphics g) {
        // This outer loop runs once for every color, colorDex being the current one
        for (int colorDex = 0; colorDex < TroubleGame.COLORS.length; colorDex++) {
            // switches to a light version of this color
            g.setColor(lighter(colorOf(TroubleGame.COLORS[colorDex])));

            // This inner loop runs once for every spot, since there are 4 home spots and 4
            // finish spots per color
            for (int spotDex = 0; spotDex < TroubleGame.FINISH_SPACES; spotDex++) {
                // home spots are just outlines
                drawCircle(g, homeX(colorDex, spotDex), homeY(colorDex, spotDex),
                        SPACE_SIZE - SPOT_SHRINK);

                // finish spots are filled in
                fillCircle(g, finishX(colorDex, spotDex), finishY(colorDex, spotDex),
                        SPACE_SIZE - SPOT_SHRINK);
            }
        }
    }

    /*
     The drawPieces method is here to draw every piece of every player wherever it is right now.
     Pieces that can move this turn get a white ring behind them so the player knows what to
     click.
     parameters: 1 is the Graphics object to draw with
    */
    private void drawPieces(Graphics g) {
        // asks the game once for the pieces that can move, instead of asking for every piece
        ArrayList<Piece> movable = movablePieces();

        // This outer loop runs once for every player in the game
        for (Player player : game.getPlayers()) {
            // This inner loop runs once for every one of that player's 4 pieces
            for (Piece piece : player.getPieces()) {
                // if this piece can move, a bigger white circle gets drawn FIRST. The white is a
                // full circle underneath and the smaller piece goes on top, so it looks like a
                // border, but it's actually just the white peeking out from underneath
                if (movable.contains(piece)) {
                    g.setColor(HIGHLIGHT_COLOR);
                    fillCircle(g, pieceX(piece), pieceY(piece), HIGHLIGHT_SIZE);
                }

                // fills in the piece with its player's color
                g.setColor(colorOf(piece.getColor()));
                fillCircle(g, pieceX(piece), pieceY(piece), PIECE_SIZE);

                // outlines the piece so its edge stays crisp
                g.setColor(PIECE_OUTLINE_COLOR);
                drawCircle(g, pieceX(piece), pieceY(piece), PIECE_SIZE);
            }
        }
    }

    /*
     The pieceX method is here to find the x (left to right) of where a piece should be drawn.
     A piece can be in one of three places, so this checks which one first: its home spot, a
     track space, or one of its finish spots.
     parameters: 1 is the piece to find
     returns the x back to whoever asked
    */
    private int pieceX(Piece piece) {
        // which corner (0 to 3) the piece's player owns
        int colorDex = playerIndex(piece);

        // the x that gets returned
        int x;

        // if the piece is still at home, it goes in the home spot that matches its number
        // (pieces are numbered 1 to 4, spots 0 to 3, so the 1 gets taken off)
        if (piece.isAtHome()) {
            x = homeX(colorDex, piece.getNumber() - 1);
        // else if it is out on the track, the game says which of the 28 spaces it is on
        } else if (piece.isOnTrack()) {
            x = spaceX(game.trackSpaceOf(piece));
        // else it made it to the finish lane. Its progress is 28 to 31 there, so taking off the
        // 28 track spaces leaves which finish spot (0 to 3) it is on
        } else {
            x = finishX(colorDex, piece.getProgress() - TroubleGame.TRACK_SPACES);
        }

        // returns the x back to whoever asked
        return x;
    }

    /*
     The pieceY method is here to do the exact same thing as pieceX, but for the y (top to
     bottom).
     parameters: 1 is the piece to find
     returns the y back to whoever asked
    */
    private int pieceY(Piece piece) {
        // which corner (0 to 3) the piece's player owns
        int colorDex = playerIndex(piece);

        // the y that gets returned
        int y;

        // if the piece is still at home, it goes in the home spot that matches its number
        if (piece.isAtHome()) {
            y = homeY(colorDex, piece.getNumber() - 1);
        // else if it is out on the track, the game says which space it is on
        } else if (piece.isOnTrack()) {
            y = spaceY(game.trackSpaceOf(piece));
        // else it is on one of its finish spots
        } else {
            y = finishY(colorDex, piece.getProgress() - TroubleGame.TRACK_SPACES);
        }

        // returns the y back to whoever asked
        return y;
    }

    /*
     The spaceX method is here to find the x of a track space. The track goes clockwise around a
     square starting at the top-left corner: side 0 is the top (left to right), side 1 is the
     right (top to bottom), side 2 is the bottom (right to left) and side 3 is the left (bottom
     to top).
     Complex code: spaceDex / SPACES_PER_SIDE (integer division) says which side the space is on,
     and spaceDex % SPACES_PER_SIDE (the remainder) says how many steps along that side it is.
     The sides and steps start counting at 0, so side 1 is actually the second side (zero is
     really number one).
     Example: space 9 is on side 1 (the right side), 2 steps down from its top corner.
     parameters: 1 is which space (0 to 27)
     returns the x back to whoever asked
    */
    private int spaceX(int spaceDex) {
        // which side of the square the space is on
        int side = spaceDex / SPACES_PER_SIDE;

        // how many steps along that side the space is
        int step = spaceDex % SPACES_PER_SIDE;

        // starts on the left edge, which is already right for side 3
        int x = MARGIN;

        // the top side moves right one step at a time
        if (side == 0) {
            x = MARGIN + step * SPACING;
        // the right side stays all the way on the right
        } else if (side == 1) {
            x = MARGIN + SPACES_PER_SIDE * SPACING;
        // the bottom side moves back LEFT one step at a time
        } else if (side == 2) {
            x = MARGIN + (SPACES_PER_SIDE - step) * SPACING;
        }

        // returns the x back to whoever asked
        return x;
    }

    /*
     The spaceY method is here to find the y of a track space, using the same sides and steps as
     spaceX.
     parameters: 1 is which space (0 to 27)
     returns the y back to whoever asked
    */
    private int spaceY(int spaceDex) {
        // which side of the square the space is on
        int side = spaceDex / SPACES_PER_SIDE;

        // how many steps along that side the space is
        int step = spaceDex % SPACES_PER_SIDE;

        // starts on the top edge, which is already right for side 0
        int y = MARGIN;

        // the right side moves down one step at a time
        if (side == 1) {
            y = MARGIN + step * SPACING;
        // the bottom side stays all the way at the bottom
        } else if (side == 2) {
            y = MARGIN + SPACES_PER_SIDE * SPACING;
        // the left side moves back UP one step at a time
        } else if (side == 3) {
            y = MARGIN + (SPACES_PER_SIDE - step) * SPACING;
        }

        // returns the y back to whoever asked
        return y;
    }

    /*
     The homeX method is here to find the x of a home spot. The 4 home spots sit in a 2 by 2
     group just outside a player's start corner.
     Complex code: spotDex % 2 is 0 or 1, which picks the column of the 2 by 2 group.
     parameters: 1 is which corner (0 to 3), 2 is which home spot (0 to 3)
     returns the x back to whoever asked
    */
    private int homeX(int colorDex, int spotDex) {
        // the x of this player's start corner
        int cornerX = spaceX(colorDex * SPACES_PER_SIDE);

        // moves outward from the corner, one HOME_GAP further for the second column
        return cornerX + outwardX(colorDex) * (HOME_OFFSET + (spotDex % 2) * HOME_GAP);
    }

    /*
     The homeY method is here to find the y of a home spot, same idea as homeX.
     Complex code: spotDex / 2 is 0 or 1 (integer division), which picks the row of the group.
     parameters: 1 is which corner (0 to 3), 2 is which home spot (0 to 3)
     returns the y back to whoever asked
    */
    private int homeY(int colorDex, int spotDex) {
        // the y of this player's start corner
        int cornerY = spaceY(colorDex * SPACES_PER_SIDE);

        // moves outward from the corner, one HOME_GAP further for the second row
        return cornerY + outwardY(colorDex) * (HOME_OFFSET + (spotDex / 2) * HOME_GAP);
    }

    /*
     The finishX method is here to find the x of a finish spot. The 4 finish spots run in a
     diagonal line from the start corner toward the middle of the board.
     parameters: 1 is which corner (0 to 3), 2 is which finish spot (0 to 3)
     returns the x back to whoever asked
    */
    private int finishX(int colorDex, int spotDex) {
        // the x of this player's start corner
        int cornerX = spaceX(colorDex * SPACES_PER_SIDE);

        // the minus flips "outward" into "inward", and each spot goes one FINISH_GAP further in
        return cornerX - outwardX(colorDex) * (spotDex + 1) * FINISH_GAP;
    }

    /*
     The finishY method is here to find the y of a finish spot, same idea as finishX.
     parameters: 1 is which corner (0 to 3), 2 is which finish spot (0 to 3)
     returns the y back to whoever asked
    */
    private int finishY(int colorDex, int spotDex) {
        // the y of this player's start corner
        int cornerY = spaceY(colorDex * SPACES_PER_SIDE);

        // the minus flips "outward" into "inward", and each spot goes one FINISH_GAP further in
        return cornerY - outwardY(colorDex) * (spotDex + 1) * FINISH_GAP;
    }

    /*
     The outwardX method is here to say which way is "away from the middle" left to right for a
     corner: -1 means left and +1 means right. Home spots move this way and finish spots move
     the opposite way.
     parameters: 1 is which corner (0 to 3)
     returns the direction back to whoever asked
    */
    private int outwardX(int colorDex) {
        // assumes the corner is on the right half until proven otherwise
        int direction = 1;

        // if the corner is on the left half of the board, outward means left instead
        if (spaceX(colorDex * SPACES_PER_SIDE) < PANEL_SIZE / 2) {
            direction = -1;
        }

        // returns the direction back to whoever asked
        return direction;
    }

    /*
     The outwardY method is here to do the same as outwardX but top to bottom: -1 means up and
     +1 means down.
     parameters: 1 is which corner (0 to 3)
     returns the direction back to whoever asked
    */
    private int outwardY(int colorDex) {
        // assumes the corner is on the bottom half until proven otherwise
        int direction = 1;

        // if the corner is on the top half of the board, outward means up instead
        if (spaceY(colorDex * SPACES_PER_SIDE) < PANEL_SIZE / 2) {
            direction = -1;
        }

        // returns the direction back to whoever asked
        return direction;
    }

    /*
     The playerIndex method is here to find which corner (0 to 3) a piece belongs to by matching
     its color to the game's color list. It goes by color and NOT by turn order, so a 2 player
     game of Red and Yellow still puts Yellow in Yellow's corner.
     parameters: 1 is the piece
     returns the corner number back to whoever asked
    */
    private int playerIndex(Piece piece) {
        // the corner number that gets returned
        int index = 0;

        // This loop runs once for every color in the game's list, colorDex being the current one.
        // It runs all the way through (no break), and only the matching color changes index
        for (int colorDex = 0; colorDex < TroubleGame.COLORS.length; colorDex++) {
            // if this is the piece's color, its spot in the list is the corner number
            if (TroubleGame.COLORS[colorDex].equals(piece.getColor())) {
                index = colorDex;
            }
        }

        // returns the corner number back to whoever asked
        return index;
    }

    /*
     The colorOf method is here to turn a color NAME from the game (a String) into an actual
     screen color. Yellow is drawn as orange and green a little darker, since plain yellow and
     plain green are hard to see.
     parameters: 1 is the color name
     returns the screen color back to whoever asked
    */
    private Color colorOf(String name) {
        // starts as green, since green is the only color left if none of the checks below match
        Color color = Color.GREEN.darker();

        // if the name is Red, it is drawn red
        if (name.equals("Red")) {
            color = Color.RED;
        // else if the name is Blue, it is drawn blue
        } else if (name.equals("Blue")) {
            color = Color.BLUE;
        // else if the name is Yellow, it is drawn orange so it actually shows up
        } else if (name.equals("Yellow")) {
            color = Color.ORANGE;
        }

        // returns the screen color back to whoever asked
        return color;
    }

    /*
     The lighter method is here to make a pale version of a color for the empty spots.
     Complex code: every color is made of red, green and blue, each from 0 to 255. Each one gets
     mixed 1 part the color to 2 parts white (255), then divided by 3 to average them out.
     Example: pure red (255, 0, 0) becomes (255, 170, 170), which is a light pink.
     parameters: 1 is the color to lighten
     returns the pale color back to whoever asked
    */
    private Color lighter(Color c) {
        // the lightened red part of the color
        int red = (c.getRed() + 2 * FULL_BRIGHTNESS) / 3;

        // the lightened green part of the color
        int green = (c.getGreen() + 2 * FULL_BRIGHTNESS) / 3;

        // the lightened blue part of the color
        int blue = (c.getBlue() + 2 * FULL_BRIGHTNESS) / 3;

        // returns the freshly mixed pale color back to whoever asked
        return new Color(red, green, blue);
    }

    /*
     The drawCircle method is here to draw an outlined circle around a CENTER point. Swing's
     drawOval wants the top-left corner of the box around the circle instead, so half the size
     gets taken off of both the x and the y.
     parameters: 1 is the Graphics object, 2 is the center x, 3 is the center y, 4 is the width
    */
    private void drawCircle(Graphics g, int centerX, int centerY, int size) {
        // draws the outline starting from the top-left corner of the circle's box
        g.drawOval(centerX - size / 2, centerY - size / 2, size, size);
    }

    /*
     The fillCircle method is here to do the same as drawCircle, but filled in instead of just
     the outline.
     parameters: 1 is the Graphics object, 2 is the center x, 3 is the center y, 4 is the width
    */
    private void fillCircle(Graphics g, int centerX, int centerY, int size) {
        // fills the circle starting from the top-left corner of the circle's box
        g.fillOval(centerX - size / 2, centerY - size / 2, size, size);
    }

    /*
     The movablePieces method is here to ask the game which pieces can move right now. The
     game's getMovablePieces can throw an Exception, so this tries it, and if it ever does throw,
     an empty list comes back instead so the board can still be drawn.
     returns the list of movable pieces back to whoever asked
    */
    private ArrayList<Piece> movablePieces() {
        // starts out empty in case the game throws
        ArrayList<Piece> movable = new ArrayList<Piece>();

        // asks the game for the pieces that can move
        try {
            movable = game.getMovablePieces();
        } catch (Exception ex) {
            // the game threw, so a brand new empty list gets made, which means no pieces get
            // highlighted and nothing can be clicked
            movable = new ArrayList<Piece>();
        }

        // returns the list back to whoever asked
        return movable;
    }

    /*
     The distance method is here to find the straight-line distance between two points, which
     is how handleClick knows if a click landed inside a piece.
     Complex code: this is the Pythagorean theorem (a squared + b squared = c squared), where a
     is how far apart the x's are and b is how far apart the y's are.
     parameters: 1 and 2 are the first point's x and y, 3 and 4 are the second point's x and y
     returns the distance back to handleClick
    */
    private double distance(int x1, int y1, int x2, int y2) {
        // squares both differences, adds them, then takes the square root
        return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
    }
}
