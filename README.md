# Connect 4: Human vs Computer (Java CCA)

**Problem statement:** Strategy Board Game with Computer Player, with move validation, win detection and a scoreboard.

**Play online:** https://krishkumarravidas.github.io/connect4-java/
&nbsp;·&nbsp; **How it works (interactive):** https://krishkumarravidas.github.io/connect4-java/learn.html

![The Connect 4 game in the browser: a blue board with red and yellow discs, mode tabs for vs Computer and 2 Players, and a score card](docs/screenshot-game.jpg)

The game logic is all Java. The web pages use [CheerpJ](https://cheerpj.com/) to run
the real `connect4.jar` in the browser; HTML/CSS/JavaScript only draw the board.
See **[CONCEPTS.md](CONCEPTS.md)** for where each module and OOP concept is in the code.

## Two ways to play

- **vs Computer**: you are red, the computer is yellow.
- **2 Players**: two people take turns on one screen (no computer). In Java this is
  just `new Game(true)`: player 2 is a `HumanPlayer` instead of a `ComputerPlayer`,
  and the game loop does not change. That is polymorphism.

## How it works page

[`learn.html`](https://krishkumarravidas.github.io/connect4-java/learn.html) explains the code interactively:

1. **What happens when you click**: each step from your click to the redraw, linked to the exact Java code.
2. **The classes and OOP concepts**: the real source files, with every `OOP CONCEPT` comment marked. Click a concept to highlight where it is used.
3. **Watch the computer think**: put discs anywhere and see how `SmartStrategy` rates every column (win? block? safe? score).
4. **Edit the code and run it**: four short Java programs (board rules, your own `Player` subclass, your own `MoveStrategy`, exceptions). They are compiled by the real `javac` inside the browser and run against `connect4.jar`.

| Watch the computer think | Edit and run Java in the browser |
|---|---|
| ![Analysis table showing the computer blocking red's three in a row](docs/screenshot-think.jpg) | ![Java code editor with the program output below it](docs/screenshot-lab.jpg) |

## Project layout

```
src/
  Test.java                         main() - console game (1 or 2 players)
  connect4/player/                  (a) Player, HumanPlayer, ComputerPlayer
  connect4/board/                   (b) Board: drop discs, validation, win/draw
  connect4/ai/                      (c) MoveStrategy (interface), SmartStrategy
  connect4/score/                   (d) Scoreboard, InvalidMoveException
  connect4/game/                    Game (joins everything), GameState, Analyzer
test/AllTests.java                  48 tests for every module
docs/                               web pages for GitHub Pages
  index.html, game.js, style.css      the game
  learn.html, learn.js, learn.css     the How it works page
  connect4.jar, code/                 built by build.ps1 (the jar and a copy of src/)
build.ps1                           compile + test + build the jar + copy sources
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
the computer's win/block/safe moves, 2-player games, full games (win, loss, draw) and
200 games against a random player with no invalid computer moves.

---
Built with CheerpJ (free for educational use).
