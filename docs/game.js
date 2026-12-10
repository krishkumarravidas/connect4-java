// SCREEN ONLY. This file draws the board and forwards clicks to Java.
// Every rule (valid moves, wins, draws), the computer's thinking and the
// scoreboard are in the Java class connect4.game.Game, which CheerpJ runs
// from connect4.jar. No game logic is written in JavaScript.

const ROWS = 6;
const COLS = 7;

const boardEl = document.getElementById("board");
const messageEl = document.getElementById("message");
const loadingEl = document.getElementById("loading");
const newGameBtn = document.getElementById("newGame");
const resetBtn = document.getElementById("resetScores");

let game = null;      // the Java Game object
let busy = true;      // true while Java is working or the computer is moving

// ---------- draw the empty board (7 clickable columns of 6 cells) ----------
const discs = [];     // discs[row][col] -> element
for (let r = 0; r < ROWS; r++) discs.push([]);
for (let c = 0; c < COLS; c++) {
  const col = document.createElement("div");
  col.className = "col";
  col.dataset.col = c;
  col.addEventListener("click", () => humanMove(c));
  for (let r = 0; r < ROWS; r++) {
    const cell = document.createElement("div");
    cell.className = "cell";
    const disc = document.createElement("div");
    disc.className = "disc";
    cell.appendChild(disc);
    col.appendChild(cell);
    discs[r][c] = disc;
  }
  boardEl.appendChild(col);
}

// ---------- read the state from Java and show it ----------
async function render(animate) {
  const cells = await game.getBoardString();          // 42 chars, top row first
  const lastRow = await game.getLastRow();
  const lastCol = await game.getLastCol();
  const winning = await game.getWinningCells();        // "r,c;r,c;..." or ""
  const state = await game.getStateName();
  const message = await game.getMessage();

  const winSet = new Set(winning ? winning.split(";") : []);
  for (let r = 0; r < ROWS; r++) {
    for (let c = 0; c < COLS; c++) {
      const ch = cells.charAt(r * COLS + c);
      const el = discs[r][c];
      el.className = "disc" + (ch === "R" || ch === "Y" ? " " + ch : "");
      if (winSet.has(r + "," + c)) el.classList.add("win");
      if (animate && r === lastRow && c === lastCol) {
        el.style.setProperty("--from", `-${(r + 1) * 110}%`);
        void el.offsetWidth;                            // restart the animation
        el.classList.add("drop");
      }
    }
  }

  document.getElementById("wins").textContent = await game.getWins();
  document.getElementById("losses").textContent = await game.getLosses();
  document.getElementById("draws").textContent = await game.getDraws();
  document.getElementById("invalid").textContent = await game.getInvalidMoves();

  messageEl.textContent = message;
  messageEl.className = "message"
    + (state === "HUMAN_WON" ? " win" : state === "COMPUTER_WON" ? " lose" : "");
  boardEl.classList.toggle("locked", state !== "PLAYING");
}

function showError(text) {
  messageEl.textContent = text;
  messageEl.className = "message error";
}

const pause = (ms) => new Promise((done) => setTimeout(done, ms));

// ---------- turns ----------
async function humanMove(col) {
  if (busy || !game) return;
  busy = true;
  try {
    const placed = await game.humanMove(col);           // Java validates the move
    if (!placed) {
      await render(false);
      showError(await game.getMessage());               // e.g. "Column 3 is full..."
      return;
    }
    await render(true);
    await computerTurn();
  } finally {
    busy = false;
  }
}

async function computerTurn() {
  if (!(await game.isComputerTurn())) return;
  await pause(450);
  await game.computerMove();                            // Java picks the column
  await render(true);
}

async function newGame() {
  if (busy) return;
  busy = true;
  try {
    await game.newGame();
    await render(false);
    await computerTurn();                               // computer starts every other game
  } finally {
    busy = false;
  }
}

async function resetScores() {
  if (busy) return;
  await game.resetScores();
  await render(false);
}

newGameBtn.addEventListener("click", newGame);
resetBtn.addEventListener("click", resetScores);
document.addEventListener("keydown", (e) => {
  const n = Number(e.key);
  if (n >= 1 && n <= COLS) humanMove(n - 1);
});

// ---------- start Java ----------
async function start() {
  try {
    await cheerpjInit({ version: 11 });
    // "/app/" is CheerpJ's name for this web server; keep the page's folder
    // so the same code works locally and on GitHub Pages (/repo-name/).
    const folder = location.pathname.replace(/[^/]*$/, "");
    const lib = await cheerpjRunLibrary("/app" + folder + "connect4.jar");
    const Game = await lib.connect4.game.Game;
    game = await new Game();
    window.javaGame = game;                             // handy for testing in the console
    await render(false);
    loadingEl.classList.add("hidden");
    newGameBtn.disabled = false;
    resetBtn.disabled = false;
    busy = false;
  } catch (err) {
    console.error(err);
    loadingEl.querySelector("p").textContent = "Could not start Java: " + err;
    showError("The Java engine failed to load. Check the browser console.");
  }
}

start();
