import java.util.*;

public class State {

    private Cell[] cells;
    private String turn;
    private int whiteOut;
    private int blackOut;

    // Stores pieces that are on risk cells and their required roll to exit
    private Map<String, Integer> pendingRisk = new HashMap<>();

    // Stores countdown for risked pieces before they return HOME
    private Map<String, Integer> pendingRiskCountdown = new HashMap<>();

    public State(Cell[] initialCells, String startingTurn) {
        this.cells = new Cell[30];
        this.turn = startingTurn;
        this.whiteOut = 0;
        this.blackOut = 0;

        for (int i = 0; i < 30; i++) {
            Cell.CellType type = initialCells[i].getType();
            this.cells[i] = new Cell(i, type);

            if (initialCells[i].isOccupied()) {
                Piece old = initialCells[i].getCurrentPiece();
                Piece copy = new Piece(old.getColor(), old.getPieceNumber());
                copy.setCurrentCell(this.cells[i]);
            }
        }
    }

    // COPY constructor
    public State(State old) {
        this.cells = new Cell[30];
        this.turn = old.turn;
        this.whiteOut = old.whiteOut;
        this.blackOut = old.blackOut;
        this.pendingRisk = new HashMap<>(old.pendingRisk);
        this.pendingRiskCountdown = new HashMap<>(old.pendingRiskCountdown);

        for (int i = 0; i < 30; i++) {
            Cell oldCell = old.cells[i];
            this.cells[i] = new Cell(i, oldCell.getType());

            if (oldCell.isOccupied()) {
                Piece p = oldCell.getCurrentPiece();
                Piece copy = new Piece(p.getColor(), p.getPieceNumber());
                copy.setCurrentCell(this.cells[i]);
            }
        }
    }

    // ---------------- getters ----------------
    public Cell[] getCells() { return cells; }
    public String getTurn() { return turn; }
    public void switchTurn() { turn = turn.equals("W") ? "B" : "W"; }

    public int getWhiteOut() { return whiteOut; }
    public int getBlackOut() { return blackOut; }
    public void incWhiteOut() { whiteOut++; }
    public void incBlackOut() { blackOut++; }

    public void incOut(String color) {
        if (color.equals("W")) whiteOut++;
        else blackOut++;
    }

    public boolean isGameOver() {
        return whiteOut == 7 || blackOut == 7;
    }

    // ---------------- risk logic ----------------

    public void addRisk(Piece p, int requiredRoll) {
        pendingRisk.put(p.toString(), requiredRoll);       // required roll to exit
        pendingRiskCountdown.put(p.toString(), 3);        // countdown before going HOME
    }

    public boolean isRisked(Piece p) {
        return pendingRisk.containsKey(p.toString());
    }

    public int getRequiredRoll(Piece p) {
        return pendingRisk.get(p.toString());
    }

    public void clearRisk(Piece p) {
        pendingRisk.remove(p.toString());
        pendingRiskCountdown.remove(p.toString());
    }

    public Map<String, Integer> getAllRisks() {
        return pendingRisk;
    }

    // Decrease countdown for all risked pieces by 1
    public void decreaseCountdowns() {
        for (String key : pendingRiskCountdown.keySet()) {
            pendingRiskCountdown.put(key, pendingRiskCountdown.get(key) - 1);
        }
    }

    // Return list of pieces whose countdown reached 0, also remove them from maps
    public List<String> processExpiredRisks() {
        List<String> expired = new ArrayList<>();
        Iterator<Map.Entry<String, Integer>> iter = pendingRiskCountdown.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<String, Integer> e = iter.next();
            if (e.getValue() <= 0) {
                expired.add(e.getKey());
                iter.remove();               // remove from countdown
                pendingRisk.remove(e.getKey()); // remove required roll
            }
        }
        return expired;
    }

    // ---------------- utility ----------------

    public Cell findHomeCell() {
        return cells[14]; // index 14 = HOME (15)
    }

    public Cell findFirstEmptyBeforeHome() {
        for (int i = 13; i >= 0; i--) {
            if (!cells[i].isOccupied()) return cells[i];
        }
        return null;
    }

    public Piece getPieceByName(String name) {
        for (Cell c : cells) {
            if (c.isOccupied()) {
                Piece p = c.getCurrentPiece();
                if ((p.getColor() + p.getPieceNumber()).equalsIgnoreCase(name))
                    return p;
            }
        }
        return null;
    }

    public void display() {
        new Board().displayBoard(cells);
        System.out.println("OUT → White: " + whiteOut + " | Black: " + blackOut);
    }
}
