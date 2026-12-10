import connect4.ai.MoveStrategy;
import connect4.ai.SmartStrategy;
import connect4.board.Board;
import connect4.game.Game;
import connect4.game.GameState;
import connect4.player.ComputerPlayer;
import connect4.player.HumanPlayer;
import connect4.player.Player;
import connect4.score.InvalidMoveException;
import connect4.score.Scoreboard;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Tests for every module. Plain Java, no libraries needed.
 *
 *   javac -d out src/connect4/*&#47;*.java src/Test.java test/AllTests.java
 *   java -cp out AllTests
 *
 * Prints PASS/FAIL for each test and exits with code 1 if anything fails.
 */
public class AllTests {

    private static int passed = 0;
    private static int failed = 0;

    // ---------- tiny test helpers ----------

    interface TestCase {
        void run() throws Exception;
    }

    static void test(String name, TestCase t) {
        try {
            t.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable e) {
            failed++;
            System.out.println("FAIL  " + name + "  ->  " + e);
        }
    }

    static void check(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError(what);
        }
    }

    static void equal(Object expected, Object actual, String what) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(what + ": expected " + expected + " but got " + actual);
        }
    }

    /** Runs code that MUST throw InvalidMoveException; returns the message. */
    static String expectInvalid(TestCase t) throws Exception {
        try {
            t.run();
        } catch (InvalidMoveException e) {
            return e.getMessage();
        }
        throw new AssertionError("expected InvalidMoveException");
    }

    /**
     * Builds a board from rows written top to bottom ('.' = empty).
     * Discs are dropped column by column from the bottom up, so gravity is respected.
     */
    static Board boardFrom(String... rows) throws InvalidMoveException {
        Board b = new Board();
        for (int c = 0; c < Board.COLS; c++) {
            for (int r = Board.ROWS - 1; r >= 0; r--) {
                char ch = rows[r].charAt(c);
                if (ch != '.') {
                    b.dropDisc(c, ch);
                }
            }
        }
        return b;
    }

    /** A strategy that plays a fixed list of columns. Shows that ANY MoveStrategy can be plugged in. */
    static class ScriptedStrategy implements MoveStrategy {
        private final int[] cols;
        private int i = 0;

        ScriptedStrategy(int... cols) {
            this.cols = cols;
        }

        @Override
        public int chooseColumn(Board board, char me, char opponent) {
            return cols[i++];
        }

        @Override
        public String getLastReason() {
            return "scripted";
        }
    }

    // A full board with NO four in a row anywhere (rows alternate between A and B).
    static final String A = "RRYYRRY";
    static final String B = "YYRRYYR";
    static final String[] DRAW_PATTERN = { A, B, A, B, A, B };

    public static void main(String[] args) {
        System.out.println("===== Module (b): Board and rules =====");
        boardTests();
        System.out.println("\n===== Module (d): Scoreboard and invalid moves =====");
        scoreAndInvalidTests();
        System.out.println("\n===== Module (a): Player hierarchy =====");
        playerTests();
        System.out.println("\n===== Module (c): Computer move logic =====");
        computerTests();
        System.out.println("\n===== Full games =====");
        fullGameTests();

        System.out.println("\n" + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ======================================================================
    static void boardTests() {
        test("new board is empty", () -> {
            Board b = new Board();
            for (int r = 0; r < Board.ROWS; r++)
                for (int c = 0; c < Board.COLS; c++)
                    equal(Board.EMPTY, b.getCell(r, c), "cell " + r + "," + c);
            equal(0, b.getMovesMade(), "moves");
        });

        test("disc falls to the bottom row", () -> {
            Board b = new Board();
            equal(5, b.dropDisc(3, 'R'), "landing row");
            equal('R', b.getCell(5, 3), "cell");
        });

        test("discs stack on top of each other", () -> {
            Board b = new Board();
            b.dropDisc(0, 'R');
            b.dropDisc(0, 'Y');
            equal(3, b.dropDisc(0, 'R'), "third disc row");
            equal('Y', b.getCell(4, 0), "second disc");
        });

        test("win: horizontal (bottom row)", () -> {
            Board b = boardFrom(".......", ".......", ".......", ".......", "YYY....", "RRRR...");
            check(b.hasWon('R'), "R should win");
            check(!b.hasWon('Y'), "Y should not win");
        });

        test("win: horizontal at the right edge", () -> {
            Board b = boardFrom(".......", ".......", ".......", ".......", "...RRR.", "...YYYY");
            check(b.hasWon('Y'), "Y should win");
        });

        test("win: vertical", () -> {
            Board b = boardFrom(".......", ".......", "..Y....", "..Y.R..", "..Y.R..", "..Y.R..");
            check(b.hasWon('Y'), "Y should win");
            check(!b.hasWon('R'), "three R is not a win");
        });

        test("win: diagonal going up to the right ( / )", () -> {
            Board b = boardFrom(".......", ".......", "...R...", "..RY...", ".RYY...", "RYYR...");
            check(b.hasWon('R'), "R should win");
            int[][] cells = b.getWinningCells('R');
            equal(4, cells.length, "winning cells");
            equal("2,3", cells[0][0] + "," + cells[0][1], "top cell of the line");
            equal("5,0", cells[3][0] + "," + cells[3][1], "bottom cell of the line");
        });

        test("win: diagonal going down to the right ( \\ )", () -> {
            Board b = boardFrom(".......", ".......", "...Y...", "...RY..", "...RRY.", "...RRRY");
            check(b.hasWon('Y'), "Y should win");
        });

        test("win: diagonal in the top corner", () -> {
            Board b = boardFrom("Y......", "RY.....", "RRY....", "YRRY...", "RYRY...", "YRYY...");
            check(b.hasWon('Y'), "Y should win");
        });

        test("no false win with three in a row or a broken line", () -> {
            Board b = boardFrom(".......", ".......", ".......", ".......", ".......", "RRR.RRR");
            check(!b.hasWon('R'), "RRR.RRR is not a win");
        });

        test("winning cells are the right four", () -> {
            Board b = boardFrom(".......", ".......", ".......", ".......", ".......", ".RRRR..");
            int[][] cells = b.getWinningCells('R');
            for (int k = 0; k < 4; k++) {
                equal(5, cells[k][0], "row");
                equal(k + 1, cells[k][1], "col");
            }
        });

        test("draw: full board with no winner", () -> {
            Board b = boardFrom(DRAW_PATTERN);
            check(b.isFull(), "board full");
            check(!b.hasWon('R') && !b.hasWon('Y'), "nobody won");
            check(b.isDraw('R', 'Y'), "draw");
        });

        test("not a draw while cells are empty", () -> {
            Board b = boardFrom(".......", ".......", ".......", ".......", ".......", "RYRYRYR");
            check(!b.isDraw('R', 'Y'), "not a draw");
        });

        test("full column is rejected", () -> {
            Board b = new Board();
            for (int i = 0; i < Board.ROWS; i++) b.dropDisc(2, i % 2 == 0 ? 'R' : 'Y');
            check(!b.isValidMove(2), "column 3 is full");
            String msg = expectInvalid(() -> b.dropDisc(2, 'R'));
            check(msg.contains("full"), "message mentions full: " + msg);
            equal(6, b.getMovesMade(), "board unchanged");
        });

        test("columns outside 1-7 are rejected", () -> {
            Board b = new Board();
            check(expectInvalid(() -> b.dropDisc(-1, 'R')).contains("does not exist"), "column 0");
            check(expectInvalid(() -> b.dropDisc(7, 'R')).contains("does not exist"), "column 8");
            check(!b.isValidMove(7), "isValidMove(7)");
        });

        test("copy constructor makes an independent board", () -> {
            Board a = new Board();
            a.dropDisc(3, 'R');
            Board copy = new Board(a);
            copy.dropDisc(3, 'Y');
            equal(1, a.getMovesMade(), "original unchanged");
            equal(2, copy.getMovesMade(), "copy changed");
        });
    }

    // ======================================================================
    static void scoreAndInvalidTests() {
        test("scoreboard counts wins, losses, draws and invalid moves", () -> {
            Scoreboard s = new Scoreboard();
            s.recordWin();
            s.recordWin();
            s.recordLoss();
            s.recordDraw();
            s.recordInvalidMove();
            equal(2, s.getWins(), "wins");
            equal(1, s.getLosses(), "losses");
            equal(1, s.getDraws(), "draws");
            equal(1, s.getInvalidMoves(), "invalid");
            equal(4, s.getGamesPlayed(), "games");
            equal("Wins: 2 | Losses: 1 | Draws: 1 | Invalid moves: 1", s.toString(), "toString");
        });

        test("scoreboard reset and static total", () -> {
            int before = Scoreboard.getTotalGamesRecorded();
            Scoreboard s = new Scoreboard();
            s.recordWin();
            s.reset();
            equal(0, s.getWins(), "wins after reset");
            equal(before + 1, Scoreboard.getTotalGamesRecorded(), "static total keeps counting");
        });

        test("InvalidMoveException is a checked Exception with a message", () -> {
            Exception e = new InvalidMoveException("bad");
            equal("bad", e.getMessage(), "message");
        });

        test("typed input: '4' means column index 3", () -> {
            equal(3, HumanPlayer.parseColumn(" 4 "), "parsed");
        });

        test("typed input: letters are rejected", () -> {
            check(expectInvalid(() -> HumanPlayer.parseColumn("abc")).contains("not a number"), "abc");
            expectInvalid(() -> HumanPlayer.parseColumn(""));
            expectInvalid(() -> HumanPlayer.parseColumn("4.5"));
        });

        test("game rejects column 9 and counts it", () -> {
            Game g = new Game();
            check(!g.humanMove(8), "move rejected");
            check(g.getMessage().contains("does not exist"), g.getMessage());
            equal(1, g.getInvalidMoves(), "invalid count");
            check(!g.isComputerTurn(), "still the human's turn");
            equal(0, g.getBoard().getMovesMade(), "board unchanged");
        });

        test("game rejects a full column", () -> {
            Game g = new Game(new HumanPlayer("H", 'R'),
                    new ComputerPlayer("C", 'Y', 'R', new ScriptedStrategy(0, 0, 0)));
            for (int i = 0; i < 3; i++) {
                check(g.humanMove(0), "human move " + i);
                equal(0, g.computerMove(), "computer move " + i);
            }
            check(!g.humanMove(0), "seventh disc rejected");
            check(g.getMessage().contains("full"), g.getMessage());
            equal(1, g.getInvalidMoves(), "invalid count");
        });

        test("game rejects a move on the computer's turn", () -> {
            Game g = new Game();
            g.humanMove(3);
            check(g.isComputerTurn(), "computer's turn");
            check(!g.humanMove(2), "rejected");
            check(g.getMessage().contains("Wait"), g.getMessage());
        });

        test("game rejects moves after the game is over", () -> {
            Game g = new Game(new HumanPlayer("H", 'R'),
                    new ComputerPlayer("C", 'Y', 'R', new ScriptedStrategy(6, 6, 6)));
            for (int i = 0; i < 3; i++) { g.humanMove(0); g.computerMove(); }
            g.humanMove(0);                              // 4th R in column 1 -> win
            equal(GameState.PLAYER1_WON, g.getState(), "state");
            check(!g.humanMove(1), "no more moves");
            equal(-1, g.computerMove(), "computer cannot move");
        });
    }

    // ======================================================================
    static void playerTests() {
        test("abstract Player reference holds both kinds (polymorphism)", () -> {
            Player[] players = { new HumanPlayer("Asha", 'R'), new ComputerPlayer("CPU", 'Y', 'R') };
            equal("Human", players[0].getType(), "human type");
            equal("Computer", players[1].getType(), "computer type");
            equal("Asha (Human, disc R)", players[0].toString(), "toString");
            equal('Y', players[1].getDisc(), "disc");
        });

        test("static player counter goes up with each new player", () -> {
            int before = Player.getPlayersCreated();
            new HumanPlayer("A", 'R');
            new ComputerPlayer("B", 'Y', 'R');
            equal(before + 2, Player.getPlayersCreated(), "count");
        });

        test("web human uses the clicked column once", () -> {
            HumanPlayer h = new HumanPlayer("A", 'R');
            h.setNextMove(5);
            equal(5, h.chooseColumn(new Board()), "clicked column");
            expectInvalid(() -> h.chooseColumn(new Board()));   // no new click
        });

        test("console human reads typed columns", () -> {
            HumanPlayer h = new HumanPlayer("A", 'R', new java.util.Scanner("7\nxyz\n"));
            equal(6, h.chooseColumn(new Board()), "typed 7");
            expectInvalid(() -> h.chooseColumn(new Board()));   // typed xyz
            expectInvalid(() -> h.chooseColumn(new Board()));   // no more input
        });

        test("computer player asks its strategy (interface)", () -> {
            Player p = new ComputerPlayer("C", 'Y', 'R', new ScriptedStrategy(4));
            equal(4, p.chooseColumn(new Board()), "scripted column");
        });
    }

    // ======================================================================
    static void computerTests() {
        SmartStrategy ai = new SmartStrategy();

        test("first move on an empty board is the centre column", () -> {
            equal(3, ai.chooseColumn(new Board(), 'Y', 'R'), "column");
        });

        test("WIN: completes its own horizontal four", () -> {
            Board b = boardFrom(".......", ".......", ".......", ".......", "RR.....", "YYY.R..");
            equal(3, ai.chooseColumn(b, 'Y', 'R'), "column");
            check(ai.getLastReason().startsWith("Winning"), ai.getLastReason());
        });

        test("WIN: completes its own vertical four", () -> {
            Board b2 = boardFrom(".......", ".......", ".......", ".....Y.", "R....Y.", "RR...Y.");
            equal(5, ai.chooseColumn(b2, 'Y', 'R'), "column");
        });

        test("WIN: completes a diagonal four", () -> {
            // Y at (5,0),(4,1),(3,2) needs (2,3): the next free cell in column 4.
            Board c = boardFrom(".......", ".......", ".......", "..YR...", ".YRR...", "YRRY...");
            equal(3, ai.chooseColumn(c, 'Y', 'R'), "column");
            check(ai.getLastReason().startsWith("Winning"), ai.getLastReason());
        });

        test("BLOCK: stops the human's horizontal four", () -> {
            Board b = boardFrom(".......", ".......", ".......", ".......", ".......", ".RRR.Y.");
            int col = ai.chooseColumn(b, 'Y', 'R');
            check(col == 0 || col == 4, "blocks at column 1 or 5, got " + (col + 1));
            check(ai.getLastReason().startsWith("Blocking"), ai.getLastReason());
        });

        test("BLOCK: stops the human's vertical four", () -> {
            Board b = boardFrom(".......", ".......", ".......", "R......", "R.....Y", "R.....Y");
            equal(0, ai.chooseColumn(b, 'Y', 'R'), "column");
        });

        test("BLOCK: stops the human's diagonal four", () -> {
            Board b = boardFrom(".......", ".......", ".......", "..RY...", ".RYY...", "RYYR...");
            equal(3, ai.chooseColumn(b, 'Y', 'R'), "column");
            check(ai.getLastReason().startsWith("Blocking"), ai.getLastReason());
        });

        test("WIN beats BLOCK when both are possible", () -> {
            Board c = boardFrom(".......", ".......", ".......", "Y.....R", "Y.....R", "Y.....R");
            equal(0, ai.chooseColumn(c, 'Y', 'R'), "takes its own win in column 1, not the block in column 7");
        });

        test("GOOD: does not give the human a winning spot", () -> {
            // If the computer plays column 4, the human wins on top of it.
            Board b = boardFrom(".......", ".......", ".......", ".......", "RRR....", "YYR..YY");
            int col = ai.chooseColumn(b, 'Y', 'R');
            check(col != 3, "should avoid column 4, got " + (col + 1));
        });

        test("Analyzer explains a block (used by the How it works page)", () -> {
            connect4.game.Analyzer a = new connect4.game.Analyzer();
            for (int c = 1; c <= 3; c++) check(a.drop(c, false), "red " + c);
            check(a.drop(6, true), "yellow");
            String[] lines = a.analyse().split("\n");
            equal(7, lines.length, "one line per column");
            equal("1,true,false,true,false,", lines[0].substring(0, lines[0].lastIndexOf(',') + 1), "column 1 blocks, but red still wins at column 5");
            int choice = a.computerChoice();
            check(choice == 1 || choice == 5, "blocks at 1 or 5, got " + choice);
            check(a.getReason().startsWith("Blocking"), a.getReason());
            for (int i = 0; i < 6; i++) a.drop(0, i % 2 == 0);
            check(!a.drop(0, true), "full column rejected");
            check(a.getMessage().contains("full"), a.getMessage());
        });

        test("never chooses a full column", () -> {
            // Columns 1-6 are full (taken from the draw pattern), only column 7 is open.
            String[] rows = new String[Board.ROWS];
            for (int r = 0; r < Board.ROWS; r++) rows[r] = DRAW_PATTERN[r].substring(0, 6) + ".";
            Board b = boardFrom(rows);
            equal(6, ai.chooseColumn(b, 'Y', 'R'), "only open column");
        });
    }

    // ======================================================================
    static void fullGameTests() {
        test("full game: human wins and the scoreboard records it", () -> {
            Game g = new Game(new HumanPlayer("H", 'R'),
                    new ComputerPlayer("C", 'Y', 'R', new ScriptedStrategy(0, 0, 0)));
            int[] humanCols = { 1, 2, 3, 4 };
            for (int i = 0; i < humanCols.length && g.getState() == GameState.PLAYING; i++) {
                check(g.humanMove(humanCols[i]), "human move");
                g.computerMove();
            }
            equal(GameState.PLAYER1_WON, g.getState(), "state");
            equal(1, g.getWins(), "wins");
            equal("5,1;5,2;5,3;5,4", g.getWinningCells(), "winning cells");
        });

        test("full game: smart computer beats a careless human", () -> {
            Game g = new Game();
            // Human always plays column 1 unless it is full.
            while (g.getState() == GameState.PLAYING) {
                if (g.isComputerTurn()) {
                    check(g.computerMove() >= 0, "computer move");
                } else {
                    int col = 0;
                    while (!g.getBoard().isValidMove(col)) col++;
                    g.humanMove(col);
                }
            }
            equal(GameState.PLAYER2_WON, g.getState(), "state");
            equal(1, g.getLosses(), "losses");
        });

        test("full game: draw is detected and recorded", () -> {
            int[] order = drawOrder();
            check(order != null, "found a move order for the draw pattern");
            List<Integer> humanCols = new ArrayList<>();
            List<Integer> compCols = new ArrayList<>();
            for (int i = 0; i < order.length; i++) (i % 2 == 0 ? humanCols : compCols).add(order[i]);
            int[] script = compCols.stream().mapToInt(Integer::intValue).toArray();
            Game g = new Game(new HumanPlayer("H", 'R'), new ComputerPlayer("C", 'Y', 'R', new ScriptedStrategy(script)));
            for (int col : humanCols) {
                check(g.humanMove(col), "human move " + col);
                g.computerMove();
            }
            equal(GameState.DRAW, g.getState(), "state");
            equal(1, g.getDraws(), "draws");
            equal("", g.getWinningCells(), "no winning cells");
        });

        test("snapshot gives the page the whole state in one string", () -> {
            Game g = new Game(true);
            g.humanMove(3);
            String[] parts = g.getSnapshot().split("\n", -1);
            equal(11, parts.length, "eleven values");
            equal(g.getBoardString(), parts[0], "board");
            equal("5", parts[1], "last row");
            equal("3", parts[2], "last column");
            equal("PLAYING", parts[3], "state");
            equal("Y", parts[4], "Yellow to move");
            equal("0", parts[8], "invalid moves");
            equal("", parts[9], "no winning cells yet");
            equal("Yellow to move.", parts[10], "message");
        });

        test("new game keeps the score and swaps who starts", () -> {
            Game g = new Game();
            check(!g.isComputerTurn(), "human starts game 1");
            g.newGame();
            check(g.isComputerTurn(), "computer starts game 2");
            equal(0, g.getBoard().getMovesMade(), "board cleared");
        });

        test("2-player mode: Red and Yellow take turns, Yellow can win", () -> {
            Game g = new Game(true);
            check(g.isTwoPlayer(), "two players");
            check(!g.isComputerTurn(), "no computer");
            equal("R", g.getCurrentDisc(), "Red starts");
            int[] cols = { 0, 1, 0, 1, 0, 1, 6, 1 };            // Yellow stacks four in column 2
            for (int col : cols) check(g.humanMove(col), "move " + col);
            equal(GameState.PLAYER2_WON, g.getState(), "state");
            equal("Yellow wins! Four in a row.", g.getMessage(), "message");
            equal(1, g.getLosses(), "Yellow's win is recorded");
            equal(-1, g.computerMove(), "there is no computer");
        });

        test("2-player mode: wrong column is rejected for either player", () -> {
            Game g = new Game(true);
            g.humanMove(3);
            equal("Y", g.getCurrentDisc(), "Yellow's turn");
            check(!g.humanMove(-1), "rejected");
            equal("Y", g.getCurrentDisc(), "still Yellow's turn");
            equal(1, g.getInvalidMoves(), "counted");
        });

        test("200 games vs a random human: computer never makes an invalid move", () -> {
            Random rnd = new Random(42);
            Game g = new Game();
            for (int game = 0; game < 200; game++) {
                while (g.getState() == GameState.PLAYING) {
                    if (g.isComputerTurn()) {
                        check(g.computerMove() >= 0, "computer move");
                    } else {
                        g.humanMove(rnd.nextInt(Board.COLS));     // may hit a full column: rejected
                    }
                }
                g.newGame();
            }
            Scoreboard s = g.getScoreboard();
            equal(200, s.getGamesPlayed(), "games recorded");
            check(s.getLosses() > 180, "computer should win most games, losses=" + s.getLosses());
            System.out.println("      (random human: " + s + ")");
        });
    }

    /** Finds an R/Y alternating move order (R first) that builds DRAW_PATTERN. */
    static int[] drawOrder() {
        int[] order = new int[42];
        return search(new int[Board.COLS], 0, order) ? order : null;
    }

    static boolean search(int[] height, int move, int[] order) {
        if (move == 42) return true;
        char disc = move % 2 == 0 ? 'R' : 'Y';
        for (int c = 0; c < Board.COLS; c++) {
            if (height[c] < Board.ROWS && DRAW_PATTERN[Board.ROWS - 1 - height[c]].charAt(c) == disc) {
                height[c]++;
                order[move] = c;
                if (search(height, move + 1, order)) return true;
                height[c]--;
            }
        }
        return false;
    }
}
