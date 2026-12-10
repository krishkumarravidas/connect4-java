import connect4.game.Game;
import connect4.player.ComputerPlayer;
import connect4.player.HumanPlayer;
import connect4.player.Player;

import java.util.Scanner;

/**
 * Entry point of the project. main() lives here, in public class Test.
 *
 * Run in a console:
 *     java -cp out Test
 *
 * The web page does not use main(); it creates a connect4.game.Game object
 * directly through CheerpJ and calls its methods.
 */
public class Test {

    // OOP CONCEPT: STATIC - main() is static, so Java can call it without creating a Test object.
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        System.out.println("1) Play against the computer");
        System.out.println("2) Two players on this computer");
        System.out.print("Choose 1 or 2: ");
        boolean twoPlayers = in.hasNextLine() && in.nextLine().trim().equals("2");

        System.out.print(twoPlayers ? "Red player's name: " : "Enter your name: ");
        String name = readName(in, "Player");

        // OOP CONCEPT: CONSTRUCTORS - creating the objects
        // OOP CONCEPT: POLYMORPHISM - "second" is a Player; it is a HumanPlayer or a ComputerPlayer.
        Player first = new HumanPlayer(name, Game.RED, in);
        Player second;
        if (twoPlayers) {
            System.out.print("Yellow player's name: ");
            second = new HumanPlayer(readName(in, "Player 2"), Game.YELLOW, in);
        } else {
            second = new ComputerPlayer("Computer", Game.YELLOW, Game.RED);
        }

        Game game = new Game(first, second);
        game.playConsole(in);
    }

    // STATIC helper method
    private static String readName(Scanner in, String fallback) {
        String name = in.hasNextLine() ? in.nextLine().trim() : "";
        return name.isEmpty() ? fallback : name;
    }
}
