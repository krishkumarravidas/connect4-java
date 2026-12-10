package connect4.game;

import connect4.ai.SmartStrategy;
import connect4.board.Board;
import connect4.score.InvalidMoveException;

/**
 * Used by the "How it works" page. You place red and yellow discs freely,
 * then ask the computer (yellow) what it would play and WHY.
 * All checks are done by the real Board and SmartStrategy classes.
 */
public class Analyzer {

    private final Board board = new Board();                 // ENCAPSULATION
    private final SmartStrategy strategy = new SmartStrategy();
    private String message = "";

    /** Drops a red or yellow disc. Returns false (with a message) if the move is invalid. */
    public boolean drop(int col, boolean yellow) {
        try {
            board.dropDisc(col, yellow ? Game.YELLOW : Game.RED);
            message = "";
            return true;
        } catch (InvalidMoveException e) {                    // EXCEPTION HANDLING
            message = e.getMessage();
            return false;
        }
    }

    public void clear() {
        board.clear();
        message = "";
    }

    public String getBoardString() {
        return board.toCompactString();
    }

    public String getMessage() {
        return message;
    }

    public boolean redHasWon() {
        return board.hasWon(Game.RED);
    }

    public boolean yellowHasWon() {
        return board.hasWon(Game.YELLOW);
    }

    /**
     * The computer's view of every column, one line each:
     * "column,valid,winsHere,blocksHere,safe,score"  (columns are 1-7).
     */
    public String analyse() {
        StringBuilder sb = new StringBuilder();
        for (int col = 0; col < Board.COLS; col++) {
            boolean valid = board.isValidMove(col);
            sb.append(col + 1).append(',').append(valid);
            if (valid) {
                sb.append(',').append(SmartStrategy.winsAt(board, col, Game.YELLOW))
                  .append(',').append(SmartStrategy.winsAt(board, col, Game.RED))
                  .append(',').append(SmartStrategy.isSafe(board, col, Game.YELLOW, Game.RED))
                  .append(',').append(SmartStrategy.scoreAfter(board, col, Game.YELLOW, Game.RED));
            } else {
                sb.append(",false,false,false,0");
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /** The column the computer picks (1-7), or 0 if the board is full or someone already won. */
    public int computerChoice() {
        if (board.isFull() || redHasWon() || yellowHasWon()) {
            return 0;
        }
        return strategy.chooseColumn(board, Game.YELLOW, Game.RED) + 1;
    }

    /** The reason for the last computerChoice(), e.g. "Blocking your four in column 3". */
    public String getReason() {
        return strategy.getLastReason();
    }
}
