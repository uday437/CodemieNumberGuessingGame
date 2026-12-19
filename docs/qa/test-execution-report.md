# QA Test Execution Report - KAN-2 Game Difficulty Level Selection

| Item | Value |
|---|---|
| Jira | KAN-2 |
| Repository | uday437/CodemieNumberGuessingGame |
| Branch | feature/KAN-2-game-difficulty-selection |
| Commit | ab38330 (working tree clean before execution) |
| PR | https://github.com/uday437/CodemieNumberGuessingGame/pull/1 |
| Code review verdict | CHANGES REQUIRED (review 6414383817) |
| Environment | Windows 11, Maven 3.10.0, JDK 21 runtime compiling with release 17, Surefire 3.2.5, JUnit 5.10.2, Selenium 4.50.0 (headless Chrome), Playwright 1.64.0 (Chromium) |
| Executed | 2026-12-18 |

## 1. QA verdict

**FAIL (not release ready).**

All 48 automated tests pass and every KAN-2 acceptance criterion is covered by a passing test. The release is still blocked by one independently confirmed High defect (DEF-1, page reload desynchronises UI and server), which no existing test covers. Passing tests alone do not establish release readiness.

## 2. Test execution results (actual)

| Run | Command | Tests | Passed | Failed | Errors | Skipped | Result |
|---|---|---|---|---|---|---|---|
| Default | mvn test | 43 | 43 | 0 | 0 | 0 | BUILD SUCCESS |
| UI | mvn test -Pui-tests | 5 | 5 | 0 | 0 | 0 | BUILD SUCCESS |
| **Combined** | | **48** | **48** | **0** | **0** | **0** | |

Per class, from target/surefire-reports/TEST-*.xml:

| Class | Tests | Fail | Err | Skip |
|---|---|---|---|---|
| controller.GameControllerApiTest | 8 | 0 | 0 | 0 |
| model.DifficultyTest | 12 | 0 | 0 | 0 |
| service.GameServiceDifficultyTest | 7 | 0 | 0 | 0 |
| service.GameServiceTest | 16 | 0 | 0 | 0 |
| ui.DifficultyPlaywrightSmokeTest (ui profile) | 1 | 0 | 0 | 0 |
| ui.DifficultySeleniumTest (ui profile) | 4 | 0 | 0 | 0 |

Notes:
- Chrome/ChromeDriver and Playwright Chromium were available, so no UI test was skipped for environment reasons.
- Selenium printed a non-failing warning: CDP version 158 not matched, closest 154 used. The tests still passed.
- Coverage percentage was not measured (no coverage tool is configured). No coverage figure is claimed.
- The ui-tests profile runs only UI-tagged tests, so the two runs are disjoint and the totals are additive.

## 3. Acceptance criteria traceability (KAN-2)

