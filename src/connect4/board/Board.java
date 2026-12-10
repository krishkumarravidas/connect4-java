package connect4.board;

import connect4.score.InvalidMoveException;

/**
 * MODULE (b): Board and rules.
 * Holds the 6 x 7 grid, drops discs, validates moves, and detects wins and draws.
 *
 * Row 0 is the TOP row and row 5 is the BOTTOM row, so a dropped disc
 * falls to the highest-numbered empty row in its column.
 */
public class Board {

    // OOP CONCEPT: STATIC (constants shared by every Board, written ONCE in memory)
    public static final int ROWS = 6;
    public static final int COLS = 7;
    public static final char EMPTY = '.';
    public static final int CONNECT = 4;   // discs in a row needed to win

    // The four directions to look for a line: right, down, down-right, down-left.
    private static final int[][] DIRECTIONS = { {0, 1}, {1, 0}, {1, 1}, {1, -1} };

    // OOP CONCEPT: ENCAPSULATION
    // The grid is private. Nobody can put a disc in the middle of the air:
    // the only way to add a disc is dropDisc(), which follows the rules.
    private final char[][] grid = new char[ROWS][COLS];
    private int movesMade = 0;
    private int lastRow = -1;
    private int lastCol = -1;

    // OOP CONCEPT: CONSTRUCTOR (default) - makes an empty board.
    public Board() {
        clear();
    }

    // OOP CONCEPT: COPY CONSTRUCTOR (constructor overloading)
    // Makes an exact copy, so the computer can "try" moves without touching the real board.
    public Board(Board other) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = other.grid[r][c];
            }
        }
        this.movesMade = other.movesMade;
        this.lastRow = other.lastRow;
        this.lastCol = other.lastCol;
    }

    /** Empties every cell. (final = subclasses cannot change it, so the constructor can call it safely) */
    public final void clear() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = EMPTY;
            }
        }
        movesMade = 0;
        lastRow = -1;
        lastCol = -1;
    }

    // ---------------- Move validation ----------------

    /** true if a disc can be dropped in this column (column exists and is not full). */
    public boolean isValidMove(int col) {
        return col >= 0 && col < COLS && grid[0][col] == EMPTY;
    }

    /**
     * OOP CONCEPT: EXCEPTION HANDLING (throwing our custom exception)
     * Explains exactly WHY a move is not allowed.
     */
    public void validateMove(int col) throws InvalidMoveException {
        if (col < 0 || col >= COLS) {
            throw new InvalidMoveException("Column " + (col + 1) + " does not exist. Choose 1 to " + COLS + ".");
        }
        if (grid[0][col] != EMPTY) {
            throw new InvalidMoveException("Column " + (col + 1) + " is full. Choose another column.");
        }
    }

    // ---------------- Dropping discs ----------------

    /**
     * Drops a disc into a column. It falls to the lowest empty row.
     * @return the row where the disc landed
     * @throws InvalidMoveException if the column does not exist or is full
     */
    public int dropDisc(int col, char disc) throws InvalidMoveException {
        validateMove(col);
        for (int r = ROWS - 1; r >= 0; r--) {          // start at the bottom
            if (grid[r][col] == EMPTY) {
                grid[r][col] = disc;
                movesMade++;
                lastRow = r;
                lastCol = col;
                return r;
            }
        }
        // validateMove() already checked this, so we never get here.
        throw new InvalidMoveException("Column " + (col + 1) + " is full.");
    }

    /** The row a disc WOULD land in, or -1 if the column is full. Does not change the board. */
    public int nextFreeRow(int col) {
        if (!isValidMove(col)) {
            return -1;
        }
        for (int r = ROWS - 1; r >= 0; r--) {
            if (grid[r][col] == EMPTY) {
                return r;
            }
        }
        return -1;
    }

    // ---------------- Win and draw detection ----------------

    /** true if this disc has 4 in a row in any direction. */
    public boolean hasWon(char disc) {
        return getWinningCells(disc) != null;
    }

    /**
     * Finds the 4 winning cells for this disc: horizontal, vertical or either diagonal.
     * @return {{row,col}, ...} for the 4 cells, or null if there is no win
     */
    public int[][] getWinningCells(char disc) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                for (int[] d : DIRECTIONS) {
                    int[][] cells = new int[CONNECT][];
                    int k = 0;
                    while (k < CONNECT) {
                        int rr = r + d[0] * k;
                        int cc = c + d[1] * k;
                        if (!inside(rr, cc) || grid[rr][cc] != disc) {
                            break;
                        }
                        cells[k] = new int[] { rr, cc };
                        k++;
                    }
                    if (k == CONNECT) {
                        return cells;
                    }
                }
            }
        }
        return null;
    }

    /** true if every cell is filled. */
    public boolean isFull() {
        return movesMade == ROWS * COLS;
    }

    /** A draw: the board is full and nobody has won. */
    public boolean isDraw(char discA, char discB) {
        return isFull() && !hasWon(discA) && !hasWon(discB);
    }

    // ---------------- Getters (ENCAPSULATION) ----------------

    public char getCell(int row, int col) {
        return grid[row][col];
    }

    public int getMovesMade() {
        return movesMade;
    }

    public int getLastRow() {
        return lastRow;
    }

    public int getLastCol() {
        return lastCol;
    }

    public static boolean inside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    /** All 42 cells as one string, top row first. Used by the web page to draw the board. */
    public String toCompactString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                sb.append(grid[r][c]);
            }
        }
        return sb.toString();
    }

    // POLYMORPHISM (overriding Object.toString): how the board looks in the console.
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < ROWS; r++) {
            sb.append("| ");
            for (int c = 0; c < COLS; c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append("|\n");
        }
        sb.append("+");
        for (int c = 0; c < COLS; c++) {
            sb.append("--");
        }
        sb.append("-+\n  ");
        for (int c = 1; c <= COLS; c++) {
            sb.append(c).append(' ');
        }
        sb.append('\n');
        return sb.toString();
    }
}
