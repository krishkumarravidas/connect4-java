// SCREEN ONLY. This file draws the board and passes clicks to Java.
// Every rule (valid moves, wins, draws), the computer's thinking and the
// scoreboard are in the Java class connect4.game.Game, which CheerpJ runs
// from connect4.jar. No game logic is written in JavaScript.

const ROWS = 6;
const COLS = 7;

const $ = (id) => document.getElementById(id);
const boardEl = $("board");
const turnEl = document.querySelector(".turn");
const tabs = document.querySelectorAll(".tab");

let GameClass = null;   // the Java class connect4.game.Game
let game = null;        // the current Java Game object
let twoPlayers = false;
let busy = true;        // true while Java is working or the computer is moving
let lastState = "PLAYING";

// ---------- build the empty board: 7 clickable columns of 6 holes ----------
const discs = [];
for (let r = 0; r < ROWS; r++) discs.push([]);
for (let c = 0; c < COLS; c++) {
  const col = document.createElement("div");
  col.className = "col";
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

// Tally marks for the score card (drawing only).
function drawTally(el, n) {
  el.innerHTML = "";
  const shown = Math.min(n, 15);
  for (let i = 0; i < shown; i += 5) {
    const group = document.createElement("span");
    group.className = "five" + (shown - i >= 5 ? " full" : "");
    for (let k = 0; k < Math.min(4, shown - i); k++) group.appendChild(document.createElement("i"));
    el.appendChild(group);
  }
}

// ---------- ask Java for the state and draw it ----------
async function render(animate) {
  const cells = await game.getBoardString();          // 42 chars, top row first
  const lastRow = await game.getLastRow();
  const lastCol = await game.getLastCol();
  const winning = await game.getWinningCells();        // "r,c;r,c;..." or ""
  const state = await game.getStateName();
  const message = await game.getMessage();
  const turnDisc = await game.getCurrentDisc();

  const winSet = new Set(winning ? winning.split(";") : []);
  for (let r = 0; r < ROWS; r++) {
    for (let c = 0; c < COLS; c++) {
      const ch = cells.charAt(r * COLS + c);
      const el = discs[r][c];
      el.className = "disc" + (ch === "R" || ch === "Y" ? " " + ch : "");
      if (winSet.has(r + "," + c)) el.classList.add("win");
      if (animate && r === lastRow && c === lastCol) {
        el.style.setProperty("--from", `-${(r + 1) * 115}%`);
        void el.offsetWidth;                            // restart the animation
        el.classList.add("drop");
      }
    }
  }

  const scores = {
    wins: await game.getWins(), losses: await game.getLosses(),
    draws: await game.getDraws(), invalid: await game.getInvalidMoves(),
  };
  for (const k in scores) $(k).textContent = scores[k];
  drawTally($("tWins"), scores.wins);
  drawTally($("tLosses"), scores.losses);
  drawTally($("tDraws"), scores.draws);

  $("message").textContent = message;
  const markDisc = state === "PLAYING" ? turnDisc
    : state === "PLAYER1_WON" ? "R" : state === "PLAYER2_WON" ? "Y" : "";
  $("turnDisc").className = "mini-disc " + markDisc;
  turnEl.className = "turn" + (state !== "PLAYING" ? " done" : "");
  boardEl.classList.toggle("locked", state !== "PLAYING");

  // The game just ended: show the result popup after the winning line has had a moment.
  if (lastState === "PLAYING" && state !== "PLAYING") {
    setTimeout(() => showResult(state, message, scores), state === "DRAW" ? 400 : 900);
  }
  lastState = state;
}

// ---------- popups (drawing only: the result itself comes from Java) ----------
function showResult(state, message, scores) {
  const youWon = state === "PLAYER1_WON";
  const title = twoPlayers
    ? (state === "DRAW" ? "It's a draw!" : (youWon ? "Red wins!" : "Yellow wins!"))
    : (state === "DRAW" ? "It's a draw" : (youWon ? "You win!" : "You lose"));
  const colours = state === "DRAW" ? ["R", "Y", "R", "Y"] : Array(4).fill(youWon ? "R" : "Y");

  $("resultDiscs").innerHTML = colours.map((c, i) =>
    `<span class="mini-disc ${c}" style="animation-delay:${i * 110}ms"></span>`).join("");
  $("resultTitle").textContent = title;
  // Java's own message, without repeating the title ("You win! Four in a row." -> "Four in a row.")
  let text = message;
  const t = title.replace(/!$/, "");
  if (text.toLowerCase().startsWith(t.toLowerCase())) text = text.slice(t.length).replace(/^[\s!.\-]+/, "");
  $("resultText").textContent = text ? text.charAt(0).toUpperCase() + text.slice(1) : "";
  const p1 = twoPlayers ? "Red" : "You";
  const p2 = twoPlayers ? "Yellow" : "Computer";
  $("resultScore").textContent =
    `${p1} ${scores.wins} \u2013 ${scores.losses} ${p2}` + (scores.draws ? ` \u00b7 ${scores.draws} draw${scores.draws > 1 ? "s" : ""}` : "");
  const dlg = $("result");
  dlg.className = "result " + (state === "DRAW" ? "draw" : youWon || twoPlayers ? "won" : "lost");
  dlg.showModal();
}

let toastTimer = null;
function toast(text) {
  const t = $("toast");
  t.textContent = text;
  t.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.remove("show"), 2200);
}

