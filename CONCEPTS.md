# Where each module and OOP concept is

Every place is also marked in the code with a comment that starts `OOP CONCEPT:`.
All game logic is Java. The web page (`docs/`) only draws the board.

## Modules

| Module | Files | What it does |
|---|---|---|
| (a) Abstract Player hierarchy | [Player.java](src/connect4/player/Player.java), [HumanPlayer.java](src/connect4/player/HumanPlayer.java), [ComputerPlayer.java](src/connect4/player/ComputerPlayer.java) | abstract `Player`; a human picks by typing or clicking, the computer asks its strategy |
| (b) Board and rules | [Board.java](src/connect4/board/Board.java) | 6x7 grid, `dropDisc`, `validateMove`, `hasWon` (all 4 directions), `isDraw` |
| (c) Computer move logic | [MoveStrategy.java](src/connect4/ai/MoveStrategy.java), [SmartStrategy.java](src/connect4/ai/SmartStrategy.java) | 1. win if possible, 2. else block, 3. else best column (safe, centre, makes lines) |
| (d) Scoreboard and invalid moves | [Scoreboard.java](src/connect4/score/Scoreboard.java), [InvalidMoveException.java](src/connect4/score/InvalidMoveException.java) | wins, losses, draws, invalid moves; custom checked exception |
| Game (joins a-d) | [Game.java](src/connect4/game/Game.java), [GameState.java](src/connect4/game/GameState.java), [Analyzer.java](src/connect4/game/Analyzer.java) | turns, win/draw handling, vs-computer and 2-player modes, console game, methods the web pages call |
| main() | [Test.java](src/Test.java) | `public class Test` with `public static void main` (console game, 1 or 2 players) |
| Tests | [AllTests.java](test/AllTests.java) | 48 tests covering every module |

## OOP concepts

| Concept | Where (file : line) |
|---|---|
| **Abstraction** | `abstract class Player` - Player.java:14; abstract methods `chooseColumn`, `getType` - Player.java:37, 40 |
| **Inheritance** | `HumanPlayer extends Player` - HumanPlayer.java:19; `ComputerPlayer extends Player` - ComputerPlayer.java:17; `InvalidMoveException extends Exception` - InvalidMoveException.java:11; `super(name, disc)` calls - HumanPlayer.java:29, ComputerPlayer.java:24 |
| **Polymorphism** (overriding, run time) | `chooseColumn` overridden in HumanPlayer.java:46 and ComputerPlayer.java:37; `Player[] players` holds a HumanPlayer and either a ComputerPlayer or a second HumanPlayer (2-player mode), and `player.chooseColumn(board)` runs the right version - Game.java:37, 105; `Player second` in Test.java:32; `toString()` overrides in Player, Board, Scoreboard |
| **Polymorphism** (overloading, compile time) | two constructors each in HumanPlayer, ComputerPlayer, Board (copy constructor); three in Game |
| **Encapsulation** | private fields + getters: Player.java:16-20, Board.java:23-29 (grid changes only through `dropDisc`), Scoreboard.java:10-16 (counts only go up through `record...`), Game.java:30-41 |
| **Interface** | `interface MoveStrategy` - MoveStrategy.java:14; `SmartStrategy implements MoveStrategy` - SmartStrategy.java:20; used by ComputerPlayer (ComputerPlayer.java:19); a second implementation `ScriptedStrategy` in AllTests.java |
| **Constructors** | Player.java:28; HumanPlayer.java:28, 34 (`this(...)` chaining); ComputerPlayer.java:23, 30; Board.java:32 (default) and 38 (copy); Scoreboard.java:23; Game.java:46, 51, 58; InvalidMoveException.java:16 |
| **Static** | constants `Board.ROWS`, `COLS` - Board.java:15-18; shared counters `Player.playersCreated` - Player.java:24 and `Scoreboard.totalGamesRecorded` - Scoreboard.java:20; static methods `HumanPlayer.parseColumn`, `SmartStrategy.findWinningColumn`, `Player.getPlayersCreated`; `static void main` - Test.java:20 |
| **Exception handling** | custom checked exception - InvalidMoveException.java; `throw` in Board.validateMove - Board.java:72-78; `try/catch` in Game.playTurn - Game.java:104-111; catch `NumberFormatException` and rethrow - HumanPlayer.java:67-72 |

## How the Java runs on the web page

GitHub Pages only serves files and cannot run a Java server, so the page uses
**CheerpJ**: a Java Virtual Machine written in WebAssembly that runs our real
`connect4.jar` inside the browser. `docs/game.js` creates a Java
`connect4.game.Game` object and calls its methods (`humanMove`, `computerMove`,
`getBoardString`, ...). The JavaScript only draws what Java returns.

The **How it works** page (`docs/learn.html`) shows these same source files with every
`OOP CONCEPT` comment marked, and lets you edit small Java programs that use the game
classes: they are compiled by the real `javac` (part of CheerpJ's Java 17) in the browser.
