package cell;

import piece.Piece;

public class PlayTrackCell extends Cell {
    protected int trackIndex; //where the cell is on the track

    //Constructor to create a cell on the play track given coordinates and
    //index on the track
    public PlayTrackCell(int trackIndex){
        this.trackIndex = trackIndex;

    }

    // Getter method to return index on the track
    public int getTrackIndex(){
        return trackIndex;
    }

    //Checks if there is piece on cell, if yes, compares color
    //Pieces can land on empty cells, and they can bump pieces of other colors off
    //They can't move pieces of their own color
    @Override
    public boolean canLandHere(Piece piece){
        return !(!this.isEmpty() && piece.getColor().equals(this.getOccupant().getColor()));
    }
}