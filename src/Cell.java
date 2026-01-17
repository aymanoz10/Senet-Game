public class Cell {
    public enum CellType { NORMAL, HOME, STOP, RESTART, THREE_OR_HOME, TWO_OR_HOME, OUT_OR_HOME }

    private int index;
    private CellType type;
    private Piece currentPiece;

    public Cell(int index, CellType type) {
        this.index = index;
        this.type = type;
    }

    public int getIndex() { return index; }
    public CellType getType() { return type; }
    public boolean isOccupied() { return currentPiece != null; }
    public Piece getCurrentPiece() { return currentPiece; }
    public void setPiece(Piece p) { this.currentPiece = p; }
    public void removePiece() { this.currentPiece = null; }

    @Override
    public String toString() {
        if (currentPiece != null) return currentPiece.toString();
        switch (type) {
            case HOME: return " H ";
            case STOP: return " S ";
            case RESTART: return " R ";
            case THREE_OR_HOME: return " 3 ";
            case TWO_OR_HOME: return " 2 ";
            case OUT_OR_HOME: return " O ";
            default: return "   ";
        }
    }
}
