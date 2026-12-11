let secretNumber;
let attemptsLeft = 5;

function startGame() {
    secretNumber = Math.floor(Math.random() * 100) + 1;
    attemptsLeft = 5;

    document.getElementById("attempts").innerText = attemptsLeft;
    document.getElementById("message").innerText =
        "Game started! Guess a number between 1 and 100.";

    document.getElementById("guessInput").value = "";
    document.getElementById("guessInput").disabled = false;
    document.getElementById("guessButton").disabled = false;
}

function checkGuess() {
    const input = document.getElementById("guessInput");
    const guess = Number(input.value);
    const message = document.getElementById("message");

    if (input.value === "" || !Number.isInteger(guess) ||
        guess < 1 || guess > 100) {
        message.innerText = "Enter a number between 1 and 100.";
        return;
    }

    attemptsLeft--;
    document.getElementById("attempts").innerText = attemptsLeft;

    if (guess === secretNumber) {
        message.innerText = "Congratulations! You guessed correctly!";
        endGame();
    } else if (attemptsLeft === 0) {
        message.innerText = "Game Over! The number was " + secretNumber;
        endGame();
    } else if (guess < secretNumber) {
        message.innerText = "Too low! Try a higher number.";
    } else {
        message.innerText = "Too high! Try a lower number.";
    }

    input.value = "";
}

function endGame() {
    document.getElementById("guessInput").disabled = true;
    document.getElementById("guessButton").disabled = true;
}

document.getElementById("guessButton").addEventListener("click", checkGuess);

document.getElementById("guessInput").addEventListener("keydown", function(event) {
    if (event.key === "Enter") {
        checkGuess();
    }
});

document.getElementById("playAgainButton").addEventListener("click", startGame);

startGame();