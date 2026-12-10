let attemptsLeft = 5;

async function startGame() {
    try {
        const response = await fetch("/api/start");
        const data = await response.json();

        attemptsLeft = 5;

        document.getElementById("attempts").innerText = 5;
        document.getElementById("message").innerText = data.message;
        document.getElementById("guessInput").value = "";
        document.getElementById("guessButton").disabled = false;

    } catch (error) {
        document.getElementById("message").innerText =
            "Cannot connect to Java backend!";
    }
}

async function checkGuess() {

    let guess = Number(
        document.getElementById("guessInput").value
    );

    let message = document.getElementById("message");

    if (!Number.isInteger(guess) || guess < 1 || guess > 100) {
        message.innerText = "Enter a number from 1 to 100!";
        return;
    }

    if (attemptsLeft <= 0) {
        return;
    }

    try {
        const response = await fetch("/api/guess", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ guess: guess })
        });

        const data = await response.json();

        message.innerText = data.message;

        attemptsLeft = data.attemptsLeft;

        document.getElementById("attempts").innerText =
            attemptsLeft;

        if (
            data.message.includes("won") ||
            data.message.includes("Game over")
        ) {
            document.getElementById("guessButton").disabled = true;
        }

    } catch (error) {
        message.innerText = "Error connecting to backend!";
    }
}

async function restartGame() {
    await startGame();
}

// Automatically start the game when webpage loads
startGame();