/** Says who starts, using Java's answer for whose turn it is. */
async function announceStart() {
  const disc = await game.getCurrentDisc();
  if (twoPlayers) toast(disc === "R" ? "New game: Red goes first" : "New game: Yellow goes first");
  else toast((await game.isComputerTurn()) ? "New game: the computer goes first" : "New game: you go first");
}

function showError(text) {
  $("message").textContent = text;
  turnEl.className = "turn error";
}

const pause = (ms) => new Promise((done) => setTimeout(done, ms));

// ---------- turns ----------
async function humanMove(col) {
  if (busy && game) toast("Wait a moment, Java is still working...");
  if (busy || !game) return;
  busy = true;
  try {
    const placed = await game.humanMove(col);           // Java checks the move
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
    await announceStart();
    await computerTurn();                               // the computer starts every other game
  } finally {
    busy = false;
  }
}

// Switching mode makes a fresh Java Game: new Game(false) or new Game(true).
async function setMode(two) {
  if (busy || two === twoPlayers) return;
  busy = true;
  try {
    twoPlayers = two;
    tabs.forEach((t) => {
      const on = (t.dataset.mode === "two") === two;
      t.classList.toggle("active", on);
      t.setAttribute("aria-selected", on);
    });
    $("label1").textContent = two ? "Red" : "You";
    $("label2").textContent = two ? "Yellow" : "Computer";
    game = await new GameClass(two);
    window.javaGame = game;
    await render(false);
    await announceStart();
  } finally {
    busy = false;
  }
}

$("newGame").addEventListener("click", newGame);
$("playAgain").addEventListener("click", () => { $("result").close(); newGame(); });
$("seeBoard").addEventListener("click", () => $("result").close());
$("result").addEventListener("click", (e) => { if (e.target === $("result")) $("result").close(); });
$("resetScores").addEventListener("click", async () => {
  if (busy) return;
  await game.resetScores();
  await render(false);
});
tabs.forEach((t) => t.addEventListener("click", () => setMode(t.dataset.mode === "two")));
document.addEventListener("keydown", (e) => {
  const n = Number(e.key);
  if (n >= 1 && n <= COLS) humanMove(n - 1);
});

// ---------- start Java ----------
async function start() {
  try {
    await cheerpjInit({ version: 17, status: "none" });
    // "/app/" is CheerpJ's name for this web server. Keep the page's folder so
    // the same code works locally and on GitHub Pages (/connect4-java/).
    const folder = location.pathname.replace(/[^/]*$/, "");
    const lib = await cheerpjRunLibrary("/app" + folder + "connect4.jar");
    GameClass = await lib.connect4.game.Game;
    game = await new GameClass(false);
    window.javaGame = game;                             // handy for testing in the console
    await render(false);
    $("loading").classList.add("hidden");
    await announceStart();
    $("newGame").disabled = false;
    $("resetScores").disabled = false;
    busy = false;
  } catch (err) {
    console.error(err);
    $("loading").querySelector("p").textContent = "Could not start Java: " + err;
    showError("The Java engine failed to load. Check the browser console.");
  }
}

start();
