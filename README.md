# Number Guessing Game

A simple browser-based Number Guessing Game built with
Java SE 17, Maven, HTML, CSS and JavaScript.

The game picks a random number between 1 and 100. The player has a
maximum of **10 guesses** to find it. After each guess the game replies
"Too Low", "Too High" or a win message. Once the game is won or all
10 attempts are used, further guesses are rejected until a new game
is started.

## Technology Stack

- Java SE 17+
- Maven
- JDK built-in HTTP server (`com.sun.net.httpserver`)
- HTML5, CSS3, vanilla JavaScript
- JUnit 5

## Prerequisites

1. Java 17 or above
2. Maven 3.8 or above

Verify installation:

```bash
java -version
mvn -version
```

## Build and Run

Clone the repository and move into the project directory:

```bash
git clone https://github.com/uday437/CodemieNumberGuessingGame.git
cd CodemieNumberGuessingGame
```

Build the project (compiles, runs the unit tests and packages the JAR):

```bash
mvn clean package
```

Run the application:

```bash
java -jar target/numberguessinggame-1.0-SNAPSHOT.jar
```

Open your browser at:

```text
http://localhost:8081
```

The server listens on `127.0.0.1` port `8081`. Stop it with `Ctrl+C`.

## Run Unit Tests

```bash
mvn test
```

## API Endpoints

### Submit Guess

`POST /api/guess`

Request body: a plain integer between 1 and 100, for example:

```text
50
```

Response (JSON): `message`, `attempts`, `correct`, `gameOver`.
Invalid input returns HTTP 400 with a JSON `message`.

### Start New Game

`POST /api/new-game`

## Project Structure

- `Main`: application entry point
- `server`: HTTP server configuration and static file serving
- `controller`: HTTP request handling
- `service`: game business logic, including the 10-attempt limit
- `model`: game response model
- `src/main/resources/static`: frontend HTML, CSS and JavaScript
- `src/test`: JUnit 5 unit tests

## Notes

The application keeps a single game state per running server process.
It is intended for local single-user play, not concurrent multi-user
sessions. It does not require a database.
