package game;

import cell.StartCell;
import player.Player;
import cell.PlayTrackCell;
import cell.FinishCell;
import java.util.ArrayList;
import piece.Piece;
import cell.Cell;

public class TroubleGame {
    public static final int TRACK_SPACES = 28;
    public static final int FINISH_SPACES = 4;
    public static final int SPACES_BETWEEN_STARTS = 7;
    public static final String[] COLORS = {"Red", "Blue", "Yellow", "Green"};

    private ArrayList<Player> players;
    private int playerIndex;
    private int currentRoll;
    private boolean hasRolled;

    private PlayTrackCell[] playTrack;
    private FinishCell[][] finishSpaces;

    private int findStartIndex(String color) {
        int indexValue = 0;
        for (int i = 0; i < COLORS.length; i++) {
            if (color.equals(COLORS[i])) {
                indexValue = i;
            }
        }
        return indexValue * SPACES_BETWEEN_STARTS;
    }

    private Cell cellAtProgress(Piece piece, int progress) {
        Cell destination = null;
        if (progress >= 0 && progress <= 27){
            destination = playTrack[(findStartIndex(piece.getColor()) + progress) % TRACK_SPACES];
        } else if (progress >=28 && progress <= 31){
            destination = finishSpaces[findStartIndex(piece.getColor()) / SPACES_BETWEEN_STARTS][progress - TRACK_SPACES];
        }
        return destination;
    }

    public TroubleGame(String[] playerColors) throws Exception {
        if (playerColors.length > 4 || playerColors.length < 2) {
            throw new Exception("Number of players not in valid range.");
        }
        players  = new ArrayList<Player>();
        boolean colorPresent;
        for (String color1 : playerColors) {
            colorPresent = false;
            for (String color2 : COLORS) {
                if (color1.equals(color2)) {
                    colorPresent = true;
                }
            }
            if (!colorPresent) {
                throw new Exception("Color not found. Color must be Red, Blue, Green, or Yellow.");
            }
        }
        boolean duplicateFound;
        for (int i = 0; i < playerColors.length - 1; i++) {
            for (int j = i + 1; j < playerColors.length; j++) {
                if (playerColors[i].equals(playerColors[j])) {
                    throw new Exception("Duplicate color found.");
                }

            }
        }
        for (int i = 0; i < playerColors.length; i++) {
            players.add(new Player("Player " + (i + 1), playerColors[i], findStartIndex(playerColors[i])));
        }
        playTrack = new PlayTrackCell[TRACK_SPACES];
        int startCellIndex;

        for (int i = 0; i < COLORS.length; i++) {
            startCellIndex = i * SPACES_BETWEEN_STARTS;
            playTrack[startCellIndex] = new StartCell(COLORS[i]);
        }
        for (int i = 0; i < playTrack.length; i++){
            if (playTrack[i] == null){
                playTrack[i] = new PlayTrackCell();
            }
        }
        finishSpaces = new FinishCell[COLORS.length][FINISH_SPACES];
        for (int i = 0; i < COLORS.length; i++){
            for (int j = 0; j < FINISH_SPACES; j++){
                finishSpaces[i][j] = new FinishCell(COLORS[i], j);
            }
        }
        playerIndex = 0;
        hasRolled = false;
    }

