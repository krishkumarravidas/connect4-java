package connect4.player;

import connect4.board.Board;
import connect4.score.InvalidMoveException;

/**
 * MODULE (a): Abstract Player hierarchy.
 *
 * OOP CONCEPT: ABSTRACTION
 * Player says WHAT every player can do (choose a column) but not HOW.
 * HumanPlayer and ComputerPlayer each decide HOW in their own way.
 * You cannot write "new Player(...)" because the class is abstract.
 */
public abstract class Player {

    // OOP CONCEPT: ENCAPSULATION
    // The fields are private. Other classes read them only through getters,
    // so nobody can change a player's name or disc from outside.
    private final String name;
    private final char disc;

    // OOP CONCEPT: STATIC
    // One counter shared by ALL Player objects (it belongs to the class, not to one object).
    private static int playersCreated = 0;

    // OOP CONCEPT: CONSTRUCTOR
    // Runs when a HumanPlayer or ComputerPlayer is created (through super(...)).
    protected Player(String name, char disc) {
        this.name = name;
        this.disc = disc;
        playersCreated++;
    }

    // OOP CONCEPT: ABSTRACTION + POLYMORPHISM
    // An abstract method has no body here. Each subclass MUST override it.
    // Game calls player.chooseColumn(board) without knowing which kind of player it is.
    public abstract int chooseColumn(Board board) throws InvalidMoveException;

    // Another abstract method: each subclass describes its own type.
    public abstract String getType();

    // Getters (ENCAPSULATION)
    public String getName() {
        return name;
    }

    public char getDisc() {
        return disc;
    }

    // STATIC method: called on the class, e.g. Player.getPlayersCreated()
    public static int getPlayersCreated() {
        return playersCreated;
    }

    // POLYMORPHISM (method overriding): overrides Object.toString()
    @Override
    public String toString() {
        return name + " (" + getType() + ", disc " + disc + ")";
    }
}
