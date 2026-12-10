package connect4.player;

import connect4.ai.MoveStrategy;
import connect4.ai.SmartStrategy;
import connect4.board.Board;

/**
 * MODULE (a): ComputerPlayer.
 *
 * OOP CONCEPT: INHERITANCE
 * ComputerPlayer also "extends" Player.
 *
 * OOP CONCEPT: INTERFACE (used through composition)
 * The computer does not hard-code its thinking. It HAS-A MoveStrategy
 * (an interface). Any class that implements MoveStrategy can be plugged in.
 */
public class ComputerPlayer extends Player {

    private final MoveStrategy strategy;   // ENCAPSULATION: private
    private final char opponentDisc;

    // CONSTRUCTOR OVERLOADING
    public ComputerPlayer(String name, char disc, char opponentDisc, MoveStrategy strategy) {
        super(name, disc);
        this.opponentDisc = opponentDisc;
        this.strategy = strategy;
    }

    /** Uses the default SmartStrategy (win, else block, else good column). */
    public ComputerPlayer(String name, char disc, char opponentDisc) {
        this(name, disc, opponentDisc, new SmartStrategy());
    }

    // OOP CONCEPT: POLYMORPHISM (method overriding)
    // Same method as HumanPlayer.chooseColumn(), but the computer asks its strategy.
    @Override
    public int chooseColumn(Board board) {
        return strategy.chooseColumn(board, getDisc(), opponentDisc);
    }

    /** The reason for the last move, e.g. "Blocking your win". */
    public String getLastReason() {
        return strategy.getLastReason();
    }

    @Override
    public String getType() {
        return "Computer";
    }
}
