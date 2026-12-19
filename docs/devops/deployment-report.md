# Build and Deployment Report - KAN-2 (LOCAL DEMONSTRATION ONLY)

| Item | Value |
|---|---|
| Project | CodemieNumberGuessingGame (Java 17 target / Maven) |
| Jira | KAN-2 - Game difficulty level selection |
| Branch / commit | feature/KAN-2-game-difficulty-selection / ab38330 |
| Report date | 2026-12-18 |
| Scope | Local demo on this Windows machine only. **Not a production release.** |
| QA release verdict (input) | **FAIL** - unresolved High defect DEF-1 (see section 8) |

## 1. Environment verified

| Check | Actual result |
|---|---|
| Java | Oracle Java 21.0.12.1 LTS (compiled with `--release 17`) |
| Maven | Apache Maven 3.10.0 |
| OS | Windows 11 Enterprise 10.0.26200, Windows PowerShell 5.1 (no pwsh) |
| Branch | feature/KAN-2-game-difficulty-selection |
| Commit | ab38330 (KAN-2: Implement game difficulty level selection) |
| Working tree | Only untracked: `docs/` (QA report, this report) and `scripts/`. No tracked file modified. |
| Port 8081 before deploy | Free (no listener) |

## 2. Build result

Command: `mvn clean package`

| Item | Actual result |
|---|---|
| Result | **BUILD SUCCESS** (19.5 s) |
| Unit tests (default profile) | 43 run, 0 failures, 0 errors, 0 skipped (GameControllerApiTest 8, DifficultyTest 12, GameServiceDifficultyTest 7, GameServiceTest 16) |
| UI tests (`-Pui-tests`, 5 tests) | **Not re-run here.** They are excluded from the default build. The QA report states 5/5 passed. |
| Side effect | `clean` deleted `target/`, including QA's `target/surefire-reports`. `docs/qa/` was not touched (SHA-256 of `docs/qa/test-execution-report.md` unchanged: 4ec1c132c6b572eb821787b67235817c46d142cf1fb3025b1fb9c31f0cc62acf). |

## 3. Artifact

| Item | Value |
|---|---|
| Path | `target\numberguessinggame-1.0-SNAPSHOT.jar` (relative to the repository root) |
| Size | 16,446 bytes |
| SHA-256 | 8abcefd6c1877ced9666752ff8af3eb1194ee3c6b4ebf0d2a7fc12b0034b883e |
| Manifest | `Main-Class: com.gaminghub.Main` |
| Contents | 6 application classes, `static/index.html`, `static/css/style.css`, `static/js/game.js`. No third-party libraries are needed at runtime (JDK built-in HTTP server). |
| Starts | Yes. The JAR was started with `java -jar` and printed "Number Guessing Game Started!". It listens on 127.0.0.1:8081. |

Note: the JAR is under `target/` (git-ignored); it is not published to any repository.

## 4. Scripts created (Windows PowerShell 5.1+)

All in `scripts/`. Syntax-checked with the PowerShell parser (0 errors) and exercised during this deployment.

| Script | Purpose |
|---|---|
| `common.ps1` | Shared helpers (port owner lookup, app identity check, HTTP helper returning real status codes) |
| `build.ps1` | `mvn clean package`, verifies the JAR, prints size and SHA-256. Refuses to run while the app is running from `target/`. |
| `start.ps1` | Starts the JAR in the background, hidden, logs to `target\run\`, records the PID in `target\run\app.pid`. Refuses if port 8081 is in use (reports whether the owner is a prior instance of this app or an unrelated process). |
| `stop.ps1` | Stops the instance on 8081 only if it is this app JAR. An unrelated process is reported and left alone (exit code 2). This is also the rollback action. |
| `smoke-test.ps1` | Health and HTTP smoke checks. Exit 0 if all pass, 1 otherwise. |
| `deploy-local.ps1` | Wrapper: `[-Build]` then start then smoke test. |

Run from the repository root:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\start.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\smoke-test.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\stop.ps1
# or: scripts\deploy-local.ps1 -Build
```

Script defects found and fixed during this run (disclosed for accuracy):
1. `start.ps1` first recorded the PID of the `java.exe` launcher shim (21144), not the JVM that owns the port (20500). On this machine the Oracle javapath `java.exe` launcher spawns the real JVM. It now records the PID that owns port 8081. The first instance was stopped with `stop.ps1`, which also validated the stop script (port freed, both processes gone).
2. `smoke-test.ps1` first failed on its initial run (the HTTP helper attached a body to GET requests, "Cannot send a content-body with this verb-type"). That was a script bug, not an application failure. It was fixed and the smoke test re-run (section 6).

## 5. Deployment (local demo)

