let targetSequence = [];
let userStep = 0;
let isPlaying = false;
let currentMode = 'medium';

// Difficulty Speeds Configuration
const speeds = {
    easy: { flash: 600, delay: 1000 },
    medium: { flash: 400, delay: 700 },
    hard: { flash: 200, delay: 350 }
};

const statusText = document.getElementById('status-text');
const scoreText = document.getElementById('score');
const highScoreText = document.getElementById('high-score');
const startBtn = document.getElementById('start-btn');
const pads = document.querySelectorAll('.pad');
const modeBtns = document.querySelectorAll('.mode-btn');

// Mode Selector Handling
modeBtns.forEach(btn => {
    btn.addEventListener('click', (e) => {
        if (isPlaying) return; // Game চলাকালীন মোড চেঞ্জ বন্ধ থাকবে
        modeBtns.forEach(b => b.classList.remove('active'));
        e.target.classList.add('active');
        currentMode = e.target.dataset.mode;
    });
});

startBtn.addEventListener('click', startGame);

pads.forEach(pad => {
    pad.addEventListener('click', (e) => {
        if (!isPlaying) return;
        const colorIdx = parseInt(e.target.dataset.color);
        handleUserClick(colorIdx);
    });
});

async function startGame() {
    isPlaying = false;
    userStep = 0;
    scoreText.innerText = "0";
    statusText.innerText = "Connecting to Java Server...";

    const response = await fetch('/api/reset');
    const data = await response.json();
    if (data.highScore !== undefined) {
        highScoreText.innerText = data.highScore;
    }

    fetchNextRound();
}

async function fetchNextRound() {
    userStep = 0;
    statusText.innerText = "Watch the pattern...";

    const response = await fetch('/api/next');
    const data = await response.json();
    targetSequence = data.sequence;

    scoreText.innerText = targetSequence.length - 1;
    if (data.highScore !== undefined) {
        highScoreText.innerText = data.highScore;
    }

    playSequence();
}

function playSequence() {
    let i = 0;
    const currentSpeed = speeds[currentMode];

    const interval = setInterval(() => {
        flashPad(targetSequence[i], currentSpeed.flash);
        i++;
        if (i >= targetSequence.length) {
            clearInterval(interval);
            setTimeout(() => {
                statusText.innerText = "Your Turn!";
                isPlaying = true;
            }, 400);
        }
    }, currentSpeed.delay);
}

function flashPad(index, duration = 400) {
    const pad = pads[index];
    pad.classList.add('flash');
    setTimeout(() => pad.classList.remove('flash'), duration);
}

function handleUserClick(index) {
    flashPad(index, 200);

    if (targetSequence[userStep] === index) {
        userStep++;
        if (userStep === targetSequence.length) {
            isPlaying = false;
            statusText.innerText = "Correct! Loading next round...";
            setTimeout(fetchNextRound, 800);
        }
    } else {
        isPlaying = false;
        statusText.innerText = "Game Over! Press Start to Try Again.";
    }
}