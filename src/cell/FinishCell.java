package cell;
import piece.Piece;

public class FinishCell extends Cell {
    private String color; //color of the cell
    private int finishIndex; // first, second, third, or fourth finish cell

    //Constructor for creating a finish cell, requires coordinates, color, and finishIndex
    public FinishCell(String color, int finishIndex){
        this.color = color;
        this.finishIndex = finishIndex;
    }

    // Getter method to return color attribute
    public String getColor(){
        return color;
    }

    // Getter method to return finishIndex attribute
    public int getFinishIndex(){
        return finishIndex;
    }

    // Method returns true only for its own color,& only if the space is empty.
    //Pieces can only land on an empty finish cell of their own color.
    @Override
    public boolean canLandHere(Piece piece){
        // Comparing color of finish cell and piece
        // Checking if space is empty
        return (this.color.equals(piece.getColor())) && (this.isEmpty());
    }
}
