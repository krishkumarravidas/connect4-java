package connect4.score;

/**
 * MODULE (d): Scoreboard.
 * Counts wins, losses and draws (from the human player's point of view)
 * and how many invalid moves were rejected.
 */
public class Scoreboard {

    // OOP CONCEPT: ENCAPSULATION
    // The counts are private. They can only go UP through the record methods,
    // so nobody can set "wins = 100" from outside.
    private int wins;
    private int losses;
    private int draws;
    private int invalidMoves;

    // OOP CONCEPT: STATIC
    // Counts games across ALL Scoreboard objects (shared by the class).
    private static int totalGamesRecorded = 0;

    // OOP CONCEPT: CONSTRUCTOR - a new scoreboard starts at zero.
    public Scoreboard() {
        reset();
    }

    public void recordWin() {
        wins++;
        totalGamesRecorded++;
    }

    public void recordLoss() {
        losses++;
        totalGamesRecorded++;
    }

    public void recordDraw() {
        draws++;
        totalGamesRecorded++;
    }

    public void recordInvalidMove() {
        invalidMoves++;
    }

    public final void reset() {
        wins = 0;
        losses = 0;
        draws = 0;
        invalidMoves = 0;
    }

    // Getters (ENCAPSULATION)
    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public int getDraws() {
        return draws;
    }

    public int getInvalidMoves() {
        return invalidMoves;
    }

    public int getGamesPlayed() {
        return wins + losses + draws;
    }

    public static int getTotalGamesRecorded() {
        return totalGamesRecorded;
    }

    // POLYMORPHISM (overriding Object.toString)
    @Override
    public String toString() {
        return "Wins: " + wins + " | Losses: " + losses + " | Draws: " + draws
                + " | Invalid moves: " + invalidMoves;
    }
}
