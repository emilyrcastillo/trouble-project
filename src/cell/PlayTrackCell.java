package cell;

import piece.Piece;

public class PlayTrackCell extends Cell {

    //Checks if there is piece on cell, if yes, compares color
    //Pieces can land on empty cells, and they can bump pieces of other colors off
    //They can't move pieces of their own color
    @Override
    public boolean canLandHere(Piece piece){
        return !(!this.isEmpty() && piece.getColor().equals(this.getOccupant().getColor()));
    }
}