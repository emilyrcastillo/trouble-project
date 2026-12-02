package game;

import cell.StartCell;
import player.Player;
import cell.PlayTrackCell;
import cell.FinishCell;
import java.util.ArrayList;
import piece.Piece;
import cell.Cell;

// This is a class that allows the user to create an instance of a game of trouble.
public class TroubleGame {

    // Initializing constants
    public static final int TRACK_SPACES = 28;
    public static final int FINISH_SPACES = 4;
    public static final int SPACES_BETWEEN_STARTS = 7;
    public static final String[] COLORS = {"Red", "Blue", "Yellow", "Green"};

    private ArrayList<Player> players; // A list of players in game
    private int playerIndex; // Index of the current player in players
    private int currentRoll; // Value of the most recent dice roll
    private boolean hasRolled; // Flag to tell you if the die has been rolled this turn

    private PlayTrackCell[] playTrack; // The track pieces move on/around
    private FinishCell[][] finishSpaces; // All the finish cells for each player

    // Method that takes a color and returns the start index of player/pieces with that color
    private int findStartIndex(String color) {
        int indexValue = 0; // Initializes the index value of the color
        // Loops through colors array to find index of provided color
        for (int i = 0; i < COLORS.length; i++) {
            if (color.equals(COLORS[i])) {
                indexValue = i;
            }
        }
        // Players start cells are 7 spaces apart
        return indexValue * SPACES_BETWEEN_STARTS;
    }

    // This method returns the cell a piece would be at after a certain amount of progress
    private Cell cellAtProgress(Piece piece, int progress) {
        Cell destination = null; //Initializes the destination cell to null
        // If the piece would be on the track
        if (progress >= 0 && progress < TRACK_SPACES){
            // Find where the piece would start then add its progress wrapped around track spaces
            destination = playTrack[(findStartIndex(piece.getColor()) + progress) % TRACK_SPACES];
            // If the piece would be on a finish cell
        } else if (progress >= TRACK_SPACES && progress < TRACK_SPACES + FINISH_SPACES){
            // The piece would land in the finish cell array for its color
            // in the cell determined by its progress
            destination = finishSpaces[findStartIndex(piece.getColor()) / SPACES_BETWEEN_STARTS][progress - TRACK_SPACES];
        }
        return destination;
    }

    // Constructor for creating a game of trouble
    public TroubleGame(String[] playerColors) throws Exception {
        // There must be 2-4 players
        if (playerColors.length > 4 || playerColors.length < 2) {
            // Throws exception if out of range
            throw new Exception("Number of players not in valid range.");
        }
        // Initializes a new array list of players
        players  = new ArrayList<Player>();
        // Initializes flag that tells you if a color is present
        boolean colorPresent;
        // Ensures that all the colors passed in to the constructor are valid colors
        for (String color1 : playerColors) {
            colorPresent = false;
            // Checks if a passed color is in the COLORS array
            for (String color2 : COLORS) {
                if (color1.equals(color2)) {
                    colorPresent = true;
                }
            }
            // If the color is invalid, throw an exception
            if (!colorPresent) {
                throw new Exception("Color not found. Color must be Red, Blue, Yellow, or Green.");
            }
        }
        // Checking for duplicate colors
        for (int i = 0; i < playerColors.length - 1; i++) {
            for (int j = i + 1; j < playerColors.length; j++) {
                // If the current color is already in the player colors array
                // (there is a duplicate), throw an exception
                if (playerColors[i].equals(playerColors[j])) {
                    throw new Exception("Duplicate color found.");
                }

            }
        }
        // Populates the players array list
        for (int i = 0; i < playerColors.length; i++) {
            // Create a new player with the current color in player colors array
            // and add to players
            players.add(new Player("Player " + (i + 1), playerColors[i], findStartIndex(playerColors[i])));
        }
        // Initializes the play track as an array with size trackspaces (28)
        playTrack = new PlayTrackCell[TRACK_SPACES];
        // Initializes index for the start cell
        int startCellIndex;

        // Creates the start cells for each color in corners of track
        for (int i = 0; i < COLORS.length; i++) {
            startCellIndex = i * SPACES_BETWEEN_STARTS;
            playTrack[startCellIndex] = new StartCell(COLORS[i]);
        }
        // Creates a play track cell for all non start cells in the track
        for (int i = 0; i < playTrack.length; i++){
            if (playTrack[i] == null){
                playTrack[i] = new PlayTrackCell();
            }
        }

        // Initializes an array of finish cells for each color
        finishSpaces = new FinishCell[COLORS.length][FINISH_SPACES];
        for (int i = 0; i < COLORS.length; i++){
            // Creates an array of finish cells of the same color for each color
            for (int j = 0; j < FINISH_SPACES; j++){
                finishSpaces[i][j] = new FinishCell(COLORS[i], j);
            }
        }
        playerIndex = 0; // Player 0 goes first
        hasRolled = false; // Die has not been rolled yet
    }

