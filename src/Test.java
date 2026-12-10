import connect4.game.Game;
import connect4.player.ComputerPlayer;
import connect4.player.HumanPlayer;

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

        System.out.print("Enter your name: ");
        String name = in.hasNextLine() ? in.nextLine().trim() : "";
        if (name.isEmpty()) {
            name = "Player";
        }

        // OOP CONCEPT: CONSTRUCTORS - creating the objects
        HumanPlayer human = new HumanPlayer(name, Game.HUMAN_DISC, in);
        ComputerPlayer computer = new ComputerPlayer("Computer", Game.COMPUTER_DISC, Game.HUMAN_DISC);
        Game game = new Game(human, computer);

        game.playConsole(in);
    }
}
