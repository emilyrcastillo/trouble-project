package cell;

import piece.Piece;

public class HomeCell extends Cell {
    private String color; //color of the cell

    //Constructor for creating home cells given coordinates and color
    public HomeCell(String color){
        this.color = color;
    }

    // Getter method for color
    public String getColor(){
        return color;
    }

    // Method that returns false because pieces can never be manually placed
    // on home cells, only returned by being sent to home
    @Override
    public boolean canLandHere(Piece piece){
        return false;
    }
}