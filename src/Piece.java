public class Piece {
    private String color; // "W" or "B"
    private int pieceNumber;
    private Cell currentCell;

    public Piece(String color, int number) {
        this.color = color;
        this.pieceNumber = number;
    }

    public String getColor() { return color; }
    public int getPieceNumber() { return pieceNumber; }
    public Cell getCurrentCell() { return currentCell; }

    public void setCurrentCell(Cell cell) {
        if (this.currentCell != null) this.currentCell.removePiece();
        this.currentCell = cell;
        if (cell != null) cell.setPiece(this);
    }

    public void setCurrentCellWithoutUpdatingCell(Cell cell) { this.currentCell = cell; }

    @Override
    public String toString() { return color + pieceNumber; }
}
