package connect4.game;

import connect4.board.Board;
import connect4.player.ComputerPlayer;
import connect4.player.HumanPlayer;
import connect4.player.Player;
import connect4.score.InvalidMoveException;
import connect4.score.Scoreboard;

import java.util.Scanner;

/**
 * Runs a match of Connect-4: human vs computer.
 * It joins all four modules together:
 *   (a) players take turns, (b) the board checks the rules,
 *   (c) the computer picks its moves, (d) the scoreboard keeps count
 *   and InvalidMoveException reports bad moves.
 *
 * The same class drives BOTH the console game (playConsole) and the web page
 * (humanMove / computerMove, called from JavaScript through CheerpJ).
 */
public class Game {

    public static final char HUMAN_DISC = 'R';      // red
    public static final char COMPUTER_DISC = 'Y';   // yellow

    // OOP CONCEPT: ENCAPSULATION - all state is private.
    private final Board board = new Board();
    private final Scoreboard scoreboard = new Scoreboard();
    private final HumanPlayer human;
    private final ComputerPlayer computer;

    // OOP CONCEPT: POLYMORPHISM
    // One array of type Player holds a HumanPlayer AND a ComputerPlayer.
    private final Player[] players;
    private int current;            // index into players: whose turn it is
    private int starter = 0;        // who starts this game (swaps every new game)
    private GameState state = GameState.PLAYING;
    private String message = "";

    // OOP CONCEPT: CONSTRUCTORS (overloaded)

    /** Web game: default players. */
    public Game() {
        this(new HumanPlayer("You", HUMAN_DISC),
             new ComputerPlayer("Computer", COMPUTER_DISC, HUMAN_DISC));
    }

    /** Any human and computer (used by the console game and the tests). */
    public Game(HumanPlayer human, ComputerPlayer computer) {
        this.human = human;
        this.computer = computer;
        this.players = new Player[] { human, computer };   // upcasting to Player
        newGame();
    }

    /** Clears the board for a new game. The scoreboard is kept. Starters take turns. */
    public final void newGame() {
        board.clear();
        current = starter;
        starter = 1 - starter;
        state = GameState.PLAYING;
        message = players[current].getName() + " to move.";
    }

    /** Lets the test choose who moves first in the next newGame(): 0 = human, 1 = computer. */
    public void setNextStarter(int playerIndex) {
        starter = playerIndex;
    }

    /**
     * Plays ONE turn for whoever's turn it is.
     *
     * OOP CONCEPT: POLYMORPHISM
     * players[current].chooseColumn(board) runs HumanPlayer's version or
     * ComputerPlayer's version depending on the real object - Game does not care which.
     *
     * OOP CONCEPT: EXCEPTION HANDLING
     * A bad move throws InvalidMoveException; we catch it, count it and
     * keep the same player's turn so they can try again.
     *
     * @return true if a disc was placed, false if the move was rejected
     */
    public boolean playTurn() {
        if (state != GameState.PLAYING) {
            message = "The game is over. Start a new game.";
            return false;
        }
        Player player = players[current];
        try {
            int col = player.chooseColumn(board);
            board.dropDisc(col, player.getDisc());
        } catch (InvalidMoveException e) {
            scoreboard.recordInvalidMove();
            message = e.getMessage();
            return false;
        }

        if (board.hasWon(player.getDisc())) {
            if (player == human) {
                state = GameState.HUMAN_WON;
                scoreboard.recordWin();
                message = "You win! Four in a row.";
            } else {
                state = GameState.COMPUTER_WON;
                scoreboard.recordLoss();
                message = "The computer wins. Better luck next time!";
            }
        } else if (board.isFull()) {
            state = GameState.DRAW;
            scoreboard.recordDraw();
            message = "It's a draw - the board is full.";
        } else {
            current = 1 - current;          // other player's turn
            if (player == computer) {
                message = "Computer played column " + (board.getLastCol() + 1)
                        + " (" + computer.getLastReason() + "). Your turn.";
            } else {
                message = "Computer is thinking...";
            }
        }
        return true;
    }

    // ---------------- Methods called by the web page ----------------

    /** The human clicked a column (0-based). */
    public boolean humanMove(int col) {
        if (state == GameState.PLAYING && players[current] != human) {
            message = "Wait for the computer's move.";
            return false;
        }
        human.setNextMove(col);
        return playTurn();
    }

    /** The computer takes its turn. Returns the column it played, or -1. */
    public int computerMove() {
        if (state != GameState.PLAYING || players[current] != computer) {
            return -1;
        }
        return playTurn() ? board.getLastCol() : -1;
    }

    public boolean isComputerTurn() {
        return state == GameState.PLAYING && players[current] == computer;
    }

    /** The winning 4 cells as "r,c;r,c;r,c;r,c", or "" if nobody has won. */
    public String getWinningCells() {
        int[][] cells = null;
        if (state == GameState.HUMAN_WON) {
            cells = board.getWinningCells(HUMAN_DISC);
        } else if (state == GameState.COMPUTER_WON) {
            cells = board.getWinningCells(COMPUTER_DISC);
        }
        if (cells == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int[] cell : cells) {
            if (sb.length() > 0) {
                sb.append(';');
            }
            sb.append(cell[0]).append(',').append(cell[1]);
        }
        return sb.toString();
    }

    public String getBoardString() {
        return board.toCompactString();
    }

    public String getStateName() {
        return state.name();
    }

    public String getMessage() {
        return message;
    }

    public int getLastRow() {
        return board.getLastRow();
    }

    public int getLastCol() {
        return board.getLastCol();
    }

    public int getWins() {
        return scoreboard.getWins();
    }

    public int getLosses() {
        return scoreboard.getLosses();
    }

    public int getDraws() {
        return scoreboard.getDraws();
    }

    public int getInvalidMoves() {
        return scoreboard.getInvalidMoves();
    }

    public void resetScores() {
        scoreboard.reset();
    }

    // ---------------- Getters used by the console game and tests ----------------

    public Board getBoard() {
        return board;
    }

    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    public GameState getState() {
        return state;
    }

    public Player getCurrentPlayer() {
        return players[current];
    }

    // ---------------- Console game ----------------

    /** Plays games in the console until the player says no. */
    public void playConsole(Scanner in) {
        System.out.println("=== CONNECT 4 ===");
        System.out.println(human + "  vs  " + computer);
        System.out.println("Drop discs into columns 1-7. Get four in a row to win.\n");
        boolean again = true;
        while (again) {
            while (state == GameState.PLAYING) {
                System.out.println(board);
                Player player = players[current];
                boolean placed = playTurn();
                if (!placed) {
                    System.out.println("Invalid move: " + message);
                    if (!in.hasNextLine() && player == human) {
                        return;                     // input ended (for example in a script)
                    }
                } else if (player == computer) {
                    System.out.println("Computer drops in column " + (board.getLastCol() + 1)
                            + " - " + computer.getLastReason());
                }
            }
            System.out.println(board);
            System.out.println(message);
            System.out.println("Scoreboard -> " + scoreboard + "\n");
            System.out.print("Play again? (y/n): ");
            again = in.hasNextLine() && in.nextLine().trim().toLowerCase().startsWith("y");
            if (again) {
                newGame();
            }
        }
        System.out.println("Thanks for playing! Final score -> " + scoreboard);
    }
}
