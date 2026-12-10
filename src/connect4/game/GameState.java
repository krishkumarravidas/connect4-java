package connect4.game;

/**
 * The possible states of one game. (An enum is a fixed set of named constants.)
 * Player 1 always has the red discs, player 2 the yellow discs.
 */
public enum GameState {
    PLAYING,
    PLAYER1_WON,
    PLAYER2_WON,
    DRAW
}