    // Method that returns a space a piece is on
    public int trackSpaceOf(Piece piece) {
        int trackSpace = -1; // Space defaults to -1, meaning either home or finish cell
        //makes sure the piece is on the play track, then calculates the space on the track
        if (piece.isOnTrack()) {
            // Find where the piece starts, add its progress, and wrap that around TRACK_SPACES
            trackSpace = ((findStartIndex(piece.getColor()) + piece.getProgress()) % TRACK_SPACES);
        }
        return trackSpace;
    }

    // Returns the cell that a piece would land on given a roll
    private Cell findDestination(Piece piece, int roll) {
        Cell destination = null;
        // If the piece is at home, it must roll a 6 to move to the start cell
        if (piece.isAtHome()) {
            if (roll == 6) {
                destination = cellAtProgress(piece, 0);
            }
            // If the piece is on the track or finish cells,  add the roll to its current progress
        } else {
            destination = cellAtProgress(piece, piece.getProgress() + roll);
        }
        return destination;

    }

    // Returns the cell a piece is currently on
    private Cell currentCell(Piece piece) {
        return cellAtProgress(piece, piece.getProgress());
    }

    // Method to move turn from one player to next
    private void nextTurn() {
        playerIndex = (playerIndex + 1) % players.size(); // Move index to next player
        hasRolled = false; // Reset hasRolled flag for new player
    }

    // Method that returns an array list of pieces that can be moved
    public ArrayList<Piece> getMovablePieces() throws Exception {
        ArrayList<Piece> movablePieces = new ArrayList<Piece>();
        // Pieces can only be moved if the player has already rolled the die
        if (hasRolled) {
            // Find pieces that can be moved given current roll
            ArrayList<Piece> pieces = getCurrentPlayer().getMovablePieces(currentRoll);
            Cell currentDestination;
            // Check all pieces to see if their destination, given the roll, would be valid
            for (int i = 0; i < pieces.size(); i++) {
                currentDestination = findDestination(pieces.get(i), currentRoll);
                if (currentDestination != null && currentDestination.canLandHere(pieces.get(i))) {
                    movablePieces.add(pieces.get(i));
                }
            }
        }
        return movablePieces;
    }

    // dev mode: uses a chosen value as the roll
    public String roll(int dieValue) throws Exception {
        String message;
        // If the game is over, save winner in message
        if (isGameOver()){
            message = "The game is over. " + getWinner() + " won.";
        }
        // If a player has already rolled, save a message telling them to choose a piece
        else if (hasRolled) {
            message = getCurrentPlayer() + " already rolled a " + currentRoll + ". Choose a piece to move.";
            // Die value must be in range 1-6
        } else if (dieValue > 6 || dieValue < 1) {
            message = ("Die value must be 1-6 (got " + dieValue + ")." );

        // Provided die value is new current roll
        } else {
            currentRoll = dieValue;
            hasRolled = true;
            // If player can't move any pieces, check if they rolled a 6
            if (getMovablePieces().isEmpty()) {
                Player rollingPlayer = getCurrentPlayer();
                // If player rolls a 6, then it is their turn again
                if (currentRoll == 6){
                    hasRolled = false;
                    message  = rollingPlayer + " rolled " + currentRoll + ". They have no legal moves but it is their turn to roll again.";
                    // If the player did not roll a 6, it is the next players turn
                } else {
                    nextTurn();
                    message = rollingPlayer + " rolled " + currentRoll + ", no moves. " + getCurrentPlayer() + "'s turn.";
                }
                // If the player has movable pieces, prompt them to choose which to move
            } else {
                message = getCurrentPlayer() + " rolled " + currentRoll + ". Choose a piece.";
            }
        }
        return message;
    }