| Item | Value |
|---|---|
| Pre-check | Port 8081 had no listener, so no existing process was stopped. During script testing, one instance of this app (JVM PID 20500) was started and then stopped by `stop.ps1`. |
| Command | `scripts\deploy-local.ps1` (start + smoke), after `mvn clean package` |
| Running command line | `java.exe -jar ...\target\numberguessinggame-1.0-SNAPSHOT.jar` |
| **Application PID** | **30296** (JVM owning port 8081; launcher shim PID 25856 exits with it). Also stored in `target\run\app.pid`. |
| URL | http://localhost:8081 (bound to 127.0.0.1 only, so not reachable from other machines) |
| Logs | `target\run\app.out.log`, `target\run\app.err.log` (stderr empty at time of writing) |
| State | Running at time of writing, left up for the demo. Game state is in memory and was reset to a fresh default (Medium) game by the last smoke step. |

## 6. Smoke test results (real HTTP status codes)

Run with `scripts\smoke-test.ps1` against http://localhost:8081. **14 of 14 checks passed.**

| Check | Expected | Actual |
|---|---|---|
| GET / (text/html) | 200 | 200 |
| GET /index.html | 200 | 200 |
| GET /css/style.css (text/css) | 200 | 200 |
| GET /js/game.js (javascript) | 200 | 200 |
| GET /nope.txt (negative) | 404 | 404 |
| POST /api/new-game?difficulty=easy | 200 | 200 |
| POST /api/new-game?difficulty=medium | 200 | 200 |
| POST /api/new-game?difficulty=hard | 200 | 200 |
| POST /api/new-game (no parameter, defaults to Medium) | 200 | 200 |
| POST /api/new-game?difficulty=bogus | 400 | 400 "Invalid difficulty. Use easy, medium or hard." |
| POST /api/guess 25 after Easy new game | 200 | 200 (attempts 1) |
| POST /api/guess 51 after Easy new game (out of range) | 400 | 400 "Enter a number between 1 and 50." |
| POST /api/guess abc | 400 | 400 "Please enter a valid number." |
| GET /api/guess (wrong method) | 405 | 405 |

Scope: these are HTTP-level API and static asset checks only. No browser session or reload was exercised here, so these checks do not cover DEF-1.

## 7. Rollback and stop steps

This is a local process with no installer, database or external infrastructure, so rollback means stopping the process and, if needed, rebuilding a known commit.

1. Stop the app: `powershell -NoProfile -ExecutionPolicy Bypass -File scripts\stop.ps1`
   Manual alternative: `Stop-Process -Id 30296` (confirm the PID first with `Get-NetTCPConnection -LocalPort 8081 -State Listen`).
2. Verify the port is free: `Get-NetTCPConnection -LocalPort 8081 -State Listen` returns nothing.
3. To return to the pre-KAN-2 baseline (not performed): build commit f080413 from a separate worktree, then run `scripts\build.ps1` and `scripts\start.ps1` there. Do not switch branches in this working directory without approval.
4. Cleanup: `target\` is git-ignored and can be removed by `mvn clean`. Stop the app first, because Windows locks the JAR.

## 8. Known limitations and risks

1. **DEF-1 (High, open, confirmed by QA): page reload desynchronises UI and server difficulty.** The server keeps the selected difficulty and range, but after a reload the page resets to "Medium selected" and "Active range: 1-100" (client activeMin/activeMax are hard-coded). After Hard, valid guesses 101-200 are blocked client-side. After Easy, guesses 51-100 pass client-side and the server returns 400. Not fixed, as instructed. **Avoid reloading the page after choosing Easy or Hard during the demo, or call it out.**
2. **Not production ready.** The QA verdict is FAIL. This deployment is a local demonstration only. No production, cloud, or CI/CD deployment was performed.
3. DEF-3 (Medium): game state is a single global in-memory instance shared by all tabs and clients. A second tab or user will interfere with the game.
4. Port 8081 and bind address 127.0.0.1 are hard-coded. They cannot be changed by configuration. `Main` catches startup exceptions and only prints them, so if 8081 were taken the failure could be easy to miss; `start.ps1` guards against this by checking the port first and verifying the listener.
5. No TLS, authentication, dedicated health endpoint, metrics, or log rotation. Health is checked through `GET /` returning 200.
6. UI tests (5, `-Pui-tests`) are not part of `mvn clean package` and were not re-run for this report. `clean` removed QA's surefire report files; the QA markdown report is preserved.
7. Built and run on Java 21 while targeting release 17. Behaviour on a real Java 17 runtime was not tested.
8. The process runs under the current user session and will not survive logoff or reboot. There is no Windows service wrapper.
9. No source code, dependencies, Jira, Confluence, git history or remote were changed. Nothing was committed or pushed. New untracked files: `scripts/` and `docs/devops/`.

## 9. Pending human approval

- Approval is requested to continue the demo with the known DEF-1 limitation, or to stop here.
- Release and merge remain blocked per the QA report until DEF-1 is fixed, a regression test is added, and the build and tests are re-verified.
