# SDLC Execution Summary - KAN-2 Game Difficulty Level Selection

| Item | Value |
|---|---|
| Jira | KAN-2 (project KAN) |
| Repository | https://github.com/uday437/CodemieNumberGuessingGame |
| Branch | feature/KAN-2-game-difficulty-selection |
| Commit | ab38330681ca5276ad391f034bd610ea867aae3e "KAN-2: Implement game difficulty level selection" (author Jagabattula Uday Kumar, 2026-12-18 21:33:46 +0530) |
| Pull request | #1 https://github.com/uday437/CodemieNumberGuessingGame/pull/1 |
| Code review | https://github.com/uday437/CodemieNumberGuessingGame/pull/1#pullrequestreview-6414383817 |
| Summary prepared | 2026-12-19 |
| Status of this document | DRAFT for human approval. Local file only; not committed, not published. |

How to read this document: every statement is tagged with its evidence source.
"Verified" means checked directly in the local repository or the git remote
during this documentation run. "Reported" means taken from an existing report or
from the task input and not independently re-checked. Nothing here was fetched
from Jira, Confluence or the GitHub API (the gh CLI is not installed and no
integration was used).

## 1. Overall status

| Dimension | Status |
|---|---|
| Implementation | Completed (commit ab38330 on the feature branch and on origin) |
| Automated tests | Completed, 48/48 passed (reported by QA) |
| Code review | Completed, verdict **CHANGES REQUIRED** |
| QA | Completed, verdict **FAIL** (DEF-1) |
| Build and local demo deployment | Completed (local demo only) |
| Release / merge readiness | **Blocked** until DEF-1 is fixed and re-verified |
| Documentation (README, summary) | Drafted locally, awaiting approval |

## 2. Completed activities

| # | Activity | Outcome | Evidence | Verification |
|---|---|---|---|---|
| C1 | Implementation of difficulty selection | Commit ab38330 adds 15 files (850 insertions, 15 deletions): `Difficulty` enum, `GameController`, `GameService`, `GameHttpServer`, `index.html`, `game.js`, `style.css`, `pom.xml` (Selenium, Playwright, `ui-tests` profile), 5 test classes/helpers and a Gherkin spec | `git diff --stat main..HEAD` | Verified |
| C2 | Branch pushed to GitHub | origin/feature/KAN-2-game-difficulty-selection is at ab38330 | `git ls-remote origin` | Verified |
| C3 | Pull request #1 exists | The remote has refs/pull/1/head at ab38330 and refs/pull/1/merge. Whether the PR is currently open, closed or merged was not checked | `git ls-remote origin` | Existence verified, state not verified |
| C4 | Code review | Verdict CHANGES REQUIRED. Findings: High reload mismatch; Medium no reload test; Medium global shared state; Low duplicated ranges; Low UI tests excluded from default build | Review URL above; findings as restated in `docs/qa/test-execution-report.md` section 4 | Reported (review page not fetched) |
| C5 | QA execution | `mvn test`: 43/43 passed. `mvn test -Pui-tests`: 5/5 passed. Combined 48/48, 0 failures. All of AC1-AC7 and the default/10-attempt requirements are covered by passing tests | `docs/qa/test-execution-report.md` sections 2-3 | Reported. Surefire XML for the 4 default classes still exists in `target/surefire-reports`; the UI-test results are only in the QA report because `mvn clean` removed the earlier reports |
| C6 | QA independent confirmation of review findings | All 5 review findings confirmed; DEF-1 reproduced at HTTP level (server half) plus code inspection | `docs/qa/test-execution-report.md` section 4 | Reported. The code facts behind DEF-1 were re-read in this run (game.js `activeMin = 1`, `activeMax = 100`; index.html hard-coded Medium and "Active range: 1-100"; no state endpoint) |
| C7 | Build | `mvn clean package` BUILD SUCCESS (19.5 s), 43 tests, JAR 16,446 bytes, SHA-256 8abcefd6c1877ced9666752ff8af3eb1194ee3c6b4ebf0d2a7fc12b0034b883e | `docs/devops/deployment-report.md` sections 2-3 | Reported |
| C8 | Local demo deployment | App running on http://localhost:8081 (127.0.0.1), JVM PID 30296 | `docs/devops/deployment-report.md` section 5 | Verified in this run: `netstat` shows 127.0.0.1:8081 LISTENING with PID 30296. The process was not touched |
| C9 | Smoke test | 14/14 HTTP checks passed (static assets, `/api/new-game` for each level and invalid value, in-range and out-of-range guess, non-numeric guess, 405). No browser reload was exercised | `docs/devops/deployment-report.md` section 6 | Reported |
| C10 | Helper scripts | `scripts/common.ps1`, `build.ps1`, `start.ps1`, `stop.ps1`, `smoke-test.ps1`, `deploy-local.ps1` | Files read in this run | Verified (content). Two script defects were found and fixed during the DevOps run (disclosed in the deployment report) |
| C11 | Documentation sync (this run) | README rewritten for the feature, API, commands, scripts and known limitations; this summary created. QA and DevOps reports not modified (QA report SHA-256 4ec1c132...2acf matches the value recorded in the DevOps report) | Local files | Verified |

