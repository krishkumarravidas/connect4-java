package connect4.ai;

import connect4.board.Board;

/**
 * MODULE (c): Computer move logic - the contract.
 *
 * OOP CONCEPT: INTERFACE
 * An interface lists methods WITHOUT bodies. Any class that "implements"
 * MoveStrategy promises to provide them. ComputerPlayer only knows this
 * interface, so a different strategy (easy, hard, random...) could be
 * plugged in without changing ComputerPlayer at all.
 */
public interface MoveStrategy {

    /** Pick a column (0-based) for the disc "me" to play against "opponent". */
    int chooseColumn(Board board, char me, char opponent);

    /** A short human-readable reason for the last choice. */
    String getLastReason();
}
