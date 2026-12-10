package connect4.score;

/**
 * MODULE (d): Custom exception for invalid moves.
 *
 * OOP CONCEPT: EXCEPTION HANDLING + INHERITANCE
 * Our own exception class. It extends Exception, so it is a CHECKED exception:
 * any method that can throw it must say "throws InvalidMoveException",
 * and the caller must catch it. Examples: full column, column 9, typing "abc".
 */
public class InvalidMoveException extends Exception {

    private static final long serialVersionUID = 1L;

    // CONSTRUCTOR: passes the message up to the Exception class with super(...)
    public InvalidMoveException(String message) {
        super(message);
    }
}