## 3. Failed activities and negative outcomes

| # | Item | Result | Source |
|---|---|---|---|
| F1 | Code review gate | CHANGES REQUIRED. The PR must not be merged as is | Review URL above (verdict reported) |
| F2 | QA gate | FAIL. DEF-1 (High): reloading the page shows Medium and 1-100 while the server keeps the Easy or Hard game. Valid Hard guesses 101-200 are blocked client-side; Easy guesses 51-100 pass the browser and get HTTP 400 from the server | `docs/qa/test-execution-report.md` sections 1, 4, 5 |
| F3 | Release readiness | Not production ready. The DevOps report states the deployment is local demonstration only | `docs/devops/deployment-report.md` section 8 |

No automated test failed. The FAIL verdicts come from an uncovered defect, not from
failing tests. Transient failures during the DevOps run (launcher PID recorded
instead of JVM PID; smoke-test helper sending a body on GET) were script bugs,
were fixed, and the final run passed.

## 4. Pending activities (all need explicit human approval)

| # | Pending item | Blocking | Owner / approval needed |
|---|---|---|---|
| P1 | Create Jira defects DEF-1 to DEF-5 (none exist) | Traceability only | Human approval |
| P2 | Fix DEF-1 (rehydrate range and difficulty from the server on load, or reset the server game on load; derive ranges from one source) | Merge and release | Developer |
| P3 | Add a reload regression test (Selenium or Playwright: Hard, reload, accept 101-200; Easy, reload, reject 51-100 client-side) and a Gherkin scenario | Merge and release | Human approval for test changes |
| P4 | Re-run `mvn test` and `mvn test -Pui-tests`, then QA re-verification and a new code review | Merge and release | QA / reviewer |
| P5 | Decide on DEF-3 (global shared state): document as accepted limitation or fix | Release | Product owner |
| P6 | Commit and push the local documentation (`README.md`, `docs/`, `scripts/`). Currently uncommitted and untracked | Repository docs | Separate human approval |
| P7 | Publish documentation to Confluence | None | Human approval after review. The existing page "Game Difficulty Level Selection" is reported by QA; it was not read or updated by this run |
| P8 | Update the Jira KAN-2 status or add a comment with the QA/DevOps outcome | None | Human approval |
| P9 | Merge PR #1 | Blocked by F1, F2 | Human approval after P2-P4 |
| P10 | Decision: continue the demo with the known DEF-1 limitation, or stop the app (`scripts\stop.ps1`) | None | Human (raised in the DevOps report) |
| P11 | Production or CI/CD deployment | Not planned or performed | Out of scope |

## 5. Traceability matrix

