package connect4.player;

import connect4.board.Board;
import connect4.score.InvalidMoveException;

import java.util.Scanner;

/**
 * MODULE (a): HumanPlayer.
 *
 * OOP CONCEPT: INHERITANCE
 * HumanPlayer "extends" Player, so it gets name, disc, getName(), getDisc()
 * and toString() from Player without writing them again.
 *
 * A human's move can come from two places:
 *   1. the keyboard (console game, uses a Scanner), or
 *   2. a click on the web page (the page calls setNextMove(column) first).
 */
public class HumanPlayer extends Player {

    private final Scanner input;       // null when playing on the web page
    private int nextMove = -1;         // column chosen by a click, -1 = none yet

    // OOP CONCEPT: CONSTRUCTOR OVERLOADING (compile-time POLYMORPHISM)
    // Two constructors with the same name but different parameters.

    /** Console player: reads columns typed on the keyboard. */
    public HumanPlayer(String name, char disc, Scanner input) {
        super(name, disc);              // calls the Player constructor
        this.input = input;
    }

    /** Web player: the column is given by setNextMove(). */
    public HumanPlayer(String name, char disc) {
        this(name, disc, null);         // calls the other constructor
    }

    /** Used by the web page: remember which column was clicked (0-based). */
    public void setNextMove(int column) {
        this.nextMove = column;
    }

    // OOP CONCEPT: POLYMORPHISM (method overriding)
    // Same method name as in Player, but a human chooses by typing or clicking.
    @Override
    public int chooseColumn(Board board) throws InvalidMoveException {
        if (input == null) {
            if (nextMove < 0) {
                throw new InvalidMoveException("Click a column to drop your disc.");
            }
            int column = nextMove;
            nextMove = -1;              // use each click only once
            return column;
        }
        System.out.print(getName() + ", choose a column (1-" + Board.COLS + "): ");
        if (!input.hasNextLine()) {
            throw new InvalidMoveException("No more input.");
        }
        return parseColumn(input.nextLine());
    }

    /**
     * OOP CONCEPT: STATIC + EXCEPTION HANDLING
     * Turns typed text like "4" into a 0-based column (3).
     * Text that is not a number throws our own InvalidMoveException.
     */
    public static int parseColumn(String text) throws InvalidMoveException {
        try {
            return Integer.parseInt(text.trim()) - 1;   // player types 1..7, board uses 0..6
        } catch (NumberFormatException e) {             // built-in exception caught here
            throw new InvalidMoveException("'" + text.trim() + "' is not a number. Type 1 to " + Board.COLS + ".");
        }
    }

    @Override
    public String getType() {
        return "Human";
    }
}
