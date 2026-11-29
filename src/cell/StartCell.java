package cell;

import piece.Piece;

public class StartCell extends PlayTrackCell {
    private String color; //color of the cell

    //Constructor to create a start cell given coordinates, color, and index on the track
    public StartCell( String color, int trackIndex){
        super(trackIndex);
        this.color = color;
    }

    // Getter method to return color attribute
    public String getColor(){
        return color;
    }

    // Method that checks if a cell is the start cell for a piece
    // Colors of pieces must match the colors of their start cells
    public boolean isStartFor(Piece piece){
        return piece.getColor().equals(this.color);

    }
}