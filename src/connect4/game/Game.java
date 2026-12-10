package connect4.game;

import connect4.board.Board;
import connect4.player.ComputerPlayer;
import connect4.player.HumanPlayer;
import connect4.player.Player;
import connect4.score.InvalidMoveException;
import connect4.score.Scoreboard;

import java.util.Scanner;

/**
 * Runs a match of Connect-4: human vs computer, or two humans on one screen.
 * It joins all four modules together:
 *   (a) players take turns, (b) the board checks the rules,
 *   (c) the computer picks its moves, (d) the scoreboard keeps count
 *   and InvalidMoveException reports bad moves.
 *
 * The same class drives BOTH the console game (playConsole) and the web pages
 * (humanMove / computerMove, called from JavaScript through CheerpJ).
 */
public class Game {

    public static final char RED = 'R';       // player 1
    public static final char YELLOW = 'Y';    // player 2
    // Older names, kept so the console game and tests read naturally.
    public static final char HUMAN_DISC = RED;
    public static final char COMPUTER_DISC = YELLOW;

    // OOP CONCEPT: ENCAPSULATION - all state is private.
    private final Board board = new Board();
    private final Scoreboard scoreboard = new Scoreboard();

    // OOP CONCEPT: POLYMORPHISM
    // One array of type Player. players[1] can be a ComputerPlayer OR a HumanPlayer:
    // the game works the same either way.
    private final Player[] players;
    private int current;            // index into players: whose turn it is
    private int starter = 0;        // who starts this game (swaps every new game)
    private GameState state = GameState.PLAYING;
    private String message = "";

    // OOP CONCEPT: CONSTRUCTORS (overloaded)

    /** Web game against the computer. */
    public Game() {
        this(false);
    }

    /** Web game: two people on one screen (true) or against the computer (false). */
    public Game(boolean twoPlayers) {
        this(new HumanPlayer(twoPlayers ? "Red" : "You", RED),
             twoPlayers ? new HumanPlayer("Yellow", YELLOW)
                        : new ComputerPlayer("Computer", YELLOW, RED));
    }

    /** Any two players: player 1 plays red, player 2 plays yellow. */
    public Game(Player player1, Player player2) {
        this.players = new Player[] { player1, player2 };   // upcasting to Player
        newGame();
    }

    /** Clears the board for a new game. The scoreboard is kept. Starters take turns. */
    public final void newGame() {
        board.clear();
        current = starter;
        starter = 1 - starter;
        state = GameState.PLAYING;
        message = players[current].getName() + " to move.";
        if (players[current] instanceof ComputerPlayer) {
            message = "Computer starts this game...";
        }
    }

    /** Lets the test choose who moves first in the next newGame(): 0 = player 1, 1 = player 2. */
    public void setNextStarter(int playerIndex) {
        starter = playerIndex;
    }

    /** true when both players are people (no computer). */
    public boolean isTwoPlayer() {
        return players[0] instanceof HumanPlayer && players[1] instanceof HumanPlayer;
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
            if (current == 0) {
                state = GameState.PLAYER1_WON;
                scoreboard.recordWin();           // scores are from player 1's side
            } else {
                state = GameState.PLAYER2_WON;
                scoreboard.recordLoss();
            }
            message = winMessage(player);
        } else if (board.isFull()) {
            state = GameState.DRAW;
            scoreboard.recordDraw();
            message = "It's a draw - the board is full.";
        } else {
            current = 1 - current;                // other player's turn
            Player next = players[current];
            if (player instanceof ComputerPlayer) {
                message = "Computer played column " + (board.getLastCol() + 1)
                        + " (" + ((ComputerPlayer) player).getLastReason() + "). Your turn.";
            } else if (next instanceof ComputerPlayer) {
                message = "Computer is thinking...";
            } else {
                message = next.getName() + " to move.";
            }
        }
        return true;
    }

    private String winMessage(Player winner) {
        if (isTwoPlayer()) {
            return winner.getName() + " wins! Four in a row.";
        }
        return winner instanceof ComputerPlayer
                ? "The computer wins. Better luck next time!"
                : "You win! Four in a row.";
    }

    // ---------------- Methods called by the web page ----------------

    /** A person clicked a column (0-based). Works for either human in 2-player mode. */
    public boolean humanMove(int col) {
        if (state == GameState.PLAYING && !(players[current] instanceof HumanPlayer)) {
            message = "Wait for the computer's move.";
            return false;
        }
        if (players[current] instanceof HumanPlayer) {
            ((HumanPlayer) players[current]).setNextMove(col);   // downcast after instanceof check
        }
        return playTurn();
    }

    /** The computer takes its turn. Returns the column it played, or -1. */
    public int computerMove() {
        if (!isComputerTurn()) {
            return -1;
        }
        return playTurn() ? board.getLastCol() : -1;
    }

    public boolean isComputerTurn() {
        return state == GameState.PLAYING && players[current] instanceof ComputerPlayer;
    }

    /** "R" or "Y": whose turn it is (used to colour the turn marker on the page). */
    public String getCurrentDisc() {
        return String.valueOf(players[current].getDisc());
    }

    /** The winning 4 cells as "r,c;r,c;r,c;r,c", or "" if nobody has won. */
    public String getWinningCells() {
        int[][] cells = null;
        if (state == GameState.PLAYER1_WON) {
            cells = board.getWinningCells(players[0].getDisc());
        } else if (state == GameState.PLAYER2_WON) {
            cells = board.getWinningCells(players[1].getDisc());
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

    /**
     * Everything the web page needs to draw, in ONE call (each call from the page to Java
     * takes time, so one call instead of twelve makes the disc drop start sooner).
     * One value per line, in this order:
     * board, lastRow, lastCol, state, currentDisc, wins, losses, draws, invalidMoves,
     * winningCells, message
     */
    public String getSnapshot() {
        return String.join("\n",
                board.toCompactString(),
                String.valueOf(board.getLastRow()),
                String.valueOf(board.getLastCol()),
                state.name(),
                getCurrentDisc(),
                String.valueOf(scoreboard.getWins()),
                String.valueOf(scoreboard.getLosses()),
                String.valueOf(scoreboard.getDraws()),
                String.valueOf(scoreboard.getInvalidMoves()),
                getWinningCells(),
                message);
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

    /** Player 1's wins (you, or Red in 2-player mode). */
    public int getWins() {
        return scoreboard.getWins();
    }

    /** Player 1's losses (computer wins, or Yellow wins in 2-player mode). */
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
        System.out.println(players[0] + "  vs  " + players[1]);
        System.out.println("Drop discs into columns 1-7. Get four in a row to win.\n");
        boolean again = true;
        while (again) {
            while (state == GameState.PLAYING) {
                System.out.println(board);
                Player player = players[current];
                boolean placed = playTurn();
                if (!placed) {
                    System.out.println("Invalid move: " + message);
                    if (!in.hasNextLine() && player instanceof HumanPlayer) {
                        return;                     // input ended (for example in a script)
                    }
                } else if (player instanceof ComputerPlayer) {
                    System.out.println("Computer drops in column " + (board.getLastCol() + 1)
                            + " - " + ((ComputerPlayer) player).getLastReason());
                }
            }
            System.out.println(board);
            System.out.println(message);
            System.out.println("Scoreboard (" + players[0].getName() + ") -> " + scoreboard + "\n");
            System.out.print("Play again? (y/n): ");
            again = in.hasNextLine() && in.nextLine().trim().toLowerCase().startsWith("y");
            if (again) {
                newGame();
            }
        }
        System.out.println("Thanks for playing! Final score -> " + scoreboard);
    }
}
