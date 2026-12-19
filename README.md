# Number Guessing Game

A simple browser-based Number Guessing Game built with
Java SE 17, Maven, HTML, CSS and JavaScript.

The player chooses a difficulty level (**Easy**, **Medium** or **Hard**),
which sets the range the secret number is picked from. The player has a
maximum of **10 guesses** at every difficulty level. After each guess the
game replies "Too Low", "Too High" or a win message. Once the game is won
or all 10 attempts are used, further guesses are not counted until a new
game is started.

## Difficulty Levels (KAN-2)

| Level | Range | Max attempts |
|---|---|---|
| Easy | 1-50 | 10 |
| Medium (default) | 1-100 | 10 |
| Hard | 1-200 | 10 |

Behavior:

- Medium is selected when the page loads.
- The selected difficulty is applied only when **New Game** is clicked.
  Changing the dropdown in the middle of a game does not reset the game or
  change the active range.
- The active range is shown on the page ("Active range: 1-100").
- A guess outside the active range is rejected in the browser (no request
  is sent) and, as a second check, by the server (HTTP 400). A rejected
  guess does not use up an attempt.

See [Known Limitations](#known-limitations) before relying on this feature:
there is an open High defect (DEF-1) affecting page reloads.

## Technology Stack

- Java SE 17+ (compiled with `maven.compiler.release` 17)
- Maven
- JDK built-in HTTP server (`com.sun.net.httpserver`)
- HTML5, CSS3, vanilla JavaScript
- JUnit 5 (unit and API tests)
- Selenium 4 and Playwright (browser tests, optional `ui-tests` profile)

## Prerequisites

1. Java 17 or above
2. Maven 3.8 or above
3. Only for the browser tests (`-Pui-tests`): a locally available Chrome
   browser with a matching ChromeDriver (Selenium) and the Playwright
   Chromium browser. These are not needed to build or run the application.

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

Build the project (compiles, runs the default unit and API tests and
packages the JAR):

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

The server listens on `127.0.0.1` port `8081`. Both values are hard-coded
in `com.gaminghub.Main` and cannot be changed by configuration. Stop the
server with `Ctrl+C`.

### Windows helper scripts (local demo only)

PowerShell scripts in `scripts/` wrap build, start, stop and smoke testing
for a local demonstration on Windows (Windows PowerShell 5.1 or later).
Run them from the repository root:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\start.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\smoke-test.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\stop.ps1
# or build + start + smoke test in one step:
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\deploy-local.ps1 -Build
```

| Script | Purpose |
|---|---|
| `scripts\build.ps1` | Runs `mvn clean package` and prints the JAR path, size and SHA-256. Refuses to run while the app is running from `target\` (Windows locks the JAR). |
| `scripts\start.ps1` | Starts the JAR in the background on port 8081, logs to `target\run\`, records the PID in `target\run\app.pid`. Refuses to start if port 8081 is in use. |
| `scripts\stop.ps1` | Stops the instance on port 8081 only if it is this application. An unrelated process is reported and left alone (exit code 2). |
| `scripts\smoke-test.ps1` | HTTP smoke checks (static assets, `/api/new-game` for each difficulty, validation errors). Exit code 0 if all pass. |
| `scripts\deploy-local.ps1` | Wrapper: optional build (`-Build`), then start, then smoke test. |

These scripts are a local demo aid, not a production deployment mechanism.
`smoke-test.ps1` calls `POST /api/new-game`, which resets the in-memory
game.

## Run Tests

Default tests (unit and API tests, 43 tests; browser tests are excluded):

```bash
mvn test
```

Browser tests only (5 tests: 4 Selenium, 1 Playwright). These are tagged
`ui` and are excluded from `mvn test` and `mvn package` by default:

```bash
mvn test -Pui-tests
```

Run both commands to execute the full automated suite (48 tests). A plain
`mvn test` or `mvn clean package` does not execute the browser tests, so UI
regressions are only caught when `-Pui-tests` is run explicitly.

`src/test/resources/features/difficulty_selection.feature` is a Gherkin
specification only. There is no Cucumber runner; each scenario is linked to
the JUnit, Selenium or Playwright tests that cover it by comments.

## API Endpoints

All API responses are JSON (`application/json; charset=UTF-8`). Any other
method or path under `/api/` returns HTTP 405 with
`{"message":"Method not allowed"}`.

### Submit Guess

`POST /api/guess`

Request body: a plain integer within the **active range** of the current
game (Easy 1-50, Medium 1-100, Hard 1-200), for example:

```text
50
```

Response (JSON): `message`, `attempts`, `correct`, `gameOver`.

| Case | Status | Notes |
|---|---|---|
| Valid in-range guess | 200 | Attempt count increases by 1. |
| Guess outside the active range | 400 | `{"message":"Enter a number between <min> and <max>."}`. The attempt is not consumed. |
| Body is not an integer | 400 | `{"message":"Please enter a valid number."}` |
| Game already over (won, or 10 attempts used) | 200 | `gameOver` is `true`, message "Game over! Start a new game.", attempts are not incremented. |

### Start New Game

`POST /api/new-game?difficulty=<easy|medium|hard>`

| Parameter | Required | Notes |
|---|---|---|
| `difficulty` (query string) | No | `easy`, `medium` or `hard`, case-insensitive (`HaRd` is accepted). If the parameter is omitted the game starts at **medium**. |

Success response (HTTP 200):

```json
{"message":"New game started!","attempts":0}
```

The response shape is unchanged from before KAN-2; it does not include the
difficulty or range.

Error response: if `difficulty` is present but empty or unknown, the server
returns HTTP 400 with
`{"message":"Invalid difficulty. Use easy, medium or hard."}`. The
difficulty is validated before any state is touched, so an invalid request
does **not** reset the current game.

Example:

```bash
curl -X POST "http://localhost:8081/api/new-game?difficulty=hard"
curl -X POST -d "150" http://localhost:8081/api/guess
```

There is no endpoint to read the current game state (for example
`GET /api/state` returns 405). See DEF-1 below.

## Project Structure

- `Main`: application entry point
- `server`: HTTP server configuration and static file serving
- `controller`: HTTP request handling, including `difficulty` parsing
- `service`: game business logic, including the 10-attempt limit and the
  active range
- `model`: `GameResult` response model and the `Difficulty` enum (ranges)
- `src/main/resources/static`: frontend HTML, CSS and JavaScript
- `src/test`: JUnit 5 unit/API tests, Selenium and Playwright UI tests
  (`ui` package, `ui-tests` profile) and the Gherkin specification
- `scripts`: Windows PowerShell build/start/stop/smoke-test helpers
- `docs/qa`: QA test execution report for KAN-2
- `docs/devops`: build and local deployment report for KAN-2
- `docs/sdlc`: SDLC execution summary and traceability for KAN-2

## Known Limitations

Status as of commit `ab38330` on branch
`feature/KAN-2-game-difficulty-selection`. These come from the code review
and the QA report in `docs/qa/test-execution-report.md`. The defect IDs
(DEF-1 to DEF-5) are QA report identifiers; they have **not** been created
in Jira.

| ID | Severity | Limitation |
|---|---|---|
| DEF-1 | High (open) | **Page reload desynchronises the UI and the server.** The server keeps the chosen difficulty and range, but after a reload the page shows "Medium" and "Active range: 1-100" because the client range is hard-coded and there is no state endpoint. After choosing Hard, guesses 101-200 are blocked in the browser. After choosing Easy, guesses 51-100 pass the browser check and are rejected by the server with HTTP 400. Suggested workaround (not verified in a browser): avoid reloading the page or opening a second tab mid-game. |
| DEF-2 | Medium (open) | No automated test or Gherkin scenario covers reload or state rehydration. |
| DEF-3 | Medium (known limitation) | Game state is one global in-memory instance shared by all tabs and clients. A second tab or user changes the range for everyone. The app is intended for local single-user play. |
| DEF-4 | Low (open) | Range definitions are duplicated in `Difficulty.java`, `game.js` and `index.html`. |
| DEF-5 | Low (by design) | Browser tests are excluded from the default build and run only with `-Pui-tests`. |

Other limitations:

- The code review verdict for pull request #1 is CHANGES REQUIRED and the QA
  verdict is FAIL. This feature is not release ready.
- Game state is not persisted; restarting the server starts a new game.
- Port `8081` and bind address `127.0.0.1` are hard-coded. `Main` only prints
  startup errors, so a port conflict can be easy to miss.
- No TLS, authentication, health endpoint or metrics.
- Built and tested on Java 21 targeting release 17; behavior on a Java 17
  runtime was not tested.

## Notes

The application keeps a single game state per running server process.
It is intended for local single-user play, not concurrent multi-user
sessions. It does not require a database.
