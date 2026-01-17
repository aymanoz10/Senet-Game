public class Board {
    private Cell[] cells;

    public Board() {
        cells = new Cell[30];
        for (int i = 0; i < 30; i++) {
            Cell.CellType type = Cell.CellType.NORMAL;
            if (i == 14) type = Cell.CellType.HOME;
            else if (i == 25) type = Cell.CellType.STOP;
            else if (i == 26) type = Cell.CellType.RESTART;
            else if (i == 27) type = Cell.CellType.THREE_OR_HOME;
            else if (i == 28) type = Cell.CellType.TWO_OR_HOME;
            else if (i == 29) type = Cell.CellType.OUT_OR_HOME;

            cells[i] = new Cell(i, type);
        }
        placeInitialPieces();
    }

    private void placeInitialPieces() {
        int wNum = 1, bNum = 1;
        for (int i = 0; i < 14; i++) {
            String color = (i % 2 == 0) ? "W" : "B";
            int number = color.equals("W") ? wNum++ : bNum++;
            Piece piece = new Piece(color, number);
            piece.setCurrentCell(cells[i]);
        }
    }

    public Cell[] getCells() { return cells; }

    public void displayBoard(Cell[] cells) {
        String horizontal = " ___";
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 10; col++) System.out.print(horizontal);
            System.out.println();
            for (int col = 0; col < 10; col++) {
                int index = (row == 1) ? row * 10 + (9 - col) : row * 10 + col;
                String content = cells[index].toString();
                if (content.length() == 1) content = " " + content + " ";
                else if (content.length() == 2) content = " " + content;
                else if (content.length() > 3) content = content.substring(0, 3);
                System.out.print("|" + content);
            }
            System.out.println("|");
            for (int col = 0; col < 10; col++) System.out.print(horizontal);
            System.out.println();
        }
    }
}
