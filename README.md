# Connect 4: Human vs Computer (Java CCA)

**Problem statement:** Strategy Board Game with Computer Player, with move validation, win detection and a scoreboard.

**Play online:** https://krishkumarravidas.github.io/connect4-java/

The game logic is all Java. The web page uses [CheerpJ](https://cheerpj.com/) to run
the real `connect4.jar` in the browser, and HTML/CSS/JavaScript only draw the board.
See **[CONCEPTS.md](CONCEPTS.md)** for where each module and OOP concept is in the code.

## Project layout

```
src/
  Test.java                         main() - console game
  connect4/player/                  (a) Player, HumanPlayer, ComputerPlayer
  connect4/board/                   (b) Board: drop discs, validation, win/draw
  connect4/ai/                      (c) MoveStrategy (interface), SmartStrategy
  connect4/score/                   (d) Scoreboard, InvalidMoveException
  connect4/game/                    Game (joins everything), GameState
test/AllTests.java                  45 tests for every module
docs/                               web page for GitHub Pages (+ built connect4.jar)
build.ps1                           compile + test + build the jar
serve.py                            local web server for docs/
```

## Run it

You need a JDK (11 or newer).

**Console game + tests (Windows PowerShell):**

```powershell
.\build.ps1 play
```

**Or by hand (any OS):**

```
javac --release 11 -d out src/Test.java src/connect4/*/*.java test/AllTests.java
java -cp out AllTests      # run the tests
java -cp out Test          # play in the console
```

**Web version on your computer:** run `python serve.py`, then open http://localhost:8080/.
(CheerpJ needs a server that supports HTTP Range requests, which `serve.py` does.
Opening `index.html` straight from disk will not work.)

## The computer player

1. **Win** if it can complete four in a row now.
2. Else **block** a column where you would win next move.
3. Else pick a **good column**: one that does not give you a winning spot on top,
   that builds lines of 2-3 with space to grow, and the centre on ties.

## Tests

`AllTests` checks: wins in all four directions (horizontal, vertical, both diagonals,
edges and corners), draw on a full board, full column, columns outside 1-7, typed letters,
moves on the wrong turn or after the game ends, the scoreboard, the player hierarchy,
the computer's win/block/safe moves, full games (win, loss, draw) and 200 games
against a random player with no invalid computer moves.

---
Built with CheerpJ (free for educational use).
