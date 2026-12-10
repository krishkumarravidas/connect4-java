// SCREEN ONLY. This file draws the board, plays sounds and passes clicks to Java.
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
let busy = true;        // true while Java is working or a disc is falling
let lastState = "PLAYING";

// ---------- build the empty board: 7 clickable columns of 6 open holes ----------
// Each cell has a HOLE (always there) and, once played, a PIECE on top of it.
const cells = [];       // cells[row][col] -> element
const pieces = [];      // pieces[row][col] -> disc element or null
for (let r = 0; r < ROWS; r++) { cells.push([]); pieces.push(new Array(COLS).fill(null)); }
for (let c = 0; c < COLS; c++) {
  const col = document.createElement("div");
  col.className = "col";
  col.addEventListener("click", () => humanMove(c));
  for (let r = 0; r < ROWS; r++) {
    const cell = document.createElement("div");
    cell.className = "cell";
    const hole = document.createElement("div");
    hole.className = "hole";
    cell.appendChild(hole);
    col.appendChild(cell);
    cells[r][c] = cell;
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

// =====================================================================
// Sound effects, made with the Web Audio API (no sound files needed)
// =====================================================================
let audio = null;
let soundOn = localStorage.getItem("c4sound") !== "off";

function ac() {
  if (!audio) audio = new (window.AudioContext || window.webkitAudioContext)();
  if (audio.state === "suspended") audio.resume();
  return audio;
}

/** A plastic "clack" when a disc lands. Lower rows sound a little deeper. */
function soundDrop(row) {
  if (!soundOn) return;
  const a = ac(), t = a.currentTime;
  // short burst of noise = the click of plastic on plastic
  const len = Math.floor(0.05 * a.sampleRate);
  const buf = a.createBuffer(1, len, a.sampleRate);
  const d = buf.getChannelData(0);
  for (let i = 0; i < len; i++) d[i] = (Math.random() * 2 - 1) * Math.pow(1 - i / len, 4);
  const noise = a.createBufferSource();
  noise.buffer = buf;
  const band = a.createBiquadFilter();
  band.type = "bandpass";
  band.frequency.value = 2400 - row * 180;
  band.Q.value = 1.4;
  const ng = a.createGain();
  ng.gain.value = 0.55;
  noise.connect(band).connect(ng).connect(a.destination);
  noise.start(t);
  // a soft low thump under it
  const o = a.createOscillator();
  o.type = "sine";
  o.frequency.setValueAtTime(260 - row * 18, t);
  o.frequency.exponentialRampToValueAtTime(80, t + 0.1);
  const og = a.createGain();
  og.gain.setValueAtTime(0.4, t);
  og.gain.exponentialRampToValueAtTime(0.001, t + 0.13);
  o.connect(og).connect(a.destination);
  o.start(t);
  o.stop(t + 0.14);
}

function tone(freq, at, dur, type = "triangle", vol = 0.22) {
  const a = ac(), t = a.currentTime + at;
  const o = a.createOscillator();
  o.type = type;
  o.frequency.value = freq;
  const g = a.createGain();
  g.gain.setValueAtTime(0.0001, t);
  g.gain.exponentialRampToValueAtTime(vol, t + 0.02);
  g.gain.exponentialRampToValueAtTime(0.0001, t + dur);
  o.connect(g).connect(a.destination);
  o.start(t);
  o.stop(t + dur + 0.02);
}

function soundWin() {
  if (!soundOn) return;
  [523, 659, 784].forEach((f, i) => tone(f, i * 0.11, 0.2));      // C E G
  tone(1047, 0.33, 0.55);                                           // high C
  tone(784, 0.33, 0.55, "sine", 0.12);
}
function soundLose() {
  if (!soundOn) return;
  [392, 349, 311, 262].forEach((f, i) => tone(f, i * 0.18, 0.28, "sine", 0.2));
}
function soundDraw() {
  if (!soundOn) return;
  tone(440, 0, 0.22, "sine");
  tone(440, 0.26, 0.35, "sine");
}
function soundBad() {
  if (!soundOn) return;
  tone(150, 0, 0.16, "square", 0.08);
}

function updateSoundButton() {
  const b = $("sound");
  b.textContent = soundOn ? "Sound: on" : "Sound: off";
  b.setAttribute("aria-pressed", soundOn);
}
$("sound").addEventListener("click", () => {
  soundOn = !soundOn;
  localStorage.setItem("c4sound", soundOn ? "on" : "off");
  updateSoundButton();
  if (soundOn) soundDrop(5);
});
updateSoundButton();

// =====================================================================
// Drawing
// =====================================================================

/** Ask Java for everything in one call and split it into named values. */
async function snapshot() {
  const v = (await game.getSnapshot()).split("\n");
  return {
    board: v[0], lastRow: Number(v[1]), lastCol: Number(v[2]), state: v[3], turn: v[4],
    wins: Number(v[5]), losses: Number(v[6]), draws: Number(v[7]), invalid: Number(v[8]),
    winning: v[9], message: v.slice(10).join("\n"),
  };
}

/** Lets a new piece fall down its column onto its (still open) hole. Resolves when it lands. */
function dropPiece(piece, row) {
  const cellHeight = cells[0][0].offsetHeight;
  const distance = (row + 1) * cellHeight + 10;            // start just above the board
  const duration = 230 + row * 50;
  const fall = piece.animate(
    [{ transform: `translateY(-${distance}px)` }, { transform: "translateY(0)" }],
    { duration, easing: "cubic-bezier(.55, 0, 1, .45)" });  // speeds up like gravity
  // If the tab is hidden the browser pauses animations, so never wait longer than the fall itself.
  const landed = Promise.race([fall.finished.catch(() => {}), pause(duration + 60)]);
  return landed.then(() => {
    fall.finish();                                           // make sure it sits in its hole
    soundDrop(row);
    piece.animate(                                           // small bounce on landing
      [{ transform: "translateY(0)" }, { transform: "translateY(-7%)" }, { transform: "translateY(0)" }],
      { duration: 150, easing: "ease-out" });
  });
}

async function render(animate) {
  const s = await snapshot();
  const winSet = new Set(s.winning ? s.winning.split(";") : []);
  let landing = null;

  for (let r = 0; r < ROWS; r++) {
    for (let c = 0; c < COLS; c++) {
      const ch = s.board.charAt(r * COLS + c);
      let piece = pieces[r][c];
      if (ch === ".") {
        if (piece) { piece.remove(); pieces[r][c] = null; }   // new game: clear the board
        continue;
      }
      if (!piece) {
        piece = document.createElement("div");
        cells[r][c].appendChild(piece);
        pieces[r][c] = piece;
        if (animate && r === s.lastRow && c === s.lastCol) landing = dropPiece(piece, r);
      }
      piece.className = "piece " + ch + (winSet.has(r + "," + c) ? " win" : "");
    }
  }
  // Hold the win highlight until the last disc has landed.
  if (landing && winSet.size) {
    winSet.forEach((key) => { const [r, c] = key.split(",").map(Number); pieces[r][c].classList.remove("win"); });
  }
  if (landing) await landing;
  winSet.forEach((key) => { const [r, c] = key.split(",").map(Number); pieces[r][c].classList.add("win"); });

  for (const k of ["wins", "losses", "draws", "invalid"]) $(k).textContent = s[k];
  drawTally($("tWins"), s.wins);
  drawTally($("tLosses"), s.losses);
  drawTally($("tDraws"), s.draws);

  $("message").textContent = s.message;
  const markDisc = s.state === "PLAYING" ? s.turn
    : s.state === "PLAYER1_WON" ? "R" : s.state === "PLAYER2_WON" ? "Y" : "";
  $("turnDisc").className = "mini-disc " + markDisc;
  turnEl.className = "turn" + (s.state !== "PLAYING" ? " done" : "");
  boardEl.classList.toggle("locked", s.state !== "PLAYING");
  boardEl.dataset.turn = s.state === "PLAYING" ? s.turn : "";

  // The game just ended: play the sound and show the result popup.
  if (lastState === "PLAYING" && s.state !== "PLAYING") {
    const youWon = s.state === "PLAYER1_WON";
    if (s.state === "DRAW") soundDraw();
    else if (youWon || twoPlayers) soundWin();
    else soundLose();
    setTimeout(() => showResult(s.state, s.message, s), s.state === "DRAW" ? 300 : 700);
  }
  lastState = s.state;
  return s;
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
    `${p1} ${scores.wins} – ${scores.losses} ${p2}` + (scores.draws ? ` · ${scores.draws} draw${scores.draws > 1 ? "s" : ""}` : "");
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
  if (!game) return;
  if (busy) return;                                     // a disc is still falling
  busy = true;
  try {
    ac();                                               // unlock sound on the first click
    const placed = await game.humanMove(col);           // Java checks the move
    if (!placed) {
      const s = await render(false);
      showError(s.message);                             // e.g. "Column 3 is full..."
      soundBad();
      return;
    }
    await render(true);                                 // waits until the disc lands
    await computerTurn();
  } finally {
    busy = false;
  }
}

async function computerTurn() {
  if (!(await game.isComputerTurn())) return;
  await pause(250);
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
  if ($("result").open) return;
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
    // Warm up: the first time Java runs a method it is slower. Play one move (and one
    // computer reply) in a spare game now, behind the loading screen, not on the first click.
    const spare = await new GameClass(false);
    await spare.humanMove(3);
    await spare.computerMove();
    await spare.getSnapshot();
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
