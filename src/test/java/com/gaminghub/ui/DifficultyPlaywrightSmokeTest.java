package com.gaminghub.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Tag("ui")
class DifficultyPlaywrightSmokeTest {

    private UiTestServer server;
    private Playwright playwright;
    private Browser browser;

    @BeforeEach
    void setUp() throws Exception {
        server = UiTestServer.start();
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterEach
    void tearDown() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
        if (server != null) {
            server.stop();
        }
    }

    @Test
    void selectHardStartNewGameAndGuess() {
        Page page = browser.newPage();
        page.navigate(server.url());

        assertThat(page.locator("#activeRange"))
                .hasText("Active range: 1-100");

        page.selectOption("#difficultySelect", "hard");
        page.click("#newGameButton");
        assertThat(page.locator("#activeRange"))
                .hasText("Active range: 1-200");

        page.fill("#guessInput", "150");
        page.click("#guessButton");
        assertThat(page.locator("#attempts")).hasText("1");
    }
}
