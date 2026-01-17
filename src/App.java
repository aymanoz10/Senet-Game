import java.util.*;

public class App {
    public static void main(String[] args) {

        Board board = new Board();
        State initial = new State(board.getCells(), "B");

        List<State> history = new ArrayList<>();
        history.add(initial);

        GamePlay game = new GamePlay();
        State current = initial;

        System.out.println("=== SENET STARTED ===");

        while (!current.isGameOver()) {
            System.out.println("\nTurn: " + current.getTurn());
            showScore(current);
            current.display();

            State next = game.playTurn(current);
            history.add(next);
            current = next;
        }

        System.out.println("\n=== GAME OVER ===");
        showScore(current);
        System.out.println(current.getWhiteOut() == 7 ? "🏆 WHITE WINS" : "🏆 BLACK WINS");
    }

    private static void showScore(State s) {
        System.out.println("OUT → White: " + s.getWhiteOut() + " | Black: " + s.getBlackOut());
    }
}
