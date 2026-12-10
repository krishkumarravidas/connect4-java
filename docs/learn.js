// "How it works" page. SCREEN ONLY: it shows the Java files, asks the Java
// Analyzer class for the computer's reasoning, and compiles/runs the lab code
// with the real javac through CheerpJ. No game logic is written here.

const $ = (id) => document.getElementById(id);
const folder = location.pathname.replace(/[^/]*$/, "");
const JAR = "/app" + folder + "connect4.jar";

// =====================================================================
// Java syntax highlighting (display only)
// =====================================================================
const KEYWORDS = new Set((
  "abstract boolean break byte case catch char class const continue default do double else enum " +
  "extends final finally float for if implements import instanceof int interface long new null " +
  "package private protected public return short static super switch this throw throws true false " +
  "try void while var let function async await of in"
).split(" "));

function escapeHtml(s) {
  return s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
}

const TOKEN = /(\/\/[^\n]*|\/\*[\s\S]*?(?:\*\/|$))|("(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*')|(@\w+)|\b(\d+[LlFfDd]?)\b|\b([A-Za-z_]\w*)\b/g;

/** Returns one HTML string per source line. */
function highlightLines(src) {
  const lines = [""];
  const push = (text, cls) => {
    const parts = text.split("\n");
    parts.forEach((part, i) => {
      if (i > 0) lines.push("");
      // In a comment, only the line that says "OOP CONCEPT" gets the concept colour.
      const c = cls === "comment" ? (part.includes("OOP CONCEPT") ? "t-com t-concept" : "t-com") : cls;
      if (part) lines[lines.length - 1] += c ? `<span class="${c}">${escapeHtml(part)}</span>` : escapeHtml(part);
    });
  };
  let last = 0;
  for (const m of src.matchAll(TOKEN)) {
    push(src.slice(last, m.index), "");
    if (m[1]) push(m[1], "comment");
    else if (m[2]) push(m[2], "t-str");
    else if (m[3]) push(m[3], "t-ann");
    else if (m[4]) push(m[4], "t-num");
    else if (KEYWORDS.has(m[5])) push(m[5], "t-kw");
    else if (/^[A-Z]/.test(m[5])) push(m[5], "t-type");
    else push(m[5], "");
    last = m.index + m[0].length;
  }
  push(src.slice(last), "");
  return lines;
}

// =====================================================================
// The files and what each one is for
// =====================================================================
const FILES = [
  { path: "code/connect4/player/Player.java", module: "a", name: "Player",
    note: "The <strong>abstract</strong> parent of every player. It stores the name and disc colour (private, with getters) and declares <code>chooseColumn()</code> without a body, so each kind of player must write its own." },
  { path: "code/connect4/player/HumanPlayer.java", module: "a", name: "HumanPlayer", rel: "extends Player",
    note: "A person. On the console it reads the typed column with a <code>Scanner</code>; on the web page the clicked column is passed in with <code>setNextMove()</code>. Typed text that is not a number becomes an <code>InvalidMoveException</code>." },
  { path: "code/connect4/player/ComputerPlayer.java", module: "a", name: "ComputerPlayer", rel: "extends Player",
    note: "The computer. It does not think by itself: it <em>has a</em> <code>MoveStrategy</code> and asks it for a column. Any class that implements the interface can be plugged in." },
  { path: "code/connect4/board/Board.java", module: "b", name: "Board",
    note: "The 6&times;7 grid and all the rules. <code>dropDisc()</code> lets a disc fall to the lowest empty row, <code>validateMove()</code> throws for a bad column, <code>getWinningCells()</code> looks for four in a row in 4 directions, and <code>isDraw()</code> checks for a full board." },
  { path: "code/connect4/ai/MoveStrategy.java", module: "c", name: "MoveStrategy", rel: "interface",
    note: "An <strong>interface</strong>: just the method headings a computer brain must have. <code>SmartStrategy</code> implements it, and in the lab below you can write your own." },
  { path: "code/connect4/ai/SmartStrategy.java", module: "c", name: "SmartStrategy", rel: "implements MoveStrategy",
    note: "The computer's thinking, in order: <strong>win</strong> if possible, else <strong>block</strong>, else the best <strong>safe</strong> column by score. It tries each move on a <em>copy</em> of the board (copy constructor), so the real board never changes while it thinks." },
  { path: "code/connect4/score/Scoreboard.java", module: "d", name: "Scoreboard",
    note: "Counts wins, losses, draws and invalid moves. The counts are private and can only go up through the <code>record...()</code> methods. A <strong>static</strong> counter is shared by every scoreboard." },
  { path: "code/connect4/score/InvalidMoveException.java", module: "d", name: "InvalidMoveException", rel: "extends Exception",
    note: "Our own <strong>checked exception</strong>. Thrown for a full column, a column outside 1&ndash;7, or text that is not a number; caught in <code>Game.playTurn()</code> so the same player can try again." },
  { path: "code/connect4/game/Game.java", module: "g", name: "Game",
    note: "Joins everything. It keeps both players in one <code>Player[]</code> array and calls <code>chooseColumn()</code> without knowing which kind of player it is (<strong>polymorphism</strong>). Also has the methods the web page calls, and the console game loop." },
  { path: "code/connect4/game/GameState.java", module: "g", name: "GameState", rel: "enum",
    note: "A fixed list of states: playing, player 1 won, player 2 won, draw." },
  { path: "code/connect4/game/Analyzer.java", module: "g", name: "Analyzer",
    note: "Used by section 3 of this page. It lets you place discs freely and reports, for every column, what <code>SmartStrategy</code> thinks of it." },
  { path: "code/Test.java", module: "g", name: "Test", rel: "main()",
    note: "<code>public class Test</code> holds <code>public static void main()</code>. It asks for 1 or 2 players, creates the objects and starts the console game." },
  { path: "game.js", module: "web", name: "game.js", rel: "JavaScript - screen only",
    note: "The only JavaScript in the game. It loads <code>connect4.jar</code> with CheerpJ, creates a Java <code>Game</code> object and calls its methods. It draws what Java returns and makes no decisions itself." },
];

const MODULES = [
  { id: "a", title: "(a) Players", text: "Abstract Player hierarchy" },
  { id: "b", title: "(b) Board & rules", text: "Dropping discs, validation, win and draw" },
  { id: "c", title: "(c) Computer logic", text: "Win, else block, else a good column" },
  { id: "d", title: "(d) Score & errors", text: "Scoreboard and the custom exception" },
];

const CONCEPTS = [
  ["ABSTRACTION", "Abstraction"], ["INHERITANCE", "Inheritance"], ["POLYMORPHISM", "Polymorphism"],
  ["ENCAPSULATION", "Encapsulation"], ["INTERFACE", "Interface"], ["CONSTRUCTOR", "Constructors"],
  ["STATIC", "Static"], ["EXCEPTION", "Exception handling"],
];

const sources = {};          // path -> source text
const conceptHits = {};      // concept key -> [{path, line}]
let currentPath = null;
let activeConcept = null;

async function loadSources() {
  await Promise.all(FILES.map(async (f) => {
    const res = await fetch(f.path);
    sources[f.path] = res.ok ? await res.text() : "// Could not load " + f.path;
  }));
  // Find every "OOP CONCEPT:" comment and record which concepts it names.
  for (const [key] of CONCEPTS) conceptHits[key] = [];
  for (const f of FILES) {
    sources[f.path].split("\n").forEach((text, i) => {
      const at = text.indexOf("OOP CONCEPT");
      if (at < 0) return;
      const tail = text.slice(at).toUpperCase();
      for (const [key] of CONCEPTS) if (tail.includes(key)) conceptHits[key].push({ path: f.path, line: i + 1 });
    });
  }
}

/** Line number (1-based) of the first line containing text, or 1. */
function findLine(path, text) {
  const i = sources[path].split("\n").findIndex((l) => l.includes(text));
  return i >= 0 ? i + 1 : 1;
}

// =====================================================================
// Code viewer
// =====================================================================
function showFile(path, jumpTo) {
  const file = FILES.find((f) => f.path === path);
  if (currentPath !== path) {
    currentPath = path;
    const lines = highlightLines(sources[path]);
    $("code").innerHTML = lines.map((html, i) =>
      `<div class="line" id="L${i + 1}"><span class="n">${i + 1}</span><span>${html || " "}</span></div>`).join("");
    $("viewerFile").textContent = path.replace(/^code\//, "src/").replace(/^game\.js$/, "docs/game.js");
    const mod = MODULES.find((m) => m.id === file.module);
    $("viewerModule").textContent = mod ? "Module " + mod.title : (file.module === "web" ? "Web page" : "Game");
    renderNotes(file);
    document.querySelectorAll(".chip").forEach((c) => c.classList.toggle("active", c.dataset.path === path));
  }
  markConcept();
  if (jumpTo) {
    const el = $("L" + jumpTo);
    if (el) {
      const box = $("code");
      box.scrollTop = el.offsetTop - box.clientHeight / 3;
      el.classList.remove("flash"); void el.offsetWidth; el.classList.add("flash");
    }
  }
}

function renderNotes(file) {
  const found = CONCEPTS
    .map(([key, label]) => [label, conceptHits[key].filter((h) => h.path === file.path)])
    .filter(([, hits]) => hits.length);
  $("notes").innerHTML =
    `<h4>${escapeHtml(file.name)}</h4><p>${file.note}</p>` +
    (found.length
      ? `<h4>OOP concepts in this file</h4><ul>${found.map(([label, hits]) =>
          `<li>${label}: ${hits.map((h) => `<button class="jump" data-line="${h.line}">line ${h.line}</button>`).join(", ")}</li>`).join("")}</ul>`
      : "");
  $("notes").querySelectorAll(".jump").forEach((b) =>
    b.addEventListener("click", () => showFile(file.path, Number(b.dataset.line))));
}

function markConcept() {
  document.querySelectorAll(".line.hit").forEach((l) => l.classList.remove("hit"));
  if (!activeConcept) return;
  for (const h of conceptHits[activeConcept]) {
    if (h.path === currentPath) $("L" + h.line)?.classList.add("hit");
  }
}

function buildClassMap() {
  const map = $("classMap");
  for (const m of MODULES) {
    const box = document.createElement("div");
    box.className = "module-box";
    box.innerHTML = `<h3>${m.title}</h3><p>${m.text}</p>`;
    for (const f of FILES.filter((f) => f.module === m.id)) box.appendChild(chip(f));
    map.appendChild(box);
  }
  const wide = document.createElement("div");
  wide.className = "module-box wide";
  wide.innerHTML = `<h3>Joins them</h3><p>The game loop, main() and the web page.</p>`;
  for (const f of FILES.filter((f) => f.module === "g" || f.module === "web")) wide.appendChild(chip(f));
  map.appendChild(wide);
}

function chip(f) {
  const b = document.createElement("button");
  b.className = "chip";
  b.dataset.path = f.path;
  b.innerHTML = escapeHtml(f.name) + (f.rel ? `<span class="rel">${escapeHtml(f.rel)}</span>` : "");
  b.addEventListener("click", () => showFile(f.path));
  return b;
}

function buildConceptBar() {
  const bar = $("conceptBar");
  for (const [key, label] of CONCEPTS) {
    const b = document.createElement("button");
    b.className = "concept";
    b.innerHTML = `${label}<span class="count">${conceptHits[key].length}</span>`;
    b.addEventListener("click", () => {
      activeConcept = activeConcept === key ? null : key;
      bar.querySelectorAll(".concept").forEach((x) => x.classList.toggle("active", x === b && activeConcept));
      const hits = conceptHits[key];
      if (activeConcept && hits.length) {
        // stay on this file if it has the concept, otherwise open the first file that does
        const here = hits.find((h) => h.path === currentPath);
        const target = here || hits[0];
        showFile(target.path, target.line);
      } else {
        markConcept();
      }
    });
    bar.appendChild(b);
  }
}

// =====================================================================
// 1. Flow of one click
// =====================================================================
const FLOW = [
  { t: "You click column 4", s: "game.js", path: "game.js", find: "await game.humanMove(col)", js: true },
  { t: "Game.humanMove(3)", s: "Game.java", path: "code/connect4/game/Game.java", find: "public boolean humanMove" },
  { t: "Game.playTurn()", s: "Game.java", path: "code/connect4/game/Game.java", find: "public boolean playTurn" },
  { t: "player.chooseColumn()", s: "polymorphism", path: "code/connect4/game/Game.java", find: "player.chooseColumn(board)" },
  { t: "HumanPlayer returns 3", s: "HumanPlayer.java", path: "code/connect4/player/HumanPlayer.java", find: "public int chooseColumn" },
  { t: "Board.dropDisc()", s: "Board.java", path: "code/connect4/board/Board.java", find: "public int dropDisc" },
  { t: "validateMove() may throw", s: "InvalidMoveException", path: "code/connect4/board/Board.java", find: "public void validateMove" },
  { t: "Check four in a row", s: "Board.getWinningCells", path: "code/connect4/board/Board.java", find: "public int[][] getWinningCells" },
  { t: "Update the score", s: "Scoreboard.recordWin", path: "code/connect4/score/Scoreboard.java", find: "public void recordWin" },
  { t: "Computer's turn", s: "SmartStrategy", path: "code/connect4/ai/SmartStrategy.java", find: "public int chooseColumn" },
  { t: "Page redraws", s: "game.js render()", path: "game.js", find: "async function render", js: true },
];

function buildFlow() {
  const ol = $("flowSteps");
  FLOW.forEach((step) => {
    const li = document.createElement("li");
    const b = document.createElement("button");
    if (step.js) b.classList.add("js");
    b.innerHTML = `${escapeHtml(step.t)}<small>${escapeHtml(step.s)}</small>`;
    b.addEventListener("click", () => {
      ol.querySelectorAll("button").forEach((x) => x.classList.toggle("active", x === b));
      showFile(step.path, findLine(step.path, step.find));
      document.querySelector(".viewer").scrollIntoView({ behavior: "smooth", block: "start" });
    });
    li.appendChild(b);
    ol.appendChild(li);
  });
}

// =====================================================================
// 3. Watch the computer think (uses the Java Analyzer class)
// =====================================================================
let analyzer = null;
let dropYellow = false;
const thinkDiscs = [];

function buildThinkBoard() {
  const boardEl = $("thinkBoard");
  for (let r = 0; r < 6; r++) thinkDiscs.push([]);
  for (let c = 0; c < 7; c++) {
    const col = document.createElement("div");
    col.className = "col";
    col.addEventListener("click", () => thinkDrop(c));
    for (let r = 0; r < 6; r++) {
      const cell = document.createElement("div");
      cell.className = "cell";
      const d = document.createElement("div");
      d.className = "disc";
      cell.appendChild(d);
      col.appendChild(cell);
      thinkDiscs[r][c] = d;
    }
    boardEl.appendChild(col);
  }
  document.querySelectorAll(".pick").forEach((b) => b.addEventListener("click", () => {
    dropYellow = b.dataset.yellow === "true";
    document.querySelectorAll(".pick").forEach((x) => x.classList.toggle("active", x === b));
  }));
  $("thinkClear").addEventListener("click", async () => { await analyzer.clear(); await thinkRender(); });
  $("thinkExample").addEventListener("click", loadExample);
}

let thinkBusy = false;
async function thinkDrop(col) {
  if (!analyzer || thinkBusy) return;
  thinkBusy = true;
  try {
    const ok = await analyzer.drop(col, dropYellow);
    await thinkRender();
    if (!ok) $("thinkMsg").textContent = await analyzer.getMessage();
  } finally {
    thinkBusy = false;
  }
}

async function thinkRender() {
  const cells = await analyzer.getBoardString();
  for (let r = 0; r < 6; r++) for (let c = 0; c < 7; c++) {
    const ch = cells.charAt(r * 7 + c);
    thinkDiscs[r][c].className = "disc" + (ch === "." ? "" : " " + ch);
  }
  const redWon = await analyzer.redHasWon();
  const yellowWon = await analyzer.yellowHasWon();
  const choice = await analyzer.computerChoice();       // 1-7, or 0
  const reason = choice ? await analyzer.getReason() : "";
  const rows = (await analyzer.analyse()).trim().split("\n").map((l) => l.split(","));

  const yes = (v) => v === "true" ? `<span class="yes">yes</span>` : `<span class="no">-</span>`;
  $("analysis").innerHTML = rows.map(([col, valid, win, block, safe, score]) => {
    if (valid !== "true") return `<tr class="full"><td>${col}</td><td colspan="4">full</td></tr>`;
    const cls = Number(col) === choice ? "chosen" : "";
    return `<tr class="${cls}"><td>${col}</td><td>${yes(win)}</td><td>${yes(block)}</td>` +
      `<td>${safe === "true" ? `<span class="yes">yes</span>` : `<span class="bad">no</span>`}</td><td>${score}</td></tr>`;
  }).join("");

  document.querySelectorAll("#thinkBoard .col").forEach((el, i) => el.classList.toggle("choice", i + 1 === choice));
  const rule = !choice ? "" : reason.startsWith("Winning") ? "win" : reason.startsWith("Blocking") ? "block" : "good";
  document.querySelectorAll("#ruleSteps li").forEach((li) => {
    li.classList.toggle("on", li.dataset.rule === rule);
    li.classList.toggle("off", !!rule && li.dataset.rule !== rule);
  });

  $("thinkMsg").textContent = redWon ? "Red has four in a row. Clear the board to try again."
    : yellowWon ? "Yellow has four in a row. Clear the board to try again."
    : choice ? `Yellow would play column ${choice}: ${reason}.`
    : "The board is full.";
}

// Example positions, written top row first ('.' = empty).
const EXAMPLES = [
  { name: "block", rows: [".......", ".......", ".......", ".......", "..Y....", ".RRR..Y"] },
  { name: "win", rows: [".......", ".......", ".......", "...Y...", "...YR..", "R..YRR."] },
  { name: "safety", rows: [".......", ".......", ".......", ".......", "RRR....", "YYR..YY"] },
];
let exampleIndex = 0;

async function loadExample() {
  if (!analyzer || thinkBusy) return;
  thinkBusy = true;
  try {
    const ex = EXAMPLES[exampleIndex++ % EXAMPLES.length];
    await analyzer.clear();
    for (let c = 0; c < 7; c++) {
      for (let r = 5; r >= 0; r--) {
        const ch = ex.rows[r][c];
        if (ch !== ".") await analyzer.drop(c, ch === "Y");
      }
    }
    await thinkRender();
    if (ex.name === "safety") {
      $("thinkMsg").textContent += " Column 4 scores well, but it is not safe: red would win on top of it.";
    }
  } finally {
    thinkBusy = false;
  }
}

// =====================================================================
// 4. Lab: edit Java, compile with javac, run
// =====================================================================
const LABS = [
  {
    title: "1. Board & rules",
    tags: ["Constructors", "Encapsulation", "Static"],
    notes: `<p>Make a <code>Board</code>, drop discs and ask it about wins. <code>Board.COLS</code> is a <strong>static</strong> constant, and the grid itself is private, so the only way to add a disc is <code>dropDisc()</code>.</p>`,
    tries: ["Change the last drop to column 2. Does red still win?", "Drop four yellow discs on top of each other in one column.", "Drop a 7th disc into one column and see the exception."],
    code: `import connect4.board.Board;
import connect4.score.InvalidMoveException;

public class Main {
    public static void main(String[] args) throws InvalidMoveException {
        Board board = new Board();          // CONSTRUCTOR: an empty 6 x 7 board

        // Columns are numbered 0-6 here (the game shows them as 1-7).
        board.dropDisc(3, 'R');
        board.dropDisc(3, 'Y');
        board.dropDisc(4, 'R');
        board.dropDisc(2, 'Y');
        board.dropDisc(5, 'R');
        board.dropDisc(1, 'Y');
        board.dropDisc(6, 'R');             // try changing this to 2

        System.out.println(board);          // uses Board.toString()
        System.out.println("Red has won?    " + board.hasWon('R'));
        System.out.println("Yellow has won? " + board.hasWon('Y'));
        System.out.println("Discs played:   " + board.getMovesMade());
        System.out.println("Board size:     " + Board.ROWS + " x " + Board.COLS);
    }
}
`,
  },
  {
    title: "2. Your own Player",
    tags: ["Inheritance", "Abstraction", "Polymorphism"],
    notes: `<p><code>LeftmostPlayer</code> <strong>extends</strong> the abstract <code>Player</code> class and writes its own <code>chooseColumn()</code>. The game loop below treats every player the same way: that is <strong>polymorphism</strong>.</p>`,
    tries: ["Make it choose the rightmost free column instead.", "Change the type text returned by getType().", "Put two ComputerPlayers in the array and watch them play."],
    code: `import connect4.board.Board;
import connect4.player.ComputerPlayer;
import connect4.player.Player;

// INHERITANCE: a new kind of player, built on the abstract Player class.
class LeftmostPlayer extends Player {
    LeftmostPlayer(String name, char disc) {
        super(name, disc);                  // runs Player's constructor
    }

    @Override                               // POLYMORPHISM: our own version
    public int chooseColumn(Board board) {
        for (int col = 0; col < Board.COLS; col++) {
            if (board.isValidMove(col)) {
                return col;
            }
        }
        return -1;
    }

    @Override
    public String getType() {
        return "Leftmost bot";
    }
}

public class Main {
    public static void main(String[] args) throws Exception {
        Board board = new Board();
        Player[] players = {                // one array, two different kinds of Player
            new LeftmostPlayer("Lefty", 'R'),
            new ComputerPlayer("Smarty", 'Y', 'R'),
        };
        for (Player p : players) {
            System.out.println(p);          // Player.toString() calls getType()
        }

        int turn = 0;
        while (!board.isFull()) {
            Player p = players[turn % 2];   // the loop never asks WHICH kind it is
            int col = p.chooseColumn(board);
            board.dropDisc(col, p.getDisc());
            if (board.hasWon(p.getDisc())) {
                System.out.println(board);
                System.out.println(p.getName() + " wins after " + board.getMovesMade() + " discs!");
                return;
            }
            turn++;
        }
        System.out.println(board);
        System.out.println("Draw!");
    }
}
`,
  },
  {
    title: "3. Your own computer brain",
    tags: ["Interface", "Polymorphism"],
    notes: `<p>Any class that <strong>implements</strong> the <code>MoveStrategy</code> interface can be the computer's brain. Yours plays 10 games against our <code>SmartStrategy</code>. Right now it only takes wins, so it loses a lot.</p>`,
    tries: ["Add blocking: findWinningColumn(board, opponent).", "Prefer the centre column (3) when nothing else matters.", "Use SmartStrategy.isSafe(board, col, me, opponent) to skip unsafe columns."],
    code: `import connect4.ai.MoveStrategy;
import connect4.ai.SmartStrategy;
import connect4.board.Board;
import connect4.game.Game;
import connect4.game.GameState;
import connect4.player.ComputerPlayer;

// INTERFACE: MyStrategy promises to have the two MoveStrategy methods.
class MyStrategy implements MoveStrategy {
    private String reason = "";

    @Override
    public int chooseColumn(Board board, char me, char opponent) {
        // 1. Win if we can
        int win = SmartStrategy.findWinningColumn(board, me);
        if (win >= 0) {
            reason = "win";
            return win;
        }

        // 2. TODO: block the opponent here
        //    Hint: SmartStrategy.findWinningColumn(board, opponent)

        // 3. Otherwise the first column from the left with space
        for (int col = 0; col < Board.COLS; col++) {
            if (board.isValidMove(col)) {
                reason = "first free column";
                return col;
            }
        }
        return -1;
    }

    @Override
    public String getLastReason() {
        return reason;
    }
}

public class Main {
    public static void main(String[] args) {
        ComputerPlayer mine = new ComputerPlayer("MyStrategy", 'R', 'Y', new MyStrategy());
        ComputerPlayer smart = new ComputerPlayer("SmartStrategy", 'Y', 'R');
        Game game = new Game(mine, smart);

        for (int i = 1; i <= 10; i++) {
            while (game.getState() == GameState.PLAYING) {
                if (!game.playTurn()) {     // a rejected move: stop instead of looping
                    System.out.println("Invalid move: " + game.getMessage());
                    return;
                }
            }
            if (i == 1) {
                System.out.println("Game 1 ended like this (R = MyStrategy):");
                System.out.println(game.getBoard());
            }
            game.newGame();
        }
        System.out.println("After 10 games, from MyStrategy's side:");
        System.out.println(game.getScoreboard());
    }
}
`,
  },
  {
    title: "4. Exceptions",
    tags: ["Exception handling", "Static"],
    notes: `<p>What a player types goes through <code>HumanPlayer.parseColumn()</code> (a <strong>static</strong> method) and <code>Board.dropDisc()</code>. Both can <strong>throw</strong> our <code>InvalidMoveException</code>; the <code>try/catch</code> catches it and the scoreboard counts it.</p>`,
    tries: ["Add \"0\" and \"-3\" to the typed list.", "Remove the try/catch and see what javac says.", "Print the scoreboard's getInvalidMoves() on its own."],
    code: `import connect4.board.Board;
import connect4.player.HumanPlayer;
import connect4.score.InvalidMoveException;
import connect4.score.Scoreboard;

public class Main {
    public static void main(String[] args) {
        Board board = new Board();
        Scoreboard score = new Scoreboard();
        String[] typed = { "4", "abc", "9", "4", "4", "4", "4", "4", "4", " 2 " };

        for (String text : typed) {
            try {
                int col = HumanPlayer.parseColumn(text);   // may throw: not a number
                board.dropDisc(col, 'R');                  // may throw: no such column, or full
                System.out.println("OK   '" + text + "' -> column " + (col + 1));
            } catch (InvalidMoveException e) {
                score.recordInvalidMove();
                System.out.println("BAD  '" + text + "' -> " + e.getMessage());
            }
        }
        System.out.println();
        System.out.println(board);
        System.out.println(score);
    }
}
`,
  },
];

const editorState = LABS.map((l) => localStorage.getItem("c4lab:" + l.title) ?? l.code);
let labIndex = 0;
let javaReady = false;
let compilerWarm = false;
let running = false;
let runCount = 0;

const source = $("source");
const hl = $("hl");
const gutter = $("gutter");

function refreshEditor() {
  const text = source.value;
  hl.innerHTML = highlightLines(text).join("\n") + "\n";
  const n = text.split("\n").length;
  gutter.textContent = Array.from({ length: n }, (_, i) => i + 1).join("\n");
  syncScroll();
}

function syncScroll() {
  hl.scrollTop = source.scrollTop;
  hl.scrollLeft = source.scrollLeft;
  gutter.scrollTop = source.scrollTop;
}

function openLab(i) {
  editorState[labIndex] = source.value;
  labIndex = i;
  source.value = editorState[i];
  source.scrollTop = 0;
  refreshEditor();
  document.querySelectorAll("#labTabs .tab").forEach((t, k) => {
    t.classList.toggle("active", k === i);
    t.setAttribute("aria-selected", k === i);
  });
  const lab = LABS[i];
  $("labNotes").innerHTML =
    `<h3>${lab.title.replace(/^\d+\.\s*/, "")}</h3>` +
    lab.tags.map((t) => `<span class="tag">${t}</span>`).join("") +
    lab.notes +
    `<h4>Try this</h4><ul>${lab.tries.map((t) => `<li>${escapeHtml(t)}</li>`).join("")}</ul>` +
    `<h4>Rules of the lab</h4><ul><li>Keep the class with <code>main</code> named <code>Main</code>.</li>` +
    `<li>Your edits are saved in this browser. <em>Reset code</em> brings back the original.</li>` +
    `<li>Avoid endless loops: they freeze the page until you reload it.</li></ul>`;
  $("console").textContent = "";
}

function buildLab() {
  const tabsEl = $("labTabs");
  LABS.forEach((lab, i) => {
    const t = document.createElement("button");
    t.className = "tab";
    t.setAttribute("role", "tab");
    t.textContent = lab.title;
    t.addEventListener("click", () => openLab(i));
    tabsEl.appendChild(t);
  });
  source.addEventListener("input", () => {
    refreshEditor();
    localStorage.setItem("c4lab:" + LABS[labIndex].title, source.value);
  });
  source.addEventListener("scroll", syncScroll);
  source.addEventListener("keydown", (e) => {
    if (e.key === "Tab" && !e.shiftKey) {               // Tab inserts 4 spaces
      e.preventDefault();
      document.execCommand("insertText", false, "    ");
    } else if (e.key === "Enter" && (e.ctrlKey || e.metaKey)) {
      e.preventDefault();
      runLab();
    }
  });
  $("run").addEventListener("click", runLab);
  $("resetCode").addEventListener("click", () => {
    source.value = LABS[labIndex].code;
    localStorage.removeItem("c4lab:" + LABS[labIndex].title);
    refreshEditor();
  });
  labIndex = 0;
  source.value = editorState[0];
  openLab(0);
}

function setStatus(text, cls) {
  const s = $("runStatus");
  s.textContent = text;
  s.className = "run-status" + (cls ? " " + cls : "");
}

async function runLab() {
  if (!javaReady || running) return;
  running = true;
  $("run").disabled = true;
  const out = $("console");
  out.textContent = "";
  editorState[labIndex] = source.value;
  try {
    setStatus(compilerWarm ? "Compiling..." : "Loading the Java compiler (first time takes ~15 s)...");
    cheerpOSAddStringFile("/str/Main.java", source.value);
    const dir = `/files/lab${++runCount}_${Date.now()}/`;  // a fresh folder, so old classes never linger
    const t0 = performance.now();
    const compiled = await cheerpjRunMain("com.sun.tools.javac.Main", JAR,
      "-cp", JAR, "-d", dir, "/str/Main.java");
    compilerWarm = true;
    if (compiled !== 0) {
      setStatus("Did not compile: read the error in Output, fix it and press Run again.", "err");
      return;
    }
    setStatus("Running...");
    const exit = await cheerpjRunMain("Main", dir + ":" + JAR);
    const secs = ((performance.now() - t0) / 1000).toFixed(1);
    if (!out.textContent.trim()) out.textContent = "(the program printed nothing)";
    setStatus(exit === 0 ? `Done in ${secs} s.` : `The program stopped with an error (exit code ${exit}).`,
      exit === 0 ? "ok" : "err");
  } catch (err) {
    console.error(err);
    setStatus("Something went wrong: " + err, "err");
  } finally {
    running = false;
    $("run").disabled = false;
  }
}

// =====================================================================
// Start
// =====================================================================
async function start() {
  buildLab();
  buildThinkBoard();
  await loadSources();
  buildFlow();
  buildClassMap();
  buildConceptBar();
  showFile(FILES[0].path);

  try {
    await cheerpjInit({ version: 17, status: "none" });
    const lib = await cheerpjRunLibrary(JAR);
    const Analyzer = await lib.connect4.game.Analyzer;
    analyzer = await new Analyzer();
    $("thinkBoard").classList.remove("locked-until-ready");
    await loadExample();
    javaReady = true;
    $("run").disabled = false;
    setStatus("Ready. Press Run (or Ctrl+Enter).");
  } catch (err) {
    console.error(err);
    $("thinkMsg").textContent = "Java could not start: " + err;
    setStatus("Java could not start: " + err, "err");
  }
}

start();