| Requirement / AC | Jira | Test evidence (QA report) | Code | PR / commit | Status |
|---|---|---|---|---|---|
| Medium selected by default (AC1) | KAN-2 | Selenium defaultsToMediumOnLoad | index.html (`selected`), game.js | PR #1 / ab38330 | Passed |
| Difficulty applied on New Game (AC2) | KAN-2 | Selenium appliesDifficultyOnNewGame; Playwright smoke; GameServiceDifficultyTest | game.js `startNewGame`, GameService.startNewGame, Difficulty | PR #1 / ab38330 | Passed |
| No reset on dropdown change (AC3) | KAN-2 | Selenium dropdownChangeDoesNotResetGame | game.js (range changes only after a successful New Game) | PR #1 / ab38330 | Passed |
| Client-side range validation (AC4) | KAN-2 | Selenium outOfRangeGuessIsRejectedWithoutRequest | game.js `submitGuess` | PR #1 / ab38330 | Passed |
| Server-side range validation, 400, attempt not consumed (AC5) | KAN-2 | GameControllerApiTest outOfRangeGuessReturns400AndDoesNotConsumeAttempt; GameServiceDifficultyTest | GameService.guess | PR #1 / ab38330 | Passed |
| Case-insensitive difficulty (AC6) | KAN-2 | GameControllerApiTest newGameAcceptsDifficultyCaseInsensitively; DifficultyTest | Difficulty.parse | PR #1 / ab38330 | Passed |
| Invalid or empty difficulty gives 400 and no reset (AC7) | KAN-2 | GameControllerApiTest invalid/emptyDifficulty tests | GameController.handleNewGame, parseDifficulty | PR #1 / ab38330 | Passed |
| Omitted difficulty defaults to Medium, response unchanged | KAN-2 | GameControllerApiTest newGameWithoutDifficultyDefaultsToMediumAndKeepsResponseShape | GameController.parseDifficulty | PR #1 / ab38330 | Passed |
| 10 attempts at every level | KAN-2 | GameServiceDifficultyTest shouldKeepTenAttemptLimitForAllDifficulties | GameService.guess | PR #1 / ab38330 | Passed |
| Active range displayed and consistent with the server game | KAN-2 | None | game.js, index.html | PR #1 / ab38330 | **Not covered; fails after reload (DEF-1)** |
| Local build, run and smoke | KAN-2 | 14/14 smoke checks | scripts/*.ps1 | Untracked, not in PR | Passed (local demo) |

Test totals (reported by QA): GameControllerApiTest 8, DifficultyTest 12,
GameServiceDifficultyTest 7, GameServiceTest 16 (default run, 43);
DifficultyPlaywrightSmokeTest 1, DifficultySeleniumTest 4 (`-Pui-tests`, 5).
The per-class counts for the default run were checked against the surefire XML still in
`target/surefire-reports` in this run (8, 12, 7, 16 = 43; 0 failures, errors or skips).

## 6. Documentation changes made in this run (local only)

| File | Change |
|---|---|
| `README.md` (tracked, modified, uncommitted) | New "Difficulty Levels" section; Prerequisites for browser tests; helper scripts table and commands; `mvn test -Pui-tests`; API section rewritten (`difficulty` parameter, defaults, validation, 400/405 behavior, no state endpoint); Project Structure updated; new "Known Limitations" (DEF-1 to DEF-5, review and QA verdicts) |
| `docs/sdlc/kan-2-sdlc-execution-summary.md` (new, untracked) | This document |
| `docs/qa/test-execution-report.md`, `docs/devops/deployment-report.md` | Not modified |
| Production code, tests, pom.xml, scripts | Not modified |

Code-to-docs discrepancies corrected in the README:
1. It said the secret number is always 1-100; it is now 1-50, 1-100 or 1-200 by difficulty.
2. It described `POST /api/guess` as accepting 1-100 only; the accepted range is the active range.
3. `POST /api/new-game` had no parameter documentation; `difficulty` is now documented.
4. `mvn test` was the only test command; `-Pui-tests` and the 43/5/48 split are now documented.
5. The Windows scripts and `docs/` folders were not mentioned.
6. No limitations were listed; DEF-1 to DEF-5 are now listed.

## 7. Missing or unverified evidence

1. Jira KAN-2: the issue, its acceptance criteria, status and any linked items were not read in this run. Acceptance criteria are as quoted in the QA report (retrieved there via the CodeMie Jira integration). Current Jira status is unknown.
2. Requirements, architecture and implementation-plan approvals: no approval records were found in the repository or the supplied reports.
3. Confluence: the page "Game Difficulty Level Selection" (URL in the QA report) was not read by QA or by this run. Its content and whether it matches the implementation are unknown. No page was created or updated.
4. Pull request #1: URL and review ID come from the task input and the QA report. The PR title, state (open, closed, merged), reviewers, comments and CI checks were not fetched. Only the existence of refs/pull/1/head and refs/pull/1/merge was verified with `git ls-remote`. No CI configuration or results were found in the repository.
5. Code review content: the review page was not fetched. The five findings are as restated by the QA report and the task input.
6. UI test results (5 tests): only available as reported by QA. The surefire reports for them were removed by the later `mvn clean package`. They were not re-run in this run or in the DevOps run.
7. DEF-1 browser behavior: QA reproduced the server half over HTTP and inspected the client code. A real browser reload was not automated, and browser form-restore of the dropdown was not checked.
8. Test coverage: not measured (no coverage tool configured).
9. Java 17 runtime: all builds and runs used Java 21 with `--release 17`.
10. Jira defects DEF-1 to DEF-5: not created, so there are no Jira keys to link. The DEF identifiers are QA report labels only.
11. Deployment: no production, staging or CI/CD deployment evidence exists, and none is claimed. The demo process (PID 30296) was seen listening on 8081 in this run, but its current game state was not inspected.
12. Build artifact: the JAR size and SHA-256 are as reported by the DevOps report; they were not recomputed in this run.

## 8. Approval requested

Nothing has been committed, pushed or published. Please indicate which of the
following you approve:

1. Commit `README.md`, `docs/` and `scripts/` to the feature branch (and whether to push to PR #1).
2. Create Jira defects for DEF-1 to DEF-5 and link them to KAN-2.
3. Publish or update the Confluence documentation page.
4. Keep the demo running or stop it with `scripts\stop.ps1` (it was intentionally left running).

## Appendix A. Prompt for CodeMie Claude Code CLI (documentation refresh after the DEF-1 fix)

Use only after DEF-1 is fixed and QA re-verification passes. Replace the
bracketed values with real results; do not invent them.

```text
Synchronize documentation for KAN-2 after the DEF-1 fix on branch
feature/KAN-2-game-difficulty-selection. Local files only; do not commit,
push or modify Jira, Confluence or GitHub. Do not edit production code or
tests.
1. Read the fix commit diff, the new reload regression test, and the latest
   mvn test and mvn test -Pui-tests output.
2. Update README.md: API section (any new state endpoint or response field),
   Known Limitations (remove or rewrite DEF-1 and DEF-2 only if the QA
   re-run passed), and the test counts.
3. Update docs/sdlc/kan-2-sdlc-execution-summary.md: move DEF-1 and the
   re-review from pending to completed or failed according to real results,
   with the commit SHA and test totals. Keep the evidence tags.
4. Do not edit docs/qa or docs/devops reports; reference them.
5. List anything you could not verify, then wait for approval.
```