    private Player findOwner(Piece piece) {
        Player owner = null;
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getColor().equals(piece.getColor())) {
                owner = players.get(i);
            }
        }
        return owner;
    }

    public int trackSpaceOf(Piece piece) {
        int trackSpace = -1;
        if (piece.isOnTrack()) {
            trackSpace = ((findStartIndex(piece.getColor()) + piece.getProgress()) % TRACK_SPACES);
        }
        return trackSpace;
    }

    private Cell findDestination(Piece piece, int roll) throws Exception {
        Cell destination = null;
        if (piece.isAtHome()) {
            if (roll == 6) {
                destination = cellAtProgress(piece, 0);
            }
        } else {
            destination = cellAtProgress(piece, piece.getProgress() + roll);
//            if (piece.getProgress() + roll < TRACK_SPACES) {
//                int wrappedIndex = (findStartIndex(piece.getColor()) + roll + piece.getProgress()) % TRACK_SPACES;
//                destination = playTrack[wrappedIndex];
//            } else {
//                int destinationArrayIndex = 0;
//                for (int i = 0; i < finishSpaces.length; i++) {
//                    if ((finishSpaces[i][0]).getColor().equals(piece.getColor())) {
//                        destinationArrayIndex = i;
//                    }
//
//                }
//                int movement = (piece.getProgress() + roll) - TRACK_SPACES;
//                if (movement > COLORS.length) {
//                    throw new Exception("Pieces can not roll beyond finish cells.");
//
//                }
//                destination = finishSpaces[destinationArrayIndex][movement];
//            }
        }
        return destination;

    }

    private Cell currentCell(Piece piece) {
        return cellAtProgress(piece, piece.getProgress());
    }

    private void nextTurn() {
        playerIndex = (playerIndex + 1) % players.size();
        hasRolled = false;
    }

    public ArrayList<Piece> getMovablePieces() throws Exception {
        ArrayList<Piece> movablePieces = new ArrayList<Piece>();
        if (hasRolled) {
            ArrayList<Piece> pieces = getCurrentPlayer().getMovablePieces(currentRoll);
            Cell currentDestination;
            for (int i = 0; i < pieces.size(); i++) {
                currentDestination = findDestination(pieces.get(i), currentRoll);
                if (currentDestination != null && currentDestination.canLandHere(pieces.get(i))) {
                    movablePieces.add(pieces.get(i));
                }
            }
        }
        return movablePieces;
    }

    public String roll(int dieValue) throws Exception {
        String message;
        if (hasRolled) {
            message = ("Already rolled, choose a piece.");
        } else if (dieValue > 6 || dieValue < 1) {
            message = ("Die value out of range.");

        } else {
            currentRoll = dieValue;
            hasRolled = true;

            if (getMovablePieces().isEmpty()) {
                if (dieValue == 6){
                    hasRolled = false;
                } else {
                    nextTurn();
                }
                message = getCurrentPlayer() + " rolled " + dieValue + ", no moves. " + players.get((playerIndex + 1) % players.size()) + "'s turn.";
            } else {
                message = getCurrentPlayer() + " rolled " + dieValue + ". Choose a piece.";
            }
        }
        return message;
    }

    public String roll() throws Exception {
        return roll(getCurrentPlayer().rollDie());
    }

    public String movePiece(Piece piece) throws Exception {
        String message;
        if (!hasRolled) {
            message = "The player hasn't rolled.";
        } else if (!getMovablePieces().contains(piece)) {
            message = "The piece can't be moved.";
        } else if (isGameOver()){
            message = "The game is over.";
        }
        else {
            Cell currentCell = currentCell(piece);

            Cell destinationCell = findDestination(piece, currentRoll);

            if (!piece.isAtHome()) {
                currentCell.removePiece();
            }
            piece.move(currentRoll);
            Piece bumped = destinationCell.landOn(piece);
            if (!(bumped == null)) {
                bumped.sendHome();
                message = getCurrentPlayer() + " moved " + piece + " and bumped " + bumped + ". " + players.get((playerIndex + 1) % players.size()) + "'s turn.";
            } else {
                message = getCurrentPlayer() + " moved " + piece + ". " + players.get((playerIndex + 1) % players.size());
            }

            if (getCurrentPlayer().hasWon()) {
                Player winner = getCurrentPlayer();
                message = "Congratulations! You won.";
            } else if (currentRoll == 6) {
                hasRolled = false;
            } else {
                nextTurn();
            }
        }
        return message;
    }

    public Player[] getPlayers() {
        return players.toArray(new Player[0]);
    }

    public Player getCurrentPlayer() {
        return players.get(playerIndex);
    }

    public boolean isGameOver() {
        boolean gameIsOver = false;
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).hasWon()) {
                gameIsOver = true;
            }
        }
        return gameIsOver;
    }

    public int getCurrentRoll() {
        return currentRoll;
    }

    public Player getWinner() {
        Player winner = null;
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).hasWon()) {
                winner = players.get(i);
            }
        }
        return winner;
    }

}
