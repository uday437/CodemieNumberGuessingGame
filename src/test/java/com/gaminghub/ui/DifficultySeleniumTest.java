package com.gaminghub.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("ui")
class DifficultySeleniumTest {

    private UiTestServer server;
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() throws Exception {
        server = UiTestServer.start();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1200,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get(server.url());
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
        if (server != null) {
            server.stop();
        }
    }

    @Test
    void defaultsToMediumOnLoad() {
        assertEquals("medium", dropdown().getFirstSelectedOption()
                .getAttribute("value"));
        assertEquals("Active range: 1-100", activeRange());
    }

    @Test
    void appliesDifficultyOnNewGame() {
        dropdown().selectByValue("hard");
        driver.findElement(By.id("newGameButton")).click();

        wait.until(ExpectedConditions.textToBe(
                By.id("activeRange"), "Active range: 1-200"));
        assertEquals("0", text("attempts"));
        assertEquals("200", text("rangeMax"));
    }

    @Test
    void dropdownChangeDoesNotResetGame() {
        guess("50");
        wait.until(ExpectedConditions.textToBe(By.id("attempts"), "1"));

        dropdown().selectByValue("hard");

        assertEquals("1", text("attempts"));
        assertEquals("Active range: 1-100", activeRange());
    }

    @Test
    void outOfRangeGuessIsRejectedWithoutRequest() {
        dropdown().selectByValue("easy");
        driver.findElement(By.id("newGameButton")).click();
        wait.until(ExpectedConditions.textToBe(
                By.id("activeRange"), "Active range: 1-50"));

        // Record every fetch() call made by the page from now on.
        ((JavascriptExecutor) driver).executeScript(
                "window.__calls = [];"
                        + "const original = window.fetch;"
                        + "window.fetch = function(url) {"
                        + "  window.__calls.push(String(url));"
                        + "  return original.apply(this, arguments);"
                        + "};");

        guess("60");

        wait.until(ExpectedConditions.textToBe(By.id("message"),
                "Enter a number between 1 and 50."));
        assertTrue(driver.findElement(By.id("message"))
                .getAttribute("class").contains("error"));
        assertEquals(0L, ((JavascriptExecutor) driver)
                .executeScript("return window.__calls.length;"));
        assertEquals("0", text("attempts"));
    }

    private Select dropdown() {
        return new Select(driver.findElement(By.id("difficultySelect")));
    }

    private void guess(String value) {
        driver.findElement(By.id("guessInput")).sendKeys(value);
        driver.findElement(By.id("guessButton")).click();
    }

    private String activeRange() {
        return text("activeRange");
    }

    private String text(String id) {
        return driver.findElement(By.id(id)).getText().trim();
    }
}