Acceptance criteria were retrieved from Jira KAN-2 via the CodeMie assistant (Jira integration, read-only). Linked Confluence page: "Game Difficulty Level Selection" (https://jagabattulaudaykumar.atlassian.net/wiki/spaces/~712020b7642ea3530f45bb9f739c0312b2034c/pages/4325377/Game+Difficulty+Level+Selection). The page body itself was not independently read.

| # | Acceptance criterion | Gherkin scenario | Automated test(s) | Result |
|---|---|---|---|---|
| AC1 | Default UI: Medium selected on load | Medium is selected by default | Selenium defaultsToMediumOnLoad | PASS |
| AC2 | Apply on New Game: Hard gives 1-200, attempts 0 | Difficulty is applied when New Game is clicked | Selenium appliesDifficultyOnNewGame; Playwright selectHardStartNewGameAndGuess; GameServiceDifficultyTest range/reset tests | PASS |
| AC3 | No reset on dropdown change mid-game | Changing the dropdown alone does not reset the game | Selenium dropdownChangeDoesNotResetGame | PASS |
| AC4 | Client-side validation, no request sent | Client-side validation rejects an out-of-range guess | Selenium outOfRangeGuessIsRejectedWithoutRequest | PASS |
| AC5 | Server-side validation: 400, attempts not incremented | Server-side validation rejects an out-of-range guess | GameControllerApiTest outOfRangeGuessReturns400AndDoesNotConsumeAttempt; GameServiceDifficultyTest shouldRejectOutOfRangeGuessWithoutConsumingAttempt | PASS |
| AC6 | Case-insensitive difficulty (HaRd gives 200 and 1-200) | Difficulty parameter is case-insensitive | GameControllerApiTest newGameAcceptsDifficultyCaseInsensitively; DifficultyTest shouldParseCaseInsensitively | PASS |
| AC7 | Invalid difficulty: 400, game not reset | Invalid or empty difficulty does not reset the game | GameControllerApiTest invalidDifficultyReturns400AndDoesNotResetGame, emptyDifficultyReturns400AndDoesNotResetGame | PASS |
| Req | Omitted difficulty defaults to Medium; response shape unchanged | Missing difficulty defaults to Medium | GameControllerApiTest newGameWithoutDifficultyDefaultsToMediumAndKeepsResponseShape | PASS |
| Req | Max 10 attempts for all levels | Feature header only (no scenario) | GameServiceDifficultyTest shouldKeepTenAttemptLimitForAllDifficulties | PASS |
| Req | Active range displayed and consistent with the server game | none | none | **NOT COVERED (see DEF-1)** |

Review notes on the Gherkin file: it is a specification only, with no Cucumber runner, so scenarios are linked to tests by comments. There is no scenario for reload, state rehydration, multiple clients, or the 10-attempt limit per difficulty.

## 4. Assessment of code review findings

Methods: (A) code inspection, (B) reproduction against the real app. For B, the application was started with java -cp target/classes com.gaminghub.Main on port 8081 and driven with curl. This reproduces the server half of the reload scenario. A real browser reload was not automated, because that needs a new test file and only the report file was authorized. The client half is established by inspecting game.js and index.html and by fetching the served assets.

| # | Reviewer finding | QA assessment | Method | QA severity |
|---|---|---|---|---|
| 1 | High: reload leaves UI and server on different difficulties | **CONFIRMED** | A + B | **High** |
| 2 | Medium: no test/Gherkin for reload or rehydration | **CONFIRMED** (consequence of #1) | A | Medium |
| 3 | Medium: state is global across tabs/clients | **CONFIRMED** | A + B | Medium |
| 4 | Low: ranges duplicated in game.js, index.html, Difficulty.java | **CONFIRMED** | A | Low |
| 5 | Low: UI tests excluded from default build | **CONFIRMED** (by design, in pom.xml) | A + B | Low |

### DEF-1 (High) - Page reload desynchronises UI and server difficulty

Evidence:
- GameHttpServer.start() creates a single GameService holding min/max/target/attempts. State survives a page reload.
- game.js lines 20-21 hard-code activeMin = 1 and activeMax = 100. index.html hard-codes "Medium selected" and "Active range: 1-100". The page makes no state-fetch call on load; the only fetches are /api/guess and /api/new-game.
- The API has no state endpoint. GET /api/state and GET /api/game both return 405.
- Reproduction on the running app (HTTP level):
  - POST /api/new-game?difficulty=hard. The page and JS served afterwards still show Medium and "Active range: 1-100", with client activeMax = 100.
  - POST /api/guess with 150 returns 200 (server accepts it). A reloaded UI would reject 101-200 client-side with "Enter a number between 1 and 100."
  - POST /api/new-game?difficulty=easy, then POST /api/guess with 75 returns **400** with message "Enter a number between 1 and 50.". A reloaded UI would accept 51-100 client-side and then show a server error.
- Impact: the displayed active range and dropdown are wrong after reload. Valid guesses are blocked (Hard) or fail at the server (Easy). This undermines the "display the active range and validate against it" requirement. The same applies to a second tab opened mid-game.
- Not verified: whether the browser restores the dropdown value on reload (form-restore behaviour varies). Even if it does, the range text and activeMin/activeMax are reset by script, so the defect stands.
- Resolution options for the developer (not applied here): expose current difficulty/range from the server and rehydrate on load, or reset the server game on page load; derive ranges from a single source.

### Other findings

- Finding 3 (global state): reproduced. A second client calling new-game?difficulty=hard changed the range for the first client game (a guess of 75 was accepted after the switch from Easy). Acceptable for a single-player local app, but it should be a documented limitation. It is not an AC violation.
- Findings 4 and 5: no functional impact today. Finding 5 means a plain mvn test (or CI running it) never executes UI tests, so UI regressions are only seen with -Pui-tests.

### Additional QA observations (no defect raised)
- GameController builds JSON by string concatenation. Current messages are constants or bounded integers, so there is no injection today. Hardening note only.
- Game state is not persisted across server restarts (expected).

## 5. Defect summary

| ID | Title | Severity | Status | Jira |
|---|---|---|---|---|
| DEF-1 | Reload shows Medium/1-100 while server keeps Hard/Easy range; valid guesses blocked or rejected | High | Open, confirmed | **Not created** (awaiting human approval) |
| DEF-2 | No automated/Gherkin coverage for reload and state rehydration | Medium | Open | Not created |
| DEF-3 | Game state shared across all tabs/clients | Medium | Open (known limitation) | Not created |
| DEF-4 | Range definitions duplicated in three places | Low | Open | Not created |
| DEF-5 | UI tests excluded from default mvn test | Low | Open (design) | Not created |

## 6. Known limitations of this verification

- A real browser reload was not automated (see section 4 methods). It is reproduced at HTTP level plus code inspection.
- The gh CLI is not installed in this environment, so PR and review details came from the task input and were not fetched from GitHub. Nothing was installed.
- No code coverage was measured.
- No cross-browser testing (headless Chrome via Selenium and Chromium via Playwright only).
- The Confluence page was not read directly. Acceptance criteria came from the Jira description via the CodeMie assistant.
- Concurrency, performance and security testing were out of scope.
- No Jira, Confluence, GitHub or application code was modified. The only file created is this report. target/ is build output.

## 7. Release recommendation

**Do not release or merge as is.** Fix DEF-1 first, then add a regression test (Selenium or Playwright: start Hard, reload, assert range display and acceptance of a guess in 101-200, plus the Easy case) and a Gherkin scenario for it. After that, re-run mvn test and mvn test -Pui-tests and re-verify. DEF-3 should be documented as a known limitation or accepted by the product owner.

## 8. Pending human approvals

1. Approve creating Jira defects for DEF-1 to DEF-5 (none created).
2. Approve adding a reload regression test and Gherkin scenario (no test files were modified).
3. Approve a re-verification run after the developer fix.
