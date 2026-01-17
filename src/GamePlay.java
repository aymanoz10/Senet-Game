import java.util.*;

public class GamePlay {

    private Random random = new Random();
    private Scanner scanner = new Scanner(System.in);

    private static final int STOP_INDEX = 25;

    public int rollSticks() {
        int r = random.nextInt(16) + 1;
        if (r <= 4) return 1;
        if (r <= 10) return 2;
        if (r <= 14) return 3;
        if (r == 15) return 4;
        return 5;
    }

    public State playTurn(State current) {
        State next = new State(current);

        // --- 1️⃣ Reduce countdown of all risked pieces ---
        next.decreaseCountdowns();

        // --- 2️⃣ Immediately return expired risked pieces HOME ---
        for (String name : next.processExpiredRisks()) {
            Piece p = next.getPieceByName(name);
            if (p != null) {
                moveToHome(next, p);
                System.out.println(p + " expired risked piece → returned HOME");
            }
        }

        // --- 3️⃣ Display board after processing expired risks ---
        next.display();

        // --- 4️⃣ Roll sticks ---
        int roll = rollSticks();
        System.out.println(next.getTurn() + " rolled: " + roll);

        // --- 5️⃣ Build movable pieces list ---
        List<Piece> movable = new ArrayList<>();
        for (Cell c : next.getCells()) {
            if (!c.isOccupied()) continue;
            Piece p = c.getCurrentPiece();
            if (!p.getColor().equals(next.getTurn())) continue;

            // STOP: selectable always
            if (p.getCurrentCell().getType() == Cell.CellType.STOP) {
                movable.add(p);
                continue;
            }

            // Risked piece: only selectable if roll satisfies required exit
            if (next.isRisked(p)) {
                int required = next.getRequiredRoll(p);
                if (required == -1 || roll == required) movable.add(p);
                continue; // cannot move forward if roll does not match
            }

            // Normal movement
            int from = c.getIndex();
            int to = from + roll;
            if (from < STOP_INDEX && to > STOP_INDEX) continue; // cannot overshoot STOP
            if (to >= 30) to = 29;
            Cell dest = next.getCells()[to];
            if (!dest.isOccupied() || !dest.getCurrentPiece().getColor().equals(p.getColor())) {
                movable.add(p);
            }
        }

        // --- 6️⃣ Check if any moves are possible ---
        if (movable.isEmpty()) {
            System.out.println("No valid moves. Turn skipped.");
        } else {
            System.out.print("Movable pieces: ");
            for (Piece p : movable) System.out.print(p + " ");
            System.out.println();

            Piece chosen = null;
            while (chosen == null) {
                System.out.print("Enter piece name: ");
                String input = scanner.nextLine().toUpperCase();
                Piece p = next.getPieceByName(input);
                if (p != null && movable.contains(p)) chosen = p;
                else System.out.println("Invalid choice.");
            }

            // --- APPLY CHOSEN MOVE ---
            Cell fromCell = chosen.getCurrentCell();
            boolean moved = false;

            // --- STOP LOGIC ---
            if (fromCell.getType() == Cell.CellType.STOP) {
                if (roll == 5) {
                    fromCell.removePiece();
                    next.incOut(chosen.getColor());
                    System.out.println(chosen + " exited from STOP!");
                } else {
                    int to = Math.min(fromCell.getIndex() + roll, 29);
                    Cell dest = next.getCells()[to];
                    fromCell.removePiece();
                    chosen.setCurrentCell(dest);

                    switch (dest.getType()) {
                        case THREE_OR_HOME -> next.addRisk(chosen, 3);
                        case TWO_OR_HOME -> next.addRisk(chosen, 2);
                        case OUT_OR_HOME -> next.addRisk(chosen, -1);
                        case RESTART -> moveToHome(next, chosen);
                        default -> {}
                    }
                }
                moved = true;
            }

            // --- RISKED PIECE ---
            else if (next.isRisked(chosen)) {
                int required = next.getRequiredRoll(chosen);
                if (required == -1 || roll == required) {
                    fromCell.removePiece();
                    next.incOut(chosen.getColor());
                    next.clearRisk(chosen);
                    System.out.println(chosen + " successfully exited from risk cell!");
                    moved = true;
                } else {
                    System.out.println("Cannot exit this risked piece with roll " + roll);
                }
            }

            // --- NORMAL MOVE ---
            else {
                int to = Math.min(fromCell.getIndex() + roll, 29);
                Cell dest = next.getCells()[to];

                // Block same color
                if (dest.isOccupied() && dest.getCurrentPiece().getColor().equals(chosen.getColor())) {
                    System.out.println("Move blocked by same color piece.");
                }
                // Swap opponent
                else if (dest.isOccupied()) {
                    Piece other = dest.getCurrentPiece();
                    fromCell.setPiece(other);
                    dest.setPiece(chosen);
                    other.setCurrentCellWithoutUpdatingCell(fromCell);
                    chosen.setCurrentCellWithoutUpdatingCell(dest);
                    System.out.println(chosen + " swapped with " + other);
                    moved = true;
                }
                // Normal move
                else {
                    fromCell.removePiece();
                    chosen.setCurrentCell(dest);

                    switch (dest.getType()) {
                        case THREE_OR_HOME -> next.addRisk(chosen, 3);
                        case TWO_OR_HOME -> next.addRisk(chosen, 2);
                        case OUT_OR_HOME -> next.addRisk(chosen, -1);
                        case RESTART -> moveToHome(next, chosen);
                        default -> {}
                    }
                    moved = true;
                }
            }
        }

        // --- 7️⃣ Switch turn ---
        next.switchTurn();
        return next;
    }

    // Utility: move piece to HOME or first empty before HOME
    private void moveToHome(State s, Piece p) {
        p.getCurrentCell().removePiece();
        Cell home = s.findHomeCell();
        if (!home.isOccupied()) p.setCurrentCell(home);
        else {
            Cell alt = s.findFirstEmptyBeforeHome();
            if (alt != null) p.setCurrentCell(alt);
        }
        s.clearRisk(p);
    }
}