    // Method that rolls the die, for a random number between 1-6, and returns a message
    public String roll() throws Exception {
        return roll(getCurrentPlayer().rollDie());
    }

    // Method that moves the piece and returns a message
    public String movePiece(Piece piece) throws Exception {
        String message;
        // If the game is over, save winner in message
        if (isGameOver()) {
            message = "The game is over. " + getWinner() + " won.";
            // If the die has not been rolled, save a message prompting the player to roll
        } else if (!hasRolled) {
            message = getCurrentPlayer() + " needs to roll first.";


            // Only the current players pieces can be moved, if the user
            // attempts to move another players piece, return a message
            // telling them whose turn it is
        }else if (!piece.getColor().equals(getCurrentPlayer().getColor())){
            message = "That's " + piece + ". It's " + getCurrentPlayer() + "'s turn.";


            // If the user attempts to move an unmovable piece, prompt
            // them to choose another
        } else if (!getMovablePieces().contains(piece)){
            message = piece + " can't move " + currentRoll + " spaces. Choose another piece.";
        }

        // The piece is being moved as expected
        else {
            Cell startingCell = currentCell(piece);

            Cell destinationCell = findDestination(piece, currentRoll);

            // Remove piece from their starting cell
            if (!(startingCell == null)) {
                startingCell.removePiece();
            }
            // Move piece based on roll
            piece.move(currentRoll);
            // Store bumped piece from destination cell
            Piece bumped = destinationCell.landOn(piece);
            // If the player wins, identify them as the winner and return
            // an appropriate message
            if (getCurrentPlayer().hasWon()) {
                Player winner = getCurrentPlayer();
                message = "Congratulations! " + winner + " won.";

                // If the player rolls 6, then it is their turn again
            } else if (currentRoll == 6) {
                hasRolled = false;
                Player movingPlayer = getCurrentPlayer();
                // If the moving piece bumps a piece, send the bumped piece home
                if (!(bumped == null)) {
                    bumped.sendHome();
                    message = movingPlayer + " moved " + piece + " and bumped " + bumped + ". " + movingPlayer + " has rolled " + currentRoll + ". " + movingPlayer + "'s turn again.";

                    // If no piece is bumped, just move the provided piece
                } else {
                    message = movingPlayer + " moved " + piece + ". " + movingPlayer + " has rolled " + currentRoll + ". " + movingPlayer + "'s turn again.";
                }

                // If the player did not roll a 6, it becomes the next players turn
            } else {
                Player movingPlayer = getCurrentPlayer();
                nextTurn();
                //If the moving piece bumped a piece, send the bumped piece home
                if (!(bumped == null)) {
                    bumped.sendHome();
                    message = movingPlayer + " moved " + piece + " and bumped " + bumped + ". " + getCurrentPlayer() + "'s turn.";

                    // If no piece was bumped, just move the provided piece
                } else {
                    message = movingPlayer + " moved " + piece + ". " + getCurrentPlayer() + "'s turn.";
                }
            }

        }
        return message;
    }

    // Method to get array of players in game
    public Player[] getPlayers() {
        return players.toArray(new Player[0]);
    }

    // Method to get player whose turn it is
    public Player getCurrentPlayer() {
        return players.get(playerIndex);
    }

    // Method to see if game is over
    public boolean isGameOver() {
        boolean gameIsOver = false;
        // Check each player to see if they have won
        for (int i = 0; i < players.size(); i++) {
            // If anyone has won, the game is over
            if (players.get(i).hasWon()) {
                gameIsOver = true;
            }
        }
        return gameIsOver;
    }

    // Method to get value of current dice roll
    public int getCurrentRoll() {
        return currentRoll;
    }

    // Method to get winner
    public Player getWinner() {
        Player winner = null;
        // Going to check every player in the list to see if they have won
        for (int i = 0; i < players.size(); i++) {
            // If player has won, save player as winner
            if (players.get(i).hasWon()) {
                winner = players.get(i);
            }
        }
        return winner;
    }

}
