
const guessInput = document.getElementById("guessInput");
const guessButton = document.getElementById("guessButton");
const newGameButton = document.getElementById("newGameButton");

const message = document.getElementById("message");
const attempts = document.getElementById("attempts");
const difficultySelect = document.getElementById("difficultySelect");
const activeRange = document.getElementById("activeRange");
const rangeMin = document.getElementById("rangeMin");
const rangeMax = document.getElementById("rangeMax");

const RANGES = {
    easy: { min: 1, max: 50 },
    medium: { min: 1, max: 100 },
    hard: { min: 1, max: 200 }
};

// Changes only after a successful New Game, not on dropdown change.
let activeMin = 1;
let activeMax = 100;
let gameOver = false;

async function submitGuess() {

    if (gameOver) {
        return;
    }

    // Match Java String.trim(), which removes characters through U+0020.
    const guess = guessInput.value.replace(
        /^[\u0000-\u0020]+|[\u0000-\u0020]+$/g,
        ""
    );

    if (guess === "" || !/^[+-]?\d+$/.test(guess)) {
        showMessage("Please enter a valid whole number.", "error");
        return;
    }

    const number = Number(guess);

    if (!Number.isSafeInteger(number)
            || number < -2147483648
            || number > 2147483647) {
        showMessage("Please enter a valid whole number.", "error");
        return;
    }

    if (number < activeMin || number > activeMax) {
        showMessage(
            "Enter a number between " + activeMin
                + " and " + activeMax + ".",
            "error"
        );
        return;
    }

    guessButton.disabled = true;

    try {

        const response = await fetch("/api/guess", {
            method: "POST",
            headers: {
                "Content-Type": "text/plain"
            },
            body: guess
        });

        const result = await response.json();

        if (!response.ok) {
            showMessage(result.message, "error");
            return;
        }

        attempts.textContent = result.attempts;
        gameOver = Boolean(result.gameOver);

        if (result.correct) {
            showMessage(result.message, "success");
        } else if (gameOver) {
            showMessage(result.message, "error");
        } else {
            showMessage(result.message, "normal");
        }

        if (gameOver) {
            guessInput.disabled = true;
            guessButton.disabled = true;
        }

        guessInput.value = "";

    } catch (error) {

        showMessage(
            "Unable to connect to the server. Please try again.",
            "error"
        );

    } finally {

        if (!guessInput.disabled) {
            guessButton.disabled = false;
        }
    }
}

async function startNewGame() {

    try {

        const selected = difficultySelect.value;

        const response = await fetch(
            "/api/new-game?difficulty=" + encodeURIComponent(selected),
            { method: "POST" }
        );

        if (!response.ok) {
            throw new Error("Unable to start a new game.");
        }

        const result = await response.json();

        applyRange(RANGES[selected]);

        attempts.textContent = "0";
        guessInput.value = "";
        gameOver = false;

        guessInput.disabled = false;
        guessButton.disabled = false;

        showMessage(result.message, "normal");

        guessInput.focus();

    } catch (error) {

        showMessage(
            "Unable to start a new game. Please try again.",
            "error"
        );
    }
}

function applyRange(range) {

    activeMin = range.min;
    activeMax = range.max;

    rangeMin.textContent = range.min;
    rangeMax.textContent = range.max;
    guessInput.min = range.min;
    guessInput.max = range.max;
    activeRange.textContent =
        "Active range: " + range.min + "-" + range.max;
}

function showMessage(text, type) {

    message.textContent = text;

    message.className = "message";

    if (type === "success") {
        message.classList.add("success");
    } else if (type === "error") {
        message.classList.add("error");
    }
}

guessButton.addEventListener("click", submitGuess);

newGameButton.addEventListener("click", startNewGame);

guessInput.addEventListener("keydown", function(event) {

    if (event.key === "Enter" && !guessButton.disabled) {
        submitGuess();
    }
});
