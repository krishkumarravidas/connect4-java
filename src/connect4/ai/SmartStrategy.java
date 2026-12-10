package connect4.ai;

import connect4.board.Board;
import connect4.score.InvalidMoveException;

/**
 * MODULE (c): Computer move logic.
 *
 * OOP CONCEPT: INTERFACE (implementation)
 * SmartStrategy "implements" MoveStrategy and gives the method bodies.
 *
 * The rules, in order:
 *   1. WIN    - if a move wins right now, play it.
 *   2. BLOCK  - if the human could win next move in a column, block it.
 *   3. GOOD   - otherwise pick the best-scoring column:
 *               a) never give the human a winning spot just above our disc (if we can avoid it),
 *               b) prefer lines of 2 and 3 with room to grow, and the centre column,
 *               c) on a tie, take the column closest to the centre.
 */
public class SmartStrategy implements MoveStrategy {

    // OOP CONCEPT: STATIC constant - columns ordered from the centre outwards.
    private static final int[] CENTRE_FIRST = { 3, 2, 4, 1, 5, 0, 6 };

    private String lastReason = "";

    @Override
    public int chooseColumn(Board board, char me, char opponent) {
        // 1. WIN if possible
        int win = findWinningColumn(board, me);
        if (win >= 0) {
            lastReason = "Winning move in column " + (win + 1);
            return win;
        }

        // 2. BLOCK the opponent's winning move
        int block = findWinningColumn(board, opponent);
        if (block >= 0) {
            lastReason = "Blocking your four in column " + (block + 1);
            return block;
        }

        // 3. Choose a GOOD column
        int best = -1;
        int bestScore = Integer.MIN_VALUE;
        boolean bestIsSafe = false;
        for (int col : CENTRE_FIRST) {               // centre first = centre wins ties
            if (!board.isValidMove(col)) {
                continue;
            }
            Board trial = new Board(board);          // COPY CONSTRUCTOR: try the move on a copy
            drop(trial, col, me);
            boolean safe = findWinningColumn(trial, opponent) < 0;
            int score = evaluate(trial, me, opponent);
            // A safe column always beats an unsafe one; then the higher score wins.
            if (best < 0 || (safe && !bestIsSafe) || (safe == bestIsSafe && score > bestScore)) {
                best = col;
                bestScore = score;
                bestIsSafe = safe;
            }
        }
        lastReason = "Best position: column " + (best + 1);
        return best;
    }

    @Override
    public String getLastReason() {
        return lastReason;
    }

    /**
     * Returns a column where "disc" would win immediately, or -1.
     * OOP CONCEPT: STATIC method (needs no object fields, so it belongs to the class).
     */
    public static int findWinningColumn(Board board, char disc) {
        for (int col : CENTRE_FIRST) {
            if (board.isValidMove(col)) {
                Board trial = new Board(board);
                drop(trial, col, disc);
                if (trial.hasWon(disc)) {
                    return col;
                }
            }
        }
        return -1;
    }

    /** Scores a position for "me": higher is better. */
    static int evaluate(Board b, char me, char opp) {
        int score = 0;
        // Discs in the centre column take part in the most lines.
        for (int r = 0; r < Board.ROWS; r++) {
            if (b.getCell(r, 3) == me) {
                score += 3;
            }
        }
        // Look at every group of 4 cells in a line ("window").
        int[][] dirs = { {0, 1}, {1, 0}, {1, 1}, {1, -1} };
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                for (int[] d : dirs) {
                    int endR = r + d[0] * 3;
                    int endC = c + d[1] * 3;
                    if (!Board.inside(endR, endC)) {
                        continue;
                    }
                    int mine = 0, theirs = 0, empty = 0;
                    for (int k = 0; k < 4; k++) {
                        char cell = b.getCell(r + d[0] * k, c + d[1] * k);
                        if (cell == me) {
                            mine++;
                        } else if (cell == opp) {
                            theirs++;
                        } else {
                            empty++;
                        }
                    }
                    if (mine == 3 && empty == 1) {
                        score += 5;
                    } else if (mine == 2 && empty == 2) {
                        score += 2;
                    }
                    if (theirs == 3 && empty == 1) {
                        score -= 4;
                    }
                }
            }
        }
        return score;
    }

    /** Drops on a copy. The column was checked first, so the exception cannot happen. */
    private static void drop(Board b, int col, char disc) {
        try {
            b.dropDisc(col, disc);
        } catch (InvalidMoveException e) {
            throw new IllegalStateException(e);   // would be a programming error
        }
    }
}
