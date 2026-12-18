# KAN-2 Game Difficulty Level Selection
# Specification only: there is no Cucumber runner in this project. Each
# scenario is covered by the JUnit, Selenium or Playwright tests named in
# the trailing comment of the scenario.
Feature: Game difficulty level selection
  As a player I want to choose Easy, Medium or Hard
  so that I can play with a smaller or larger number range.
  The maximum number of attempts stays 10 for every level.

  Scenario: Medium is selected by default
    # Selenium: defaultsToMediumOnLoad
    Given the player opens the game page
    Then the difficulty dropdown shows "Medium"
    And the active range is "1-100"

  Scenario: Difficulty is applied when New Game is clicked
    # Selenium: appliesDifficultyOnNewGame, Playwright: smoke test
    Given the player opens the game page
    When the player selects "Hard"
    And the player clicks "New Game"
    Then the active range is "1-200"
    And the attempts counter is 0

  Scenario: Changing the dropdown alone does not reset the game
    # Selenium: dropdownChangeDoesNotResetGame
    Given a game is in progress with 1 attempt used
    When the player selects "Hard" without clicking "New Game"
    Then the game continues with 1 attempt used
    And the active range is still "1-100"

  Scenario: Client-side validation rejects an out-of-range guess
    # Selenium: outOfRangeGuessIsRejectedWithoutRequest
    Given the active range is "1-50"
    When the player enters 60 and submits the guess
    Then an error message is shown
    And no request is sent to "/api/guess"

  Scenario: Server-side validation rejects an out-of-range guess
    # JUnit API: outOfRangeGuessReturns400AndDoesNotConsumeAttempt
    Given a new game was started with difficulty "easy"
    When a client POSTs 60 to "/api/guess"
    Then the response status is 400
    And the attempts counter is not incremented

  Scenario: Difficulty parameter is case-insensitive
    # JUnit API: newGameAcceptsDifficultyCaseInsensitively
    When a client POSTs to "/api/new-game?difficulty=HaRd"
    Then the response status is 200
    And the active range is 1 to 200

  Scenario: Missing difficulty defaults to Medium
    # JUnit API: newGameWithoutDifficultyDefaultsToMediumAndKeepsResponseShape
    When a client POSTs to "/api/new-game"
    Then the response status is 200
    And the active range is 1 to 100
    And the response body is {"message":"New game started!","attempts":0}

  Scenario Outline: Invalid or empty difficulty does not reset the game
    # JUnit API: invalidDifficultyReturns400AndDoesNotResetGame,
    #            emptyDifficultyReturns400AndDoesNotResetGame
    Given a game is in progress with 1 attempt used
    When a client POSTs to "/api/new-game?difficulty=<value>"
    Then the response status is 400
    And the game is not reset

    Examples:
      | value   |
      | INVALID |
      |         |